package model;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ConsultaProcesosService {
    private static final String API_URL = "https://consultaprocesos.ramajudicial.gov.co:448/api/v2";
    private final HttpClient httpClient;

    public ConsultaProcesosService() {
        httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public String normalizarRadicacion(String radicadoRaw) {
        return radicadoRaw == null ? "" : radicadoRaw.replaceAll("[^0-9]", "");
    }

    /** Conserva el método anterior para los componentes que solo requieren la búsqueda inicial. */
    public String consultarProcesoPorRadicado(String radicado) throws Exception {
        String limpio = validarRadicado(radicado);
        HttpResponse<String> response = solicitar(urlBusqueda(limpio, 1));
        return response.body();
    }

    /**
     * Recupera cada página del resultado y todos los recursos asociados a cada proceso,
     * incluyendo los documentos registrados para las actuaciones que anuncian adjuntos.
     */
    public ConsultaProceso consultarProcesoCompletoPorRadicado(String radicado) throws Exception {
        String limpio = validarRadicado(radicado);
        ConsultaProceso resultado = new ConsultaProceso();
        List<Map<String, Object>> paginasBusqueda = consultarPaginas(urlBusqueda(limpio, 1));
        resultado.setPaginasBusqueda(paginasBusqueda);

        Set<String> idsVistos = new LinkedHashSet<>();
        List<ConsultaProceso.Proceso> procesos = new ArrayList<>();
        for (Map<String, Object> pagina : paginasBusqueda) {
            for (Map<String, Object> datos : registrosEn(pagina, "procesos")) {
                String id = texto(datos.get("idProceso"));
                if (id == null || !idsVistos.add(id)) continue;
                ConsultaProceso.Proceso proceso = new ConsultaProceso.Proceso();
                proceso.setDatosConsulta(datos);
                cargarRecursosProceso(proceso, id);
                procesos.add(proceso);
            }
        }
        resultado.setProcesos(procesos);
        return resultado;
    }

    private void cargarRecursosProceso(
        ConsultaProceso.Proceso proceso,
        String idProceso) throws InterruptedException {

    // 1. Consultar el detalle del proceso.
    try {
        proceso.setDetalle(
                objeto(
                        JsonParser.parse(
                                solicitar(urlDetalle(idProceso)).body()
                        )
                )
        );
    } catch (IOException | IllegalArgumentException ex) {
        proceso.setDetalleError(mensajeError(ex));
    }

    // 2. Consultar todas las páginas de sujetos procesales.
    try {
        List<Map<String, Object>> paginas =
                consultarPaginas(urlSujetos(idProceso, 1));

        proceso.setPaginasSujetosRespuesta(paginas);

        proceso.setSujetos(
                registrosDePaginas(paginas, "sujetos")
        );
    } catch (IOException | IllegalArgumentException ex) {
        proceso.setSujetosError(mensajeError(ex));
    }

    // 3. Consultar todas las páginas de actuaciones.
    try {
        List<Map<String, Object>> paginas =
                consultarPaginas(urlActuaciones(idProceso, 1));

        proceso.setPaginasActuacionesRespuesta(paginas);

        List<Map<String, Object>> datosActuaciones =
                registrosDePaginas(paginas, "actuaciones");

        List<ConsultaProceso.Actuacion> actuaciones =
                new ArrayList<>();

        for (Map<String, Object> datos : datosActuaciones) {
            ConsultaProceso.Actuacion actuacion =
                    new ConsultaProceso.Actuacion();

            actuacion.setDatos(datos);
            actuaciones.add(actuacion);
        }

        proceso.setActuaciones(actuaciones);

    } catch (IOException | IllegalArgumentException ex) {
        proceso.setActuacionesError(mensajeError(ex));
    }
}
    private List<Map<String, Object>> consultarPaginas(String primeraUrl)
            throws IOException, InterruptedException {
        Map<String, Object> primera = objeto(JsonParser.parse(solicitar(primeraUrl).body()));
        List<Map<String, Object>> paginas = new ArrayList<>();
        paginas.add(primera);

        int cantidadPaginas = cantidadPaginas(primera);
        for (int pagina = 2; pagina <= cantidadPaginas; pagina++) {
            String url = urlPagina(primeraUrl, pagina);
            paginas.add(objeto(JsonParser.parse(solicitar(url).body())));
        }
        return paginas;
    }

    private List<Map<String, Object>> registrosDePaginas(
            List<Map<String, Object>> paginas, String claveRegistros) {
        List<Map<String, Object>> registros = new ArrayList<>();
        for (Map<String, Object> pagina : paginas) {
            registros.addAll(registrosEn(pagina, claveRegistros));
        }
        return registros;
    }

    private String urlBusqueda(String radicado, int pagina) {
        return API_URL + "/Procesos/Consulta/NumeroRadicacion?numero=" + radicado
                + "&SoloActivos=false&pagina=" + pagina;
    }

    private String urlDetalle(String idProceso) {
        return API_URL + "/Proceso/Detalle/" + idProceso;
    }

    private String urlSujetos(String idProceso, int pagina) {
        return API_URL + "/Proceso/Sujetos/" + idProceso + "?pagina=" + pagina;
    }

    private String urlActuaciones(String idProceso, int pagina) {
        return API_URL + "/Proceso/Actuaciones/" + idProceso + "?pagina=" + pagina;
    }

    private String urlPagina(String urlInicial, int pagina) {
        return urlInicial.replaceAll("([?&]pagina=)\\d+", "$1" + pagina);
    }

    /** URL para abrir/descargar un documento según el contrato de la API CPNU. */
    public String urlDocumento(Map<String, Object> documento) {
        for (String clave : new String[] {"urlDocumento", "url", "enlace", "href"}) {
            String url = texto(documento.get(clave));
            if (url != null && (url.startsWith("https://") || url.startsWith("http://"))) {
                return url;
            }
            if (url != null && url.startsWith("/")) {
                return URI.create(API_URL).resolve(url).toString();
            }
        }
        for (String clave : new String[] {"gidDocumento", "idRegDocumento", "idDocumento"}) {
            String id = texto(documento.get(clave));
            if (id != null && id.matches("[0-9]+")) {
                return API_URL + "/Descarga/Documento/" + id;
            }
        }
        return null;
    }

    private HttpResponse<String> solicitar(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(25))
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("La Rama Judicial respondio HTTP " + response.statusCode()
                    + " para " + URI.create(url).getPath());
        }
        return response;
    }

    private String validarRadicado(String radicado) {
        String limpio = normalizarRadicacion(radicado);
        if (limpio.length() != 23) {
            throw new IllegalArgumentException("El numero de radicacion debe tener 23 digitos");
        }
        return limpio;
    }

    private int cantidadPaginas(Map<String, Object> respuesta) {
        Map<String, Object> paginacion = objeto(respuesta.get("paginacion"));
        Object cantidad = paginacion.get("cantidadPaginas");
        if (!(cantidad instanceof Number)) {
            throw new IllegalArgumentException("La respuesta de la Rama Judicial no incluye una paginación válida.");
        }
        return Math.max(1, ((Number) cantidad).intValue());
    }

    private List<Map<String, Object>> registrosEn(Map<String, Object> respuesta, String clave) {
        if (!respuesta.containsKey(clave)) {
            throw new IllegalArgumentException("La respuesta de la Rama Judicial no incluye el campo " + clave + ".");
        }
        return objetos(respuesta.get(clave));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> objeto(Object valor) {
        if (!(valor instanceof Map)) {
            throw new IllegalArgumentException("La respuesta de la Rama Judicial no tiene el formato de objeto esperado.");
        }
        return (Map<String, Object>) valor;
    }

    private List<Map<String, Object>> objetos(Object valor) {
        List<Map<String, Object>> resultado = new ArrayList<>();
        if (valor == null) return resultado;
        if (!(valor instanceof List)) {
            throw new IllegalArgumentException("La respuesta de la Rama Judicial no incluye una lista de registros válida.");
        }
        for (Object item : (List<?>) valor) {
            if (item instanceof Map) resultado.add(objeto(item));
        }
        return resultado;
    }

    private String texto(Object valor) {
        return valor == null ? null : String.valueOf(valor);
    }

    private String mensajeError(Exception ex) {
        return ex.getMessage() == null ? ex.toString() : ex.getMessage();
    }
}

