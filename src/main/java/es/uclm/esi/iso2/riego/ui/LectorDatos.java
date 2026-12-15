package es.uclm.esi.iso2.riego.ui;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

import es.uclm.esi.iso2.riego.excepciones.HoraInvalidaException;
import es.uclm.esi.iso2.riego.excepciones.LecturaInvalidaException;

/**
 * Convierte el texto introducido por el usuario a los tipos del dominio.
 * Los formatos incorrectos se notifican con excepciones.
 */
public class LectorDatos {

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("H:mm")
            .withResolverStyle(ResolverStyle.STRICT);

    /** Admite coma o punto decimal ("12,5" o "12.5"). */
    public double leerDecimal(String texto, String campo) throws LecturaInvalidaException {
        if (texto == null || texto.isBlank()) {
            throw new LecturaInvalidaException("El campo " + campo + " es obligatorio");
        }
        String limpio = texto.trim().replace(',', '.');
        if (limpio.endsWith("d") || limpio.endsWith("D") || limpio.endsWith("f") || limpio.endsWith("F")) {
            throw new LecturaInvalidaException("El campo " + campo + " debe ser numérico: " + texto);
        }
        try {
            return Double.parseDouble(limpio);
        } catch (NumberFormatException e) {
            throw new LecturaInvalidaException("El campo " + campo + " debe ser numérico: " + texto);
        }
    }

    /** Admite s/si/sí/n/no (sin distinguir mayúsculas). */
    public boolean leerSiNo(String texto, String campo) throws LecturaInvalidaException {
        if (texto == null) {
            throw new LecturaInvalidaException("El campo " + campo + " es obligatorio");
        }
        switch (texto.trim().toLowerCase(Locale.ROOT)) {
            case "s":
            case "si":
            case "sí":
                return true;
            case "n":
            case "no":
                return false;
            default:
                throw new LecturaInvalidaException("El campo " + campo + " debe ser S o N: " + texto);
        }
    }

    /** Formato H:mm o HH:mm (por ejemplo 9:30 o 13:05). */
    public LocalTime leerHora(String texto) throws HoraInvalidaException {
        if (texto == null || texto.isBlank()) {
            throw new HoraInvalidaException("La hora es obligatoria");
        }
        try {
            return LocalTime.parse(texto.trim(), FORMATO_HORA);
        } catch (DateTimeParseException e) {
            throw new HoraInvalidaException("La hora debe tener formato HH:mm: " + texto);
        }
    }
}
