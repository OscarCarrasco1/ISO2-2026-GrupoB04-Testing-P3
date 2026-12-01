package es.uclm.esi.iso2.riego.excepciones;

/**
 * Excepción base: los datos de la lectura de sensores no son válidos.
 */
public class LecturaInvalidaException extends Exception {

    private static final long serialVersionUID = 1L;

    public LecturaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
