package model;

import java.nio.file.Files;
import java.nio.file.Path;

/** Mantiene juntas las dos configuraciones aunque cambie "Iniciar en" del acceso directo. */
public final class ConfiguracionWindows {
    private ConfiguracionWindows() {}
    private static final Path BASE = elegir(System.getProperty("jpackage.app-path", ""),
            Path.of("").toAbsolutePath());

    static Path elegir(String ejecutable, Path trabajo) {
        if (!ejecutable.isBlank()) {
            Path carpeta = Path.of(ejecutable).toAbsolutePath().getParent();
            if (carpeta != null) {
                for (Path base : new Path[]{carpeta, carpeta.resolve("app")}) {
                    if (Files.isRegularFile(base.resolve("config.properties"))
                            || Files.isRegularFile(base.resolve("auth.properties"))) return base;
                }
            }
        }
        return trabajo;
    }

    static Path archivo(String nombre) { return BASE.resolve(nombre); }

    public static String comprobar() {
        for (String nombre : new String[]{"config.properties", "auth.properties"}) {
            if (!Files.isRegularFile(archivo(nombre)) || !Files.isReadable(archivo(nombre))) {
                return "No se puede leer " + nombre + ".\nCarpeta consultada: " + BASE
                        + "\nComprueba que ambos archivos estén juntos y sin extensión .txt.";
            }
        }
        return "";
    }
}


