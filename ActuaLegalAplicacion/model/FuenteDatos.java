package model;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class FuenteDatos {

    private static Properties cfg;

    public static synchronized Properties config() {
        if (cfg == null) {
            cfg = new Properties();
            File f = new File("config.properties");
            if (f.exists()) {
                try (InputStream in = new FileInputStream(f)) {
                    cfg.load(in);
                } catch (Exception e) {
                    System.err.println("No se pudo leer config.properties: " + e.getMessage());
                }
            }
        }
        return cfg;
    }

    public static Connection conectar() {
        try {
            if (p("host").isEmpty() || p("usuario").isEmpty() || p("clave").isEmpty()) {
                System.err.println("Modo Supabase activo pero config.properties esta incompleto "
                        + "(faltan host, usuario o clave). No se intentara conectar.");
                return null;
            }
            Class.forName("org.postgresql.Driver");
            String url = "jdbc:postgresql://" + p("host") + ":" + p("puerto", "5432")
                    + "/" + p("basedatos", "postgres");
            Properties cred = new Properties();
            cred.put("user", p("usuario"));
            cred.put("password", p("clave"));
            cred.put("sslmode", p("ssl", "require"));
            cred.put("connectTimeout", "10");
            return DriverManager.getConnection(url, cred);
        } catch (ClassNotFoundException e) {
            System.err.println("Falta el driver en lib/ (postgresql.jar).");
        } catch (SQLException e) {
            System.err.println("Error de conexión a Supabase: "
                    + e.getMessage());
        }
        return null;
    }

    /** Ping rapido para saber si la fuente elegida responde. */
    public static boolean hayConexion() {
        try (Connection c = conectar(); java.sql.Statement s = c.createStatement()) {
            s.execute("SELECT 1");
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static String p(String clave) { return p(clave, ""); }

    private static String p(String clave, String defecto) {
        String v = config().getProperty(clave);
        return (v == null || v.trim().isEmpty()) ? defecto : v.trim();
    }
}
