package es.uclm.esi.iso2.riego.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalTime;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import es.uclm.esi.iso2.riego.excepciones.HoraInvalidaException;
import es.uclm.esi.iso2.riego.excepciones.HumedadInvalidaException;
import es.uclm.esi.iso2.riego.excepciones.LecturaInvalidaException;
import es.uclm.esi.iso2.riego.excepciones.TemperaturaInvalidaException;
import es.uclm.esi.iso2.riego.soporte.CasosPrueba;
import es.uclm.esi.iso2.riego.soporte.CasosPrueba.CasoUP1;

/**
 * UP1: validacion del constructor de LecturaSensores (IN01-IN13) con el tipo
 * exacto de excepcion que indica el PDF.
 */
@DisplayName("LecturaSensores (UP1)")
class LecturaSensoresTest {

    static Stream<CasoUP1> invalidos() {
        return CasosPrueba.invalidos().stream();
    }

    static Stream<CasoUP1> decisiones() {
        return CasosPrueba.invalidosPorIds("IN01", "IN07", "IN13").stream();
    }

    static Stream<CasoUP1> mcdc() {
        return CasosPrueba.invalidosPorIds(
                "IN01", "IN03", "IN05", "IN07", "IN09", "IN11", "IN13").stream();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidos")
    @Tag("eachuse")
    @Tag("pairwise")
    @DisplayName("Each use / pairwise IN01-IN13")
    void casosInvalidos(CasoUP1 caso) {
        assertExcepcionExacta(caso);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("decisiones")
    @Tag("decisiones")
    @DisplayName("Cobertura de decisiones UP1 (IN)")
    void decisiones(CasoUP1 caso) {
        assertExcepcionExacta(caso);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("mcdc")
    @Tag("mcdc")
    @DisplayName("Cobertura MC/DC UP1 (IN)")
    void mcdc(CasoUP1 caso) {
        assertExcepcionExacta(caso);
    }

    @Test
    @Tag("complementario")
    @DisplayName("Constructor valido y getters")
    void constructorValidoYGetters() throws Exception {
        LecturaSensores lectura = new LecturaSensores(30, 20, true, LocalTime.of(10, 0));
        assertEquals(30, lectura.getHumedad());
        assertEquals(20, lectura.getTemperatura());
        assertTrue(lectura.isPrevisionLluvia());
        assertEquals(LocalTime.of(10, 0), lectura.getHora());
        assertTrue(lectura.toString().contains("humedad=30.0"));
    }

    @Test
    @Tag("complementario")
    @DisplayName("Setters individuales validos e invalidos")
    void settersIndividuales() throws Exception {
        LecturaSensores lectura = new LecturaSensores(30, 20, false, LocalTime.of(10, 0));

        lectura.setHumedad(50);
        assertEquals(50, lectura.getHumedad());
        assertThrows(HumedadInvalidaException.class, () -> lectura.setHumedad(101));

        lectura.setTemperatura(-10);
        assertEquals(-10, lectura.getTemperatura());
        assertThrows(TemperaturaInvalidaException.class, () -> lectura.setTemperatura(-51));

        lectura.setPrevisionLluvia(true);
        assertTrue(lectura.isPrevisionLluvia());
        lectura.setPrevisionLluvia(false);
        assertFalse(lectura.isPrevisionLluvia());

        lectura.setHora(LocalTime.of(23, 59));
        assertEquals(LocalTime.of(23, 59), lectura.getHora());
        assertThrows(HoraInvalidaException.class, () -> lectura.setHora(null));
    }

    private void assertExcepcionExacta(CasoUP1 caso) {
        LecturaInvalidaException ex = assertThrows(LecturaInvalidaException.class,
                () -> new LecturaSensores(caso.humedad(), caso.temperatura(), caso.lluvia(), caso.hora()),
                caso.id());
        assertEquals(caso.excepcion(), ex.getClass(), caso.id());
    }
}
