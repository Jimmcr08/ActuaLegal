package model;

import java.sql.*;
import java.util.*;

/** Compara datos del despacho y las partes. Los valores vacíos no sustituyen datos guardados. */
public final class SincronizadorCaso {

    private static final String[] COLUMNAS = {
            "clase",
            "despacho",
            "demandante",
            "demandado"
    };

    private static final String[] ETIQUETAS = {
            "Clase de proceso",
            "Despacho",
            "Demandante(s)",
            "Demandado(s)"
    };

    public static final class CasoGuardado {

        public final int id;
        public final String radicado;

        private final Map<String, String> valores =
                new LinkedHashMap<>();

        private CasoGuardado(ResultSet resultado)
                throws SQLException {

            id = resultado.getInt("id");
            radicado = resultado.getString("radicado");

            for (String columna : COLUMNAS) {
                valores.put(
                        columna,
                        resultado.getString(columna)
                );
            }
        }

        @Override
        public String toString() {
            return "Caso " + id + " · " + radicado;
        }
    }

    public static final class Cambio {

        public final String campo;
        public final String anterior;
        public final String nuevo;

        private final String columna;

        private Cambio(
                String columna,
                String campo,
                String anterior,
                String nuevo) {

            this.columna = columna;
            this.campo = campo;
            this.anterior = anterior;
            this.nuevo = nuevo;
        }
    }

    public static List<CasoGuardado> buscar(String radicado)
            throws SQLException {

        if (limpiar(radicado).length() != 23) {
            throw new SQLException("Radicado inválido.");
        }

        List<CasoGuardado> casos = new ArrayList<>();

        String sql =
                "SELECT id, radicado, clase, despacho, "
                + "demandante, demandado FROM caso";

        try (
                Connection conexion = conexion();
                Statement sentencia = conexion.createStatement();
                ResultSet resultado = sentencia.executeQuery(sql)
        ) {
            while (resultado.next()) {
                String guardado =
                        resultado.getString("radicado");

                if (limpiar(radicado).equals(limpiar(guardado))) {
                    casos.add(new CasoGuardado(resultado));
                }
            }
        }

        return casos;
    }

    public static List<Cambio> comparar(
            CasoGuardado caso,
            ConsultaProceso.Proceso proceso) {

        return compararValores(caso.valores, proceso);
    }

    /** Compara una instantánea de los cuatro campos sin abrir una conexión. */
    static List<Cambio> compararValores(Map<String, String> actuales, ConsultaProceso.Proceso proceso) {
        Map<String, String> nuevos = new LinkedHashMap<>();

        if (proceso.getDetalleError() == null) {
            nuevos.put(
                    "clase",
                    texto(proceso.getDetalle().get("claseProceso"))
            );

            nuevos.put(
                    "despacho",
                    texto(proceso.getDetalle().get("despacho"))
            );
        }

        if (texto(nuevos.get("despacho")).isEmpty()) {
            nuevos.put(
                    "despacho",
                    texto(proceso.getDatosConsulta().get("despacho"))
            );
        }

        /*
         * No usamos sujetos si hubo un error en esa sección.
         * Tampoco interpretamos el resumen de nombres como
         * si fuera una lista completa de partes.
         */
        if (proceso.getSujetosError() == null) {
            Set<String> demandantes = new LinkedHashSet<>();
            Set<String> demandados = new LinkedHashSet<>();

            boolean incompletos = false;

            for (Map<String, Object> sujeto
                    : proceso.getSujetos()) {

                String tipo = texto(sujeto.get("tipoSujeto"))
                        .toLowerCase(Locale.ROOT);

                String nombre =
                        texto(sujeto.get("nombreRazonSocial"));

                if (tipo.isEmpty()) {
                    incompletos = true;
                }

                if (tipo.startsWith("demandante")) {
                    if (nombre.isEmpty()) {
                        incompletos = true;
                    } else {
                        demandantes.add(nombre);
                    }
                } else if (tipo.startsWith("demandado")) {
                    if (nombre.isEmpty()) {
                        incompletos = true;
                    } else {
                        demandados.add(nombre);
                    }
                }
            }

            if (!incompletos) {
                nuevos.put(
                        "demandante",
                        String.join("\n", demandantes)
                );

                nuevos.put(
                        "demandado",
                        String.join("\n", demandados)
                );
            }
        }

        List<Cambio> cambios = new ArrayList<>();

        for (int i = 0; i < COLUMNAS.length; i++) {
            String columna = COLUMNAS[i];

            String nuevo = texto(nuevos.get(columna));
            String anterior = actuales.get(columna);

            // Un valor vacío nunca borra el dato guardado.
            if (!nuevo.isEmpty()
                    && !nuevo.equals(texto(anterior))) {

                cambios.add(new Cambio(
                        columna,
                        ETIQUETAS[i],
                        anterior,
                        nuevo
                ));
            }
        }

        return cambios;
    }

    public static void guardar(String token, CasoGuardado caso, List<Cambio> cambios)
            throws Exception {
        Map<String, String> anteriores = new LinkedHashMap<>();
        Map<String, String> nuevos = new LinkedHashMap<>();
        anteriores.put("radicado", caso.radicado);
        for (Cambio cambio : cambios) {
            anteriores.put(cambio.columna, cambio.anterior);
            nuevos.put(cambio.columna, cambio.nuevo);
        }
        new ServicioAuth().corregirCaso(token, caso.id, anteriores, nuevos);
    }

    private static Connection conexion()
            throws SQLException {

        Connection conexion = FuenteDatos.conectar();

        if (conexion == null) {
            throw new SQLException(
                    "No se pudo conectar con la base de datos."
            );
        }

        return conexion;
    }

    public static String limpiar(String valor) {
        return texto(valor).replaceAll("[^0-9]", "");
    }

    private static String texto(Object valor) {
        return valor == null ? "" : valor.toString().trim();
    }
}

