package es.uclm.esi.iso2.riego.excepciones;

/**
 * La hora de la lectura es nula o no tiene un formato válido (HH:mm).
 */
public class HoraInvalidaException extends LecturaInvalidaException {

    private static final long serialVersionUID = 1L;

    public HoraInvalidaException(String mensaje) {
        super(mensaje);
    }
}
