package model;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Abre conexiones JDBC con la configuración privada de la oficina. */
public class FuenteDatos {

    private static Properties cfg;
    private static volatile String error = "Comprueba la conexión con Supabase.";
    public static String ultimoError() { return error; }

    static String describir(String estado) {
        if (estado == null) return "Comprueba la red y el acceso a Supabase.";
        if (estado.startsWith("28")) return "Supabase rechazó las credenciales de la base de datos. Revisa config.properties.";
        if (estado.startsWith("08")) return "No se pudo establecer la conexión. Revisa internet, servidor, puerto y SSL.";
        if (estado.equals("3D000")) return "Revisa el nombre de la base de datos en config.properties.";
        if (estado.equals("42501")) return "La cuenta de la base no tiene los permisos necesarios.";
        return "Falló la conexión a Supabase. Código SQL: " + estado;
    }

    public static synchronized Properties config() {
        if (cfg == null) {
            cfg = new Properties();
            File f = ConfiguracionWindows.archivo("config.properties").toFile();
            if (f.exists()) {
                try (InputStream in = new FileInputStream(f)) {
                    cfg.load(in);
                } catch (Exception e) {
                    java.util.logging.Logger.getLogger("ActuaLegal").warning("No se pudo leer config.properties.");
                }
            }
        }
        return cfg;
    }

    public static Connection conectar() {
        try {
            if (p("host").isEmpty() || p("usuario").isEmpty() || p("clave").isEmpty()) {
                error = "Revisa host, usuario y clave en config.properties.";
                System.err.println("La configuración de Supabase está incompleta "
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
            error = "Falta el controlador de PostgreSQL en lib.";
            System.err.println("Falta el driver en lib/ (postgresql.jar).");
        } catch (SQLException e) {
            error = describir(e.getSQLState());
        }
        return null;
    }

    /** Comprueba la conexión antes de abrir la ventana de acceso. */
    public static boolean hayConexion() {
        try (Connection c = conectar()) {
            if (c == null) return false;
            try (java.sql.Statement s = c.createStatement()) {
                s.setQueryTimeout(10);
                s.execute("SELECT 1");
                return true;
            }
        } catch (SQLException e) {
            error = describir(e.getSQLState());
            return false;
        }
    }

    private static String p(String clave) { return p(clave, ""); }

    private static String p(String clave, String defecto) {
        String v = config().getProperty(clave);
        return (v == null || v.trim().isEmpty()) ? defecto : v.trim();
    }
}

