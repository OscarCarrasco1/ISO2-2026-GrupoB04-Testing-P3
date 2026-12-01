package es.uclm.esi.iso2.riego.ui;

import java.time.LocalTime;

import es.uclm.esi.iso2.riego.dominio.IRecomendadorRiego;
import es.uclm.esi.iso2.riego.dominio.LecturaSensores;
import es.uclm.esi.iso2.riego.dominio.Recomendacion;
import es.uclm.esi.iso2.riego.excepciones.LecturaInvalidaException;

/**
 * Coordina la interfaz de línea de comandos con la lógica de dominio.
 * Depende solo de interfaces (IConsola, IRecomendadorRiego).
 */
public class ControladorRiego {

    private final IConsola consola;
    private final IRecomendadorRiego recomendador;
    private final LectorDatos lector;

    public ControladorRiego(IConsola consola, IRecomendadorRiego recomendador) {
        this.consola = consola;
        this.recomendador = recomendador;
        this.lector = new LectorDatos();
    }

    /** Bucle principal: pide lecturas hasta que el usuario no quiera continuar. */
    public void ejecutar() {
        consola.escribir("=== Recomendador de riego para invernaderos ===");
        boolean continuar = true;
        while (continuar) {
            try {
                LecturaSensores lectura = pedirLectura();
                Recomendacion recomendacion = recomendador.recomendar(lectura);
                consola.escribir("Recomendación: " + recomendacion.getDescripcion());
            } catch (LecturaInvalidaException e) {
                consola.escribir("Error: " + e.getMessage());
            }
            continuar = preguntarContinuar();
        }
        consola.escribir("Fin del programa.");
    }

    LecturaSensores pedirLectura() throws LecturaInvalidaException {
        double humedad = lector.leerDecimal(consola.leerLinea("Humedad del suelo (%): "), "humedad");
        double temperatura = lector.leerDecimal(consola.leerLinea("Temperatura ambiente (ºC): "), "temperatura");
        boolean lluvia = lector.leerSiNo(consola.leerLinea("¿Previsión de lluvia en 24 h? (S/N): "), "lluvia");
        LocalTime hora = lector.leerHora(consola.leerLinea("Hora actual (HH:mm): "));
        return new LecturaSensores(humedad, temperatura, lluvia, hora);
    }

    private boolean preguntarContinuar() {
        String respuesta = consola.leerLinea("¿Otra lectura? (S/N): ");
        if (respuesta == null) {
            return false;
        }
        try {
            return lector.leerSiNo(respuesta, "continuar");
        } catch (LecturaInvalidaException e) {
            return false;
        }
    }
}
