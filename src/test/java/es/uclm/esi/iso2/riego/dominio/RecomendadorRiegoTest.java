package es.uclm.esi.iso2.riego.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import es.uclm.esi.iso2.riego.soporte.CasosPrueba;
import es.uclm.esi.iso2.riego.soporte.CasosPrueba.CasoUP1;

/**
 * UP1: reglas de negocio de recomendar() y la conjetura sobre la lectura nula.
 * Los casos PW se leen del CSV del Anexo A. EU e IN salen de los apartados 4 y 6.
 */
@DisplayName("RecomendadorRiego (UP1)")
class RecomendadorRiegoTest {

    private final RecomendadorRiego recomendador = new RecomendadorRiego();

    static Stream<CasoUP1> pairwise() {
        return CasosPrueba.pairwise().stream();
    }

    static Stream<CasoUP1> eachUse() {
        return CasosPrueba.eachUse().stream();
    }

    static Stream<CasoUP1> decisionesUP1() {
        return CasosPrueba.pairwisePorIds(
                "PW029", "PW045", "PW002", "PW005", "PW061", "PW118").stream();
    }

    static Stream<CasoUP1> mcdcUP1() {
        return CasosPrueba.pairwisePorIds(
                "PW029", "PW045", "PW002", "PW005", "PW061", "PW118",
                "PW082", "PW088", "PW121").stream();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("pairwise")
    @Tag("pairwise")
    @DisplayName("Pairwise PW001-PW144")
    void pairwiseValidos(CasoUP1 caso) throws Exception {
        assertRecomendacion(caso);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("eachUse")
    @Tag("eachuse")
    @DisplayName("Each use EU01-EU16")
    void eachUseValidos(CasoUP1 caso) throws Exception {
        assertRecomendacion(caso);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("decisionesUP1")
    @Tag("decisiones")
    @DisplayName("Cobertura de decisiones UP1 (PW)")
    void decisionesUP1(CasoUP1 caso) throws Exception {
        assertRecomendacion(caso);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("mcdcUP1")
    @Tag("mcdc")
    @DisplayName("Cobertura MC/DC UP1 (PW)")
    void mcdcUP1(CasoUP1 caso) throws Exception {
        assertRecomendacion(caso);
    }

    @Test
    @Tag("eachuse")
    @Tag("pairwise")
    @Tag("decisiones")
    @Tag("mcdc")
    @DisplayName("CJ01: recomendar(null)")
    void cj01RecomendarNulo() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> recomendador.recomendar(null));
        assertEquals(IllegalArgumentException.class, ex.getClass());
    }

    @Test
    @Tag("eachuse")
    @Tag("pairwise")
    @Tag("decisiones")
    @Tag("mcdc")
    @DisplayName("CJ02: esFranjaInsolacion(null)")
    void cj02EsFranjaInsolacionNula() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> RecomendadorRiego.esFranjaInsolacion(null));
        assertEquals(IllegalArgumentException.class, ex.getClass());
    }

    private void assertRecomendacion(CasoUP1 caso) throws Exception {
        LecturaSensores lectura = new LecturaSensores(
                caso.humedad(), caso.temperatura(), caso.lluvia(), caso.hora());
        assertEquals(caso.esperada(), recomendador.recomendar(lectura), caso.id());
    }
}
