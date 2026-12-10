package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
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

public class CasoDAO {

    public boolean guardarCaso(Caso caso) {
        String sql = "INSERT INTO caso (clase, apoderado, demandante, demandado, cliente_representado, cuantia, radicado, despacho, etapa, url_drive, actuaciones_seguimiento, actuaciones_realizar) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = FuenteDatos.conectar();
             PreparedStatement pstmt = conn == null ? null : conn.prepareStatement(sql)) {

            if (conn == null) return false;
            pstmt.setString(1, caso.getClase());
            pstmt.setString(2, caso.getApoderadoJudicial());
            pstmt.setString(3, caso.getDemandante());
            pstmt.setString(4, caso.getDemandado());
            pstmt.setString(5, caso.getClienteRepresentado());
            pstmt.setString(6, caso.getCuantia());
            pstmt.setString(7, caso.getRadicado());
            pstmt.setString(8, caso.getDespachoJudicial());
            pstmt.setString(9, caso.getEtapaProcesal());
            pstmt.setString(10, caso.getUrlDrive());
            pstmt.setString(11, caso.getActuacionesSeguimiento());
            pstmt.setString(12, caso.getActuacionesARealizar());

            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al guardar el caso: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarCaso(Caso caso) {
        String sql = "UPDATE caso SET clase=?, apoderado=?, demandante=?, demandado=?, cliente_representado=?, cuantia=?, radicado=?, despacho=?, etapa=?, url_drive=?, actuaciones_seguimiento=?, actuaciones_realizar=? WHERE id=?";
        try (Connection conn = FuenteDatos.conectar();
             PreparedStatement pstmt = conn == null ? null : conn.prepareStatement(sql)) {

            if (conn == null) return false;
            pstmt.setString(1, caso.getClase());
            pstmt.setString(2, caso.getApoderadoJudicial());
            pstmt.setString(3, caso.getDemandante());
            pstmt.setString(4, caso.getDemandado());
            pstmt.setString(5, caso.getClienteRepresentado());
            pstmt.setString(6, caso.getCuantia());
            pstmt.setString(7, caso.getRadicado());
            pstmt.setString(8, caso.getDespachoJudicial());
            pstmt.setString(9, caso.getEtapaProcesal());
            pstmt.setString(10, caso.getUrlDrive());
            pstmt.setString(11, caso.getActuacionesSeguimiento());
            pstmt.setString(12, caso.getActuacionesARealizar());
            pstmt.setInt(13, caso.getId());

            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al actualizar caso: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarCaso(int id) {
        String sql = "DELETE FROM caso WHERE id = ?";
        try (Connection conn = FuenteDatos.conectar();
             PreparedStatement pstmt = conn == null ? null : conn.prepareStatement(sql)) {

            if (conn == null) return false;
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al eliminar caso: " + e.getMessage());
            return false;
        }
    }

    public List<Caso> listarCasos() {
        List<Caso> lista = new ArrayList<>();
        String sql = "SELECT * FROM caso ORDER BY id DESC";
        try (Connection conn = FuenteDatos.conectar();
             Statement stmt = conn == null ? null : conn.createStatement();
             ResultSet rs = stmt == null ? null : stmt.executeQuery(sql)) {

            if (conn == null) {
                System.err.println("Sin conexion a la base: la lista de casos estara vacia.");
                return lista;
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
            System.err.println("Error al listar casos: " + e.getMessage());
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
