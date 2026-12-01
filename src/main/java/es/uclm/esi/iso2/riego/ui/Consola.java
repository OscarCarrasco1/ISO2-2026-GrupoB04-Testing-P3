package es.uclm.esi.iso2.riego.ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/**
 * Implementación de IConsola sobre flujos de entrada y salida
 * (por defecto, teclado y pantalla).
 */
public class Consola implements IConsola {

    private final BufferedReader entrada;
    private final PrintStream salida;

    public Consola() {
        this(System.in, System.out);
    }

    public Consola(InputStream entrada, PrintStream salida) {
        this.entrada = new BufferedReader(new InputStreamReader(entrada, StandardCharsets.UTF_8));
        this.salida = salida;
    }

    @Override
    public void escribir(String mensaje) {
        salida.println(mensaje);
    }

    @Override
    public String leerLinea(String mensaje) {
        salida.print(mensaje);
        salida.flush();
        try {
            return entrada.readLine();
        } catch (IOException e) {
            throw new UncheckedIOException("Error leyendo de la entrada", e);
        }
    }
}
