package model;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class ConfigAuth {

    private final String url;
    private final String clavePublica;

    public ConfigAuth() throws IOException{
        Properties propiedades = new Properties();

        //Lee auth.properties desde la carpeta de ejecucion 
        try (InputStream archivo = Files.newInputStream(
            Path.of("auth.properties")
        )){
            propiedades.load(archivo);
        }

        url = propiedades.getProperty("supabase.url", "")
                .trim()
                .replaceAll("/+$", "");

        clavePublica = propiedades.getProperty("supabase.key","")
                .trim();
        
        if (url.isEmpty() || clavePublica.isEmpty()){
            throw new IOException(
                "Falta supabase.url o supabase.key"
                + "en auth.properties"
            );
        }
    }

    public String getUrl(){
        return url;
    }

    public String getClavePublica(){
        return clavePublica;
    }
}
