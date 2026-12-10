package model;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

public class ServicioAuth {

        private final ConfigAuth configuracion;
        private final HttpClient cliente;

        public ServicioAuth() throws IOException {
                configuracion = new ConfigAuth();

                cliente = HttpClient.newBuilder()
                                .connectTimeout(Duration.ofSeconds(10))
                                .build();
        }

        public String iniciarSesion(String correo, char[] clave)
                        throws IOException, InterruptedException {

                if (correo == null || correo.isBlank()
                                || clave == null || clave.length == 0) {

                        throw new IOException(
                                        "Escribe tu correo y contraseña.");
                }

                String datos = "{"
                                + "\"email\":" + textoJson(correo.trim()) + ","
                                + "\"password\":" + textoJson(new String(clave))
                                + "}";

                URI direccion = URI.create(
                                configuracion.getUrl()
                                                + "/auth/v1/token?grant_type=password");

                if (!"https".equalsIgnoreCase(direccion.getScheme())) {
                        throw new IOException(
                                        "La URL de Supabase debe comenzar por https://");
                }

                HttpRequest solicitud = HttpRequest.newBuilder()
                                .uri(direccion)
                                .header(
                                                "apikey",
                                                configuracion.getClavePublica())
                                .header("Content-Type", "application/json")
                                .timeout(Duration.ofSeconds(20))
                                .POST(
                                                HttpRequest.BodyPublishers.ofString(datos))
                                .build();

                HttpResponse<String> respuesta = cliente.send(
                                solicitud,
                                HttpResponse.BodyHandlers.ofString());

                int estado = respuesta.statusCode();

                if (estado == 429) {
                        throw new IOException(
                                        "Demasiados intentos. Espera antes de volver a intentar.");
                }

                if (estado != 200) {
                        throw new IOException(
                                        "No se pudo iniciar sesión (HTTP " + estado + ").\n"
                                                        + "Revisa el correo, la contraseña, la confirmación "
                                                        + "de la cuenta y la configuración de Supabase.");
                }

                Object contenido = JsonParser.parse(respuesta.body());

                if (!(contenido instanceof Map)) {
                        throw new IOException(
                                        "Supabase devolvió una respuesta inesperada.");
                }

                Map<?, ?> resultado = (Map<?, ?>) contenido;

                Object token = resultado.get("access_token");

                if (!(token instanceof String)
                                || ((String) token).isBlank()) {

                        throw new IOException(
                                        "Supabase no devolvió una sesión válida.");
                }

                return (String) token;
        }

        public Map<?, ?> obtenerUsuario(String token)
                        throws IOException, InterruptedException {

                if (token == null || token.isBlank()) {
                        throw new IOException("No hay una sesión iniciada.");
                }

                URI direccion = URI.create(
                                configuracion.getUrl() + "/auth/v1/user");

                if (!"https".equalsIgnoreCase(direccion.getScheme())) {
                        throw new IOException(
                                        "La URL de Supabase debe comenzar por https://");
                }

                HttpRequest solicitud = HttpRequest.newBuilder()
                                .uri(direccion)
                                .header(
                                                "apikey",
                                                configuracion.getClavePublica())
                                .header("Authorization", "Bearer " + token)
                                .timeout(Duration.ofSeconds(20))
                                .GET()
                                .build();

                HttpResponse<String> respuesta = cliente.send(
                                solicitud,
                                HttpResponse.BodyHandlers.ofString());

                if (respuesta.statusCode() == 401) {
                        throw new IOException(
                                        "La sesión no es válida o venció. Inicia sesión nuevamente.");
                }

                if (respuesta.statusCode() != 200) {
                        throw new IOException(
                                        "No se pudo consultar la cuenta "
                                                        + "(HTTP " + respuesta.statusCode() + ").");
                }

                Object contenido = JsonParser.parse(respuesta.body());

                if (!(contenido instanceof Map)) {
                        throw new IOException(
                                        "Supabase devolvió una respuesta inesperada.");
                }

                return (Map<?, ?>) contenido;
        }

        public void asegurarPerfil(String token)
                        throws IOException, InterruptedException {

                // Obtiene la cuenta que inició sesión.
                Map<?, ?> usuario = obtenerUsuario(token);

                Object identificador = usuario.get("id");

                if (!(identificador instanceof String)) {
                        throw new IOException(
                                        "No se encontró el identificador de la cuenta.");
                }

                String id = (String) identificador;

                // Comprueba que el identificador tenga el formato esperado.
                try {
                        java.util.UUID.fromString(id);
                } catch (IllegalArgumentException ex) {
                        throw new IOException(
                                        "La cuenta tiene un identificador inválido.");
                }

                // Busca únicamente el perfil de esa cuenta.
                URI direccion = URI.create(
                                configuracion.getUrl()
                                                + "/rest/v1/perfiles?select=id&id=eq." + id);

                HttpRequest consulta = HttpRequest.newBuilder()
                                .uri(direccion)
                                .header("apikey", configuracion.getClavePublica())
                                .header("Authorization", "Bearer " + token)
                                .timeout(Duration.ofSeconds(20))
                                .GET()
                                .build();

                HttpResponse<String> respuesta = cliente.send(
                                consulta,
                                HttpResponse.BodyHandlers.ofString());

                if (respuesta.statusCode() != 200) {
                        throw new IOException(
                                        "No se pudo consultar el perfil "
                                                        + "(HTTP " + respuesta.statusCode() + ").");
                }

                Object contenido = JsonParser.parse(respuesta.body());

                if (!(contenido instanceof java.util.List)) {
                        throw new IOException(
                                        "La respuesta de perfiles no tiene el formato esperado.");
                }

                java.util.List<?> perfiles = (java.util.List<?>) contenido;

                // Si ya existe, no cambia su nombre ni su rol.
                if (!perfiles.isEmpty()) {
                        return;
                }

                // Recupera el nombre enviado al registrarse.
                String nombre = "Usuario";

                Object informacion = usuario.get("user_metadata");

                if (informacion instanceof Map) {
                        Object nombreRegistrado = ((Map<?, ?>) informacion).get("nombre");

                        if (nombreRegistrado instanceof String
                                        && !((String) nombreRegistrado).isBlank()) {

                                nombre = ((String) nombreRegistrado).trim();
                        }
                }

                // Crea el perfil con el permiso básico.
                String datos = "{"
                                + "\"id\":" + textoJson(id) + ","
                                + "\"nombre\":" + textoJson(nombre) + ","
                                + "\"rol\":\"usuario\""
                                + "}";

                HttpRequest registro = HttpRequest.newBuilder()
                                .uri(URI.create(
                                                configuracion.getUrl() + "/rest/v1/perfiles"))
                                .header("apikey", configuracion.getClavePublica())
                                .header("Authorization", "Bearer " + token)
                                .header("Content-Type", "application/json")
                                .header("Prefer", "return=minimal")
                                .timeout(Duration.ofSeconds(20))
                                .POST(HttpRequest.BodyPublishers.ofString(datos))
                                .build();

                HttpResponse<String> resultado = cliente.send(
                                registro,
                                HttpResponse.BodyHandlers.ofString());

                if (resultado.statusCode() != 201) {
                        throw new IOException(
                                        "No se pudo crear el perfil "
                                                        + "(HTTP " + resultado.statusCode() + ").\n"
                                                        + "La cuenta de acceso sigue existiendo. "
                                                        + "Puedes volver a intentar iniciar sesión.");
                }
        }

        public Map<?, ?> leerMiPerfil(String token)
                        throws IOException, InterruptedException {

                // Supabase identifica a la persona a partir de su sesión.
                Map<?, ?> cuenta = obtenerUsuario(token);
                String id = java.util.UUID.fromString(
                                String.valueOf(cuenta.get("id"))).toString();

                URI direccion = URI.create(
                                configuracion.getUrl()
                                                + "/rest/v1/perfiles?select=nombre,rol&id=eq." + id);

                HttpRequest solicitud = HttpRequest.newBuilder()
                                .uri(direccion)
                                .header("apikey", configuracion.getClavePublica())
                                .header("Authorization", "Bearer " + token)
                                .timeout(Duration.ofSeconds(20))
                                .GET()
                                .build();

                HttpResponse<String> respuesta = cliente.send(
                                solicitud, HttpResponse.BodyHandlers.ofString());

                if (respuesta.statusCode() != 200) {
                        throw new IOException(
                                        "No se pudo leer tu perfil (HTTP "
                                                        + respuesta.statusCode() + ").");
                }

                Object datos = JsonParser.parse(respuesta.body());

                if (!(datos instanceof java.util.List<?>)) {
                        throw new IOException("La respuesta del perfil es inválida.");
                }

                java.util.List<?> filas = (java.util.List<?>) datos;
                if (filas.size() != 1 || !(filas.get(0) instanceof Map)) {
                        throw new IOException("No se encontró tu perfil en Supabase.");
                }

                return (Map<?, ?>) filas.get(0);
        }

        public String consultarMovimientos(String token)
                        throws IOException, InterruptedException {

                if (token == null || token.isBlank()) {
                        throw new IOException("Inicia sesión para consultar los movimientos.");
                }

                URI direccion = URI.create(
                                configuracion.getUrl()
                                                + "/rest/v1/movimientos"
                                                + "?select=fecha,usuario_id,nombre_usuario,radicado,accion,cambios"
                                                + "&order=fecha.desc,id.desc&limit=50");

                if (!"https".equalsIgnoreCase(direccion.getScheme())) {
                        throw new IOException("La URL de Supabase debe comenzar por https://");
                }

                HttpRequest solicitud = HttpRequest.newBuilder()
                                .uri(direccion)
                                .header("apikey", configuracion.getClavePublica())
                                .header("Authorization", "Bearer " + token)
                                .timeout(Duration.ofSeconds(20))
                                .GET()
                                .build();

                HttpResponse<String> respuesta = cliente.send(
                                solicitud,
                                HttpResponse.BodyHandlers.ofString());

                if (respuesta.statusCode() == 401) {
                        throw new IOException("La sesión venció. Vuelve a iniciar sesión.");
                }

                if (respuesta.statusCode() != 200) {
                        throw new IOException(
                                        "No se pudieron consultar los movimientos (HTTP "
                                                        + respuesta.statusCode() + ").");
                }

                Object datos = JsonParser.parse(respuesta.body());

                if (!(datos instanceof java.util.List<?>)) {
                        throw new IOException("La respuesta del historial tiene un formato inesperado.");
                }

                java.util.List<?> movimientos = (java.util.List<?>) datos;

                if (movimientos.isEmpty()) {
                        return "No hay movimientos para mostrar.";
                }

                StringBuilder historial = new StringBuilder();

                for (Object movimiento : movimientos) {
                        if (!(movimiento instanceof Map<?, ?>)) {
                                throw new IOException("Se recibió un movimiento con formato inesperado.");
                        }

                        Map<?, ?> fila = (Map<?, ?>) movimiento;

                        historial.append("Fecha: ").append(
                                        java.time.OffsetDateTime.parse(fila.get("fecha").toString())
                                                        .atZoneSameInstant(java.time.ZoneId.of("America/Bogota"))
                                                        .format(java.time.format.DateTimeFormatter
                                                                        .ofPattern("dd/MM/yyyy HH:mm:ss")))
                                        .append('\n')
                                        .append("Radicado: ").append(fila.get("radicado")).append('\n')
                                        .append("Acción: ").append(fila.get("accion")).append('\n')
                                        .append("Usuario: ").append(fila.get("nombre_usuario") == null
                                                        ? fila.get("usuario_id")
                                                        : fila.get("nombre_usuario"))
                                        .append('\n');
                        if (fila.get("cambios") instanceof Map<?, ?> cambios) {
                                for (var campo : cambios.entrySet()) {
                                        historial.append(campo.getKey().toString().replace('_', ' ')).append(": ");
                                        if (campo.getValue() instanceof Map<?, ?> detalle
                                                        && detalle.containsKey("antes")) {
                                                historial.append(detalle.get("antes")).append(" → ")
                                                                .append(detalle.get("despues"));
                                        } else {
                                                historial.append(campo.getValue());
                                        }
                                        historial.append('\n');
                                }
                        }
                        historial.append('\n');
                }

                return historial.toString().trim();
        }

        public boolean editarConHistorial(String token, Caso original, Caso nuevo)
                        throws IOException, InterruptedException {
                URI uri = URI.create(configuracion.getUrl() + "/rest/v1/rpc/editar_caso_con_historial");
                if (!"https".equalsIgnoreCase(uri.getScheme()))
                        throw new IOException("Revisa la URL de Supabase.");
                String cuerpo = "{\"p_id\":" + nuevo.getId() + ",\"p_original\":" + datosCaso(original)
                                + ",\"p_nuevo\":" + datosCaso(nuevo) + "}";
                HttpRequest peticion = HttpRequest.newBuilder(uri)
                                .header("apikey", configuracion.getClavePublica())
                                .header("Authorization", "Bearer " + token)
                                .header("Content-Type", "application/json")
                                .timeout(Duration.ofSeconds(20))
                                .POST(HttpRequest.BodyPublishers.ofString(cuerpo)).build();
                HttpResponse<String> r = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
                if (r.statusCode() == 401)
                        throw new IOException("Vuelve a iniciar sesión.");
                if (r.statusCode() == 409)
                        throw new IOException("Reabre el caso: los datos cambiaron o el radicado ya existe.");
                if (r.statusCode() != 200)
                        throw new IOException("Supabase no confirmó la edición (HTTP " + r.statusCode() + ").");
                return "true".equals(r.body().trim());
        }

        private String datosCaso(Caso c) {
                var valores = new java.util.LinkedHashMap<String, String>();
                valores.put("clase", c.getClase());
                valores.put("apoderado", c.getApoderadoJudicial());
                valores.put("demandante", c.getDemandante());
                valores.put("demandado", c.getDemandado());
                valores.put("cliente_representado", c.getClienteRepresentado());
                valores.put("cuantia", c.getCuantia());
                valores.put("radicado", c.getRadicado());
                valores.put("despacho", c.getDespachoJudicial());
                valores.put("etapa", c.getEtapaProcesal());
                valores.put("url_drive", c.getUrlDrive());
                valores.put("actuaciones_seguimiento", c.getActuacionesSeguimiento());
                valores.put("actuaciones_realizar", c.getActuacionesARealizar());
                var json = new java.util.StringJoiner(",", "{", "}");
                valores.forEach((k, v) -> json.add(textoJson(k) + ":" + (v == null ? "null" : textoJson(v))));
                return json.toString();
        }

        private String textoJson(String texto) {
                StringBuilder resultado = new StringBuilder("\"");

                for (int i = 0; i < texto.length(); i++) {
                        char caracter = texto.charAt(i);

                        if (caracter == '"' || caracter == '\\') {
                                resultado.append('\\').append(caracter);

                        } else if (caracter < 32) {
                                resultado.append(
                                                String.format("\\u%04x", (int) caracter));

                        } else {
                                resultado.append(caracter);
                        }
                }

                return resultado.append('"').toString();
        }

        public void registrarUsuario(
                        String nombre,
                        String correo,
                        char[] clave)
                        throws IOException, InterruptedException {
                if (nombre == null || nombre.isBlank()) {
                        throw new IOException("Escribe tu nombre completo");
                }

                if (correo == null || correo.isBlank()) {
                        throw new IOException("Escribe tu correo electronico");
                }

                if (clave == null || clave.length < 8) {
                        throw new IOException("La clave debe tener al menos 8 caracteres");
                }

                // Envia el nombre como informacion de la cuenta y la cuenta no elige sus
                // permisos
                String datos = "{"
                                + "\"email\":" + textoJson(correo.trim()) + ","
                                + "\"password\":" + textoJson(new String(clave)) + ","
                                + "\"data\":{"
                                + "\"nombre\":" + textoJson(nombre.trim())
                                + "}"
                                + "}";

                URI direccion = URI.create(
                                configuracion.getUrl() + "/auth/v1/signup");

                if (!"https".equalsIgnoreCase(direccion.getScheme())) {
                        throw new IOException("La URL de supabase debe comenzar por https://");
                }

                HttpRequest solicitud = HttpRequest.newBuilder()
                                .uri(direccion)
                                .header("apikey", configuracion.getClavePublica())
                                .header("Content-Type", "application/json")
                                .timeout(Duration.ofSeconds(20))
                                .POST(
                                                HttpRequest.BodyPublishers.ofString(datos))
                                .build();

                HttpResponse<String> respuesta = cliente.send(solicitud, HttpResponse.BodyHandlers.ofString());

                int estado = respuesta.statusCode();

                if (estado == 429) {
                        throw new IOException("Demasiados intentos. Espera antes de volver a intentarlo");
                }
                if (estado != 200 && estado != 201) {
                        throw new IOException(
                                        "No se pudo completar el registro "
                                                        + "(HTTP " + estado + ").\n"
                                                        + "Comprueba los datos y los requisitos "
                                                        + "de contraseña de Supabase.");
                }

        }
}