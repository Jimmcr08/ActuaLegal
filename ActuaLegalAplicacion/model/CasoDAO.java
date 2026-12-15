package model;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Lee las fichas de PostgreSQL. Las escrituras pasan por las funciones de historial. */
public class CasoDAO {

    /** Devuelve una lista vacía solo si la consulta terminó sin filas. */
    public List<Caso> listarCasos() {
        List<Caso> lista = new ArrayList<>();
        String sql = "SELECT * FROM caso ORDER BY id DESC";
        try (Connection conn = FuenteDatos.conectar();
             Statement stmt = conn == null ? null : conn.createStatement();
             ResultSet rs = stmt == null ? null : stmt.executeQuery(sql)) {

            if (conn == null) {
                throw new IllegalStateException("Comprueba tu conexión con Supabase.");
            }
            while (rs.next()) {
                Caso c = new Caso();
                ResultSetMetaData metadata = rs.getMetaData();
                Map<String, Object> valores = new LinkedHashMap<>();
                Map<String, String> nombresColumnas = new LinkedHashMap<>();
                for (int i = 1; i <= metadata.getColumnCount(); i++) {
                    String nombre = metadata.getColumnLabel(i);
                    String clave = nombre.toLowerCase(Locale.ROOT);
                    valores.put(clave, rs.getObject(i));
                    nombresColumnas.put(clave, nombre);
                }

                Object id = valor(valores, "id");
                if (id instanceof Number) c.setId(((Number) id).intValue());
                c.setClase(texto(valor(valores, "clase")));
                c.setApoderadoJudicial(texto(valor(valores, "apoderado", "apoderado_judicial")));
                c.setDemandante(texto(valor(valores, "demandante")));
                c.setDemandado(texto(valor(valores, "demandado")));
                c.setClienteRepresentado(texto(valor(valores, "cliente_representado")));
                c.setCuantia(texto(valor(valores, "cuantia")));
                c.setRadicado(texto(valor(valores, "radicado")));
                c.setDespachoJudicial(texto(valor(valores, "despacho", "despacho_judicial")));
                c.setEtapaProcesal(texto(valor(valores, "etapa", "etapa_procesal")));
                c.setUrlDrive(texto(valor(valores, "url_drive")));
                c.setActuacionesSeguimiento(texto(valor(valores, "actuaciones_seguimiento")));
                c.setActuacionesARealizar(texto(valor(valores, "actuaciones_realizar", "actuaciones_a_realizar")));

                Set<String> columnasConocidas = new HashSet<>(Arrays.asList(
                        "id", "clase", "apoderado", "apoderado_judicial", "demandante", "demandado",
                        "cliente_representado", "cuantia", "radicado", "despacho", "despacho_judicial",
                        "etapa", "etapa_procesal", "url_drive", "actuaciones_seguimiento",
                        "actuaciones_realizar", "actuaciones_a_realizar"));
                Map<String, Object> adicionales = new LinkedHashMap<>();
                for (Map.Entry<String, Object> columna : valores.entrySet()) {
                    if (!columnasConocidas.contains(columna.getKey())) {
                        adicionales.put(nombresColumnas.get(columna.getKey()), columna.getValue());
                    }
                }
                c.setCamposAdicionales(adicionales);
                lista.add(c);
            }
        } catch (SQLException e) {
            java.util.logging.Logger.getLogger("ActuaLegal").warning("Listado fallido. SQLState " + e.getSQLState());
            throw new IllegalStateException("No se pudo leer el listado. Revisa la conexión y los permisos.", e);
        }
        return lista;
    }

    private Object valor(Map<String, Object> valores, String... nombres) {
        for (String nombre : nombres) {
            if (valores.containsKey(nombre)) {
                Object valor = valores.get(nombre);
                if (valor != null) return valor;
            }
        }
        return null;
    }

    private String texto(Object valor) {
        return valor == null ? null : String.valueOf(valor);
    }
}

