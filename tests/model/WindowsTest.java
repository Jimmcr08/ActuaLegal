package model;
import java.nio.file.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class WindowsTest {
    @TempDir Path carpeta;
    @Test void reconoceCarpetaDelEjecutable() throws Exception {
        Files.createFile(carpeta.resolve("config.properties"));
        assertEquals(carpeta, ConfiguracionWindows.elegir(carpeta.resolve("ActuaLegal.exe").toString(), carpeta.resolve("otra")));
    }
    @Test void reconoceCarpetaApp() throws Exception {
        Path app = Files.createDirectory(carpeta.resolve("app"));
        Files.createFile(app.resolve("auth.properties"));
        assertEquals(app, ConfiguracionWindows.elegir(carpeta.resolve("ActuaLegal.exe").toString(), carpeta));
    }
    @Test void conservaInicioDesdeEditor() {
        assertEquals(carpeta, ConfiguracionWindows.elegir("", carpeta));
    }
    @Test void distingueRedYCredenciales() {
        assertTrue(FuenteDatos.describir("28P01").contains("credenciales"));
        assertTrue(FuenteDatos.describir("08001").contains("internet"));
    }
}

