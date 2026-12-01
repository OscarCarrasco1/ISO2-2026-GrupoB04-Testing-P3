package es.uclm.esi.iso2.riego.ui;

/**
 * Operaciones básicas de entrada/salida. Se usa una interfaz para poder
 * sustituir el teclado y la pantalla por dobles en las pruebas.
 */
public interface IConsola {

    void escribir(String mensaje);

    /** Escribe el mensaje y devuelve la línea leída (null si no hay más entrada). */
    String leerLinea(String mensaje);
}
