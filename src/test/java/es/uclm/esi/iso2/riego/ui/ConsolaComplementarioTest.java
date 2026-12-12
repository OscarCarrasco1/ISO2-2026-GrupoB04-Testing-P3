package es.uclm.esi.iso2.riego.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Pruebas complementarias de Consola sobre flujos en memoria con UTF-8.
 * No forman parte de los conjuntos disenados; solo mejoran la cobertura.
 */
@DisplayName("Consola (complementario)")
@Tag("complementario")
class ConsolaComplementarioTest {

    @Test
    @DisplayName("leerLinea devuelve la linea y escribe el mensaje")
    void leerLineaEscribePrompt() throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream("sí\n".getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Consola consola = new Consola(in, new PrintStream(out, true, StandardCharsets.UTF_8));

        assertEquals("sí", consola.leerLinea("¿Continuar? "));

        String escrito = out.toString(StandardCharsets.UTF_8.name());
        assertTrue(escrito.contains("¿Continuar? "), escrito);
    }

    @Test
    @DisplayName("leerLinea devuelve null al acabar la entrada")
    void leerLineaFinDeEntrada() throws Exception {
        Consola consola = new Consola(
                new ByteArrayInputStream(new byte[0]),
                new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
        assertNull(consola.leerLinea("> "));
    }

    @Test
    @DisplayName("escribir anade salto de linea")
    void escribirConSalto() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Consola consola = new Consola(
                new ByteArrayInputStream(new byte[0]),
                new PrintStream(out, true, StandardCharsets.UTF_8));

        consola.escribir("Fin del programa.");

        assertEquals("Fin del programa." + System.lineSeparator(),
                out.toString(StandardCharsets.UTF_8.name()));
    }
}
