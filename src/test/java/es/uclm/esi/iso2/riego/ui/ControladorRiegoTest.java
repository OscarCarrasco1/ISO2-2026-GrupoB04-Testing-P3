package es.uclm.esi.iso2.riego.ui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import es.uclm.esi.iso2.riego.dominio.RecomendadorRiego;
import es.uclm.esi.iso2.riego.soporte.CasosPrueba;
import es.uclm.esi.iso2.riego.soporte.CasosPrueba.CasoGuion;

/**
 * UP3: bucle principal de ControladorRiego con un doble de IConsola en memoria.
 * Cada guion reproduce un caso CT del Anexo B.
 */
@DisplayName("ControladorRiego (UP3)")
class ControladorRiegoTest {

    static Stream<CasoGuion> guiones() {
        return CasosPrueba.guiones().stream();
    }

    static Stream<CasoGuion> decisiones() {
        return CasosPrueba.guionesPorIds("CT01", "CT02", "CT03", "CT06", "CT07").stream();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("guiones")
    @Tag("eachuse")
    @DisplayName("Each use CT01-CT10")
    void ejecutarGuion(CasoGuion caso) {
        ConsolaEnMemoria consola = new ConsolaEnMemoria(caso.lineas());
        new ControladorRiego(consola, new RecomendadorRiego()).ejecutar();
        assertFragmentosEnOrden(caso, consola.salidas());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("decisiones")
    @Tag("decisiones")
    @Tag("mcdc")
    @DisplayName("Decisiones / MC/DC UP3")
    void decisionesYMcDc(CasoGuion caso) {
        ConsolaEnMemoria consola = new ConsolaEnMemoria(caso.lineas());
        new ControladorRiego(consola, new RecomendadorRiego()).ejecutar();
        assertFragmentosEnOrden(caso, consola.salidas());
    }

    private void assertFragmentosEnOrden(CasoGuion caso, List<String> salidas) {
        StringBuilder texto = new StringBuilder();
        for (String linea : salidas) {
            texto.append(linea).append('\n');
        }
        String completo = texto.toString();
        int desde = 0;
        for (String fragmento : caso.fragmentosEsperados()) {
            int pos = completo.indexOf(fragmento, desde);
            assertTrue(pos >= 0, caso.id() + ": no aparece '" + fragmento + "' en:\n" + completo);
            desde = pos + fragmento.length();
        }
    }

    /** Doble de IConsola: devuelve las lineas del guion y graba lo escrito. */
    static final class ConsolaEnMemoria implements IConsola {

        private final Deque<String> entradas;
        private final List<String> salidas = new ArrayList<>();

        ConsolaEnMemoria(List<String> lineas) {
            this.entradas = new ArrayDeque<>(lineas);
        }

        @Override
        public void escribir(String mensaje) {
            salidas.add(mensaje);
        }

        @Override
        public String leerLinea(String mensaje) {
            salidas.add(mensaje);
            return entradas.pollFirst();
        }

        List<String> salidas() {
            return salidas;
        }
    }
}
