package model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.HashMap;

class ActuaLegalTest {
    @Test void jsonConLista() {
        assertEquals(Map.of("datos", java.util.List.of(true, "Ana")),
                JsonParser.parse("{\"datos\":[true,\"Ana\"]}"));
    }

    @Test void rechazaJsonIncompleto() {
        assertThrows(IllegalArgumentException.class, () -> JsonParser.parse("[true,"));
    }

    @Test void rechazaTextoSobrante() {
        assertThrows(IllegalArgumentException.class, () -> JsonParser.parse("{}x"));
    }

    @Test void conservaCerosIniciales() {
        assertEquals("00001234", new ConsultaProcesosService().normalizarRadicacion("0000-12 34"));
    }

    @Test void rechazaRadicadoCortoAntesDeConsultar() {
        assertThrows(IllegalArgumentException.class,
                () -> new ConsultaProcesosService().consultarProcesoCompletoPorRadicado("123"));
    }

    @Test void limpiarSinValor() {
        assertEquals("", SincronizadorCaso.limpiar(null));
    }

    @Test void detectaCambioDeDespacho() {
        var proceso = new ConsultaProceso.Proceso();
        proceso.setDetalle(Map.of("despacho", "Sala B"));
        var cambios = SincronizadorCaso.compararValores(Map.of("despacho", "Sala A"), proceso);
        assertEquals(1, cambios.size());
        assertEquals("Sala A", cambios.getFirst().anterior);
        assertEquals("Sala B", cambios.getFirst().nuevo);
    }

    @Test void noBorraDatosSiFallaElDetalle() {
        var proceso = new ConsultaProceso.Proceso();
        proceso.setDetalleError("Servicio indisponible");
        assertTrue(SincronizadorCaso.compararValores(Map.of("despacho", "Sala A"), proceso).isEmpty());
    }

    @Test void ignoraCambiosIdenticos() {
        var proceso = new ConsultaProceso.Proceso();
        proceso.setDetalle(Map.of("despacho", "Sala A"));
        assertTrue(SincronizadorCaso.compararValores(Map.of("despacho","Sala A"), proceso).isEmpty());
    }

    @Test void admiteAdicionalesNulos() {
        Caso caso = new Caso();
        caso.setCamposAdicionales(null);
        assertTrue(caso.getCamposAdicionales().isEmpty());
    }

    @Test void conservaUnaCopiaDelMapa() {
        Caso caso = new Caso();
        var datos = new HashMap<String,Object>();
        datos.put("campo","antes");
        caso.setCamposAdicionales(datos);
        datos.clear();
        assertEquals("antes", caso.getCamposAdicionales().get("campo"));
    }
}

