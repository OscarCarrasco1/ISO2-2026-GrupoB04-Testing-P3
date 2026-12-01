package es.uclm.esi.iso2.riego.excepciones;

/**
 * La humedad del suelo está fuera del rango [0, 100] % o no es un número.
 */
public class HumedadInvalidaException extends LecturaInvalidaException {

    private static final long serialVersionUID = 1L;

    public HumedadInvalidaException(String mensaje) {
        super(mensaje);
    }
}
