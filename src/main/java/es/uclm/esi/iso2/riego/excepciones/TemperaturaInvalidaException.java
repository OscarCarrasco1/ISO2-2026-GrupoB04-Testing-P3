package es.uclm.esi.iso2.riego.excepciones;

/**
 * La temperatura ambiente está fuera del rango [-50, 60] ºC o no es un número.
 */
public class TemperaturaInvalidaException extends LecturaInvalidaException {

    private static final long serialVersionUID = 1L;

    public TemperaturaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
