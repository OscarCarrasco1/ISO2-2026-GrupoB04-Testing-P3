package es.uclm.esi.iso2.riego.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * UP1: prueba directa de Recomendacion.esRiego (decision D13). Se referencian
 * los mismos casos PW que usa el PDF (PW045, PW061 y PW029).
 */
@DisplayName("Recomendacion (UP1)")
class RecomendacionTest {

    @Test
    @Tag("mcdc")
    @DisplayName("D13 con PW045: RIEGO_INTENSO es riego")
    void riegoIntensoEsRiego() {
        assertTrue(Recomendacion.RIEGO_INTENSO.esRiego());
    }

    @Test
    @Tag("mcdc")
    @DisplayName("D13 con PW061: RIEGO_LIGERO es riego")
    void riegoLigeroEsRiego() {
        assertTrue(Recomendacion.RIEGO_LIGERO.esRiego());
    }

    @Test
    @Tag("mcdc")
    @DisplayName("D13 con PW029: SIN_ACCION no es riego")
    void sinAccionNoEsRiego() {
        assertFalse(Recomendacion.SIN_ACCION.esRiego());
    }

    @Test
    @Tag("complementario")
    @DisplayName("Solo los riegos devuelven true y descripciones correctas")
    void restoDeValores() {
        for (Recomendacion r : Recomendacion.values()) {
            boolean esperado = r == Recomendacion.RIEGO_INTENSO || r == Recomendacion.RIEGO_LIGERO;
            assertEquals(esperado, r.esRiego(), r.name());
        }
        assertEquals("Riego Intenso", Recomendacion.RIEGO_INTENSO.getDescripcion());
        assertEquals("Sin acción", Recomendacion.SIN_ACCION.getDescripcion());
    }
}
