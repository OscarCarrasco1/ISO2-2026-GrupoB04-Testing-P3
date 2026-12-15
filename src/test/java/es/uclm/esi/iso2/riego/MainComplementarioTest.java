package es.uclm.esi.iso2.riego;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Prueba complementaria del punto de entrada redirigiendo los flujos
 * estandar y restaurandolos al final.
 */
@DisplayName("Main (complementario)")
@Tag("complementario")
class MainComplementarioTest {

    @Test
    @DisplayName("main ejecuta una lectura y termina")
    void mainEjecutaUnaLectura() throws Exception {
        InputStream inOriginal = System.in;
        PrintStream outOriginal = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(
                    "55\n30\nn\n10:00\nn\n".getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));

            Main.main(new String[0]);

            String salida = out.toString(StandardCharsets.UTF_8.name());
            assertTrue(salida.contains("Recomendación: Sin acción"), salida);
            assertTrue(salida.contains("Fin del programa."), salida);
        } finally {
            System.setIn(inOriginal);
            System.setOut(outOriginal);
        }
    }
}
