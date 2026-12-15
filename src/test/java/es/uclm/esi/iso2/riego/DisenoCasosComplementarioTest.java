package es.uclm.esi.iso2.riego;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Apartado 5: se comprueba la combinatoria maxima sin generar los 6600 casos.
 */
@DisplayName("Diseno de casos (complementario)")
@Tag("complementario")
class DisenoCasosComplementarioTest {

    @Test
    @DisplayName("Nmáx = 22 * 15 * 2 * 10 = 6600 y su desglose")
    void combinatoriaMaxima() {
        int h = 16 + 6;
        int t = 9 + 6;
        int l = 2;
        int r = 9 + 1;

        assertEquals(22, h);
        assertEquals(15, t);
        assertEquals(2, l);
        assertEquals(10, r);
        assertEquals(6600, h * t * l * r);

        assertEquals(1800, 6 * 15 * 2 * 10);
        assertEquals(1920, 16 * 6 * 2 * 10);
        assertEquals(288, 16 * 9 * 2 * 1);
        assertEquals(2592, 16 * 9 * 2 * 9);
        assertEquals(6600, 1800 + 1920 + 288 + 2592);
    }
}
