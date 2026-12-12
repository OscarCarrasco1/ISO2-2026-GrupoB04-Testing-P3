package es.uclm.esi.iso2.riego.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import es.uclm.esi.iso2.riego.excepciones.LecturaInvalidaException;
import es.uclm.esi.iso2.riego.soporte.CasosPrueba;
import es.uclm.esi.iso2.riego.soporte.CasosPrueba.CasoDecimal;
import es.uclm.esi.iso2.riego.soporte.CasosPrueba.CasoHora;
import es.uclm.esi.iso2.riego.soporte.CasosPrueba.CasoSiNo;

/**
 * UP2: conversion de texto a tipos del dominio segun el Anexo B.
 * Cada caso comprueba el valor o el tipo exacto de excepcion.
 */
@DisplayName("LectorDatos (UP2)")
class LectorDatosTest {

    private final LectorDatos lector = new LectorDatos();

    static Stream<CasoDecimal> decimales() {
        return CasosPrueba.decimales().stream();
    }

    static Stream<CasoSiNo> siNo() {
        return CasosPrueba.siNo().stream();
    }

    static Stream<CasoHora> horas() {
        return CasosPrueba.horas().stream();
    }

    static Stream<CasoDecimal> decimalesDecisiones() {
        return CasosPrueba.decimalesPorIds("LD01", "LD04", "LD09").stream();
    }

    static Stream<CasoSiNo> siNoDecisiones() {
        return CasosPrueba.siNoPorIds("LS01", "LS03", "LS09", "LS14").stream();
    }

    static Stream<CasoHora> horasDecisiones() {
        return CasosPrueba.horasPorIds("LH01", "LH05", "LH12").stream();
    }

    static Stream<CasoDecimal> decimalesMcdc() {
        return CasosPrueba.decimalesPorIds("LD01", "LD02", "LD04", "LD09").stream();
    }

    static Stream<CasoHora> horasMcdc() {
        return CasosPrueba.horasPorIds("LH01", "LH02", "LH05", "LH12").stream();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("decimales")
    @Tag("eachuse")
    @DisplayName("Each use LD01-LD13 (leerDecimal)")
    void leerDecimal(CasoDecimal caso) throws Exception {
        if (caso.esperado() == null) {
            LecturaInvalidaException ex = assertThrows(LecturaInvalidaException.class,
                    () -> lector.leerDecimal(caso.texto(), "humedad"), caso.id());
            assertEquals(caso.excepcion(), ex.getClass(), caso.id());
            assertTrue(ex.getMessage().contains(caso.mensajeEsperado()), ex.getMessage());
        } else if (Double.isNaN(caso.esperado())) {
            assertTrue(Double.isNaN(lector.leerDecimal(caso.texto(), "humedad")),
                    "Se esperaba NaN en " + caso.id());
        } else {
            assertEquals(caso.esperado(), lector.leerDecimal(caso.texto(), "humedad"), 1e-12, caso.id());
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("siNo")
    @Tag("eachuse")
    @DisplayName("Each use LS01-LS16 (leerSiNo)")
    void leerSiNo(CasoSiNo caso) throws Exception {
        if (caso.esperado() == null) {
            LecturaInvalidaException ex = assertThrows(LecturaInvalidaException.class,
                    () -> lector.leerSiNo(caso.texto(), "lluvia"), caso.id());
            assertEquals(caso.excepcion(), ex.getClass(), caso.id());
            assertTrue(ex.getMessage().contains(caso.mensajeEsperado()), ex.getMessage());
        } else {
            assertEquals(caso.esperado().booleanValue(), lector.leerSiNo(caso.texto(), "lluvia"), caso.id());
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("horas")
    @Tag("eachuse")
    @DisplayName("Each use LH01-LH15 (leerHora)")
    void leerHora(CasoHora caso) throws Exception {
        if (caso.esperado() == null) {
            LecturaInvalidaException ex = assertThrows(LecturaInvalidaException.class,
                    () -> lector.leerHora(caso.texto()), caso.id());
            assertEquals(caso.excepcion(), ex.getClass(), caso.id());
            assertTrue(ex.getMessage().contains(caso.mensajeEsperado()), ex.getMessage());
        } else {
            assertEquals(caso.esperado(), lector.leerHora(caso.texto()), caso.id());
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("decimalesDecisiones")
    @Tag("decisiones")
    @DisplayName("Decisiones UP2 (leerDecimal)")
    void decisionesDecimal(CasoDecimal caso) throws Exception {
        leerDecimal(caso);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("siNoDecisiones")
    @Tag("decisiones")
    @DisplayName("Decisiones UP2 (leerSiNo)")
    void decisionesSiNo(CasoSiNo caso) throws Exception {
        leerSiNo(caso);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("horasDecisiones")
    @Tag("decisiones")
    @DisplayName("Decisiones UP2 (leerHora)")
    void decisionesHora(CasoHora caso) throws Exception {
        leerHora(caso);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("decimalesMcdc")
    @Tag("mcdc")
    @DisplayName("MC/DC UP2 (leerDecimal)")
    void mcdcDecimal(CasoDecimal caso) throws Exception {
        leerDecimal(caso);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("siNoDecisiones")
    @Tag("mcdc")
    @DisplayName("MC/DC UP2 (leerSiNo)")
    void mcdcSiNo(CasoSiNo caso) throws Exception {
        leerSiNo(caso);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("horasMcdc")
    @Tag("mcdc")
    @DisplayName("MC/DC UP2 (leerHora)")
    void mcdcHora(CasoHora caso) throws Exception {
        leerHora(caso);
    }
}
