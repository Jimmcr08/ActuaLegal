package View;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FormularioTest {
    @Test void buscarConTildes() {
        assertEquals("jose perez", VentanaCaso.normalizarBusqueda(" José Pérez "));
    }
    @Test void buscarRadicadoParcial() {
        assertEquals("001234", VentanaCaso.normalizarBusqueda("00-12 34"));
    }
    @Test void radicadoConSeparadores() {
        assertTrue(VentanaCaso.radicadoValido("11001-31-03-001-2025-00001-00"));
    }
    @Test void noDescartaLetrasEnSilencio() {
        assertFalse(VentanaCaso.radicadoValido("11001-31-03-001-2025-00001-00X"));
        assertFalse(VentanaCaso.radicadoValido("123"));
    }
}

