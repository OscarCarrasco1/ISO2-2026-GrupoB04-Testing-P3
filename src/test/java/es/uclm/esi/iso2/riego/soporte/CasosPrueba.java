package es.uclm.esi.iso2.riego.soporte;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import es.uclm.esi.iso2.riego.dominio.Recomendacion;
import es.uclm.esi.iso2.riego.excepciones.LecturaInvalidaException;

/**
 * Datos de los casos de prueba tal y como aparecen en el PDF de diseño.
 * Este soporte solo contiene datos y utilidades de construccion; no reproduce
 * la logica de produccion.
 */
public final class CasosPrueba {

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("H:mm");

    private CasosPrueba() {
    }

    /** Caso de la unidad UP1 (LecturaSensores / RecomendadorRiego). */
    public record CasoUP1(
            String id,
            double humedad,
            double temperatura,
            boolean lluvia,
            LocalTime hora,
            Recomendacion esperada,
            Class<? extends LecturaInvalidaException> excepcion) {

        @Override
        public String toString() {
            return id;
        }
    }

    /** Caso de leerDecimal. */
    public record CasoDecimal(String id, String texto, Double esperado,
            Class<? extends LecturaInvalidaException> excepcion, String mensajeEsperado) {

        @Override
        public String toString() {
            return id;
        }
    }

    /** Caso de leerSiNo. */
    public record CasoSiNo(String id, String texto, Boolean esperado,
            Class<? extends LecturaInvalidaException> excepcion, String mensajeEsperado) {

        @Override
        public String toString() {
            return id;
        }
    }

    /** Caso de leerHora. */
    public record CasoHora(String id, String texto, LocalTime esperado,
            Class<? extends LecturaInvalidaException> excepcion, String mensajeEsperado) {

        @Override
        public String toString() {
            return id;
        }
    }

    /** Guion de entrada/salida de ControladorRiego. */
    public record CasoGuion(String id, List<String> lineas, List<String> fragmentosEsperados) {

        @Override
        public String toString() {
            return id;
        }
    }

    // ---------------------------------------------------------------- UP1: PW

    public static List<CasoUP1> pairwise() {
        try (InputStream is = CasosPrueba.class.getResourceAsStream("/pairwise_completo_riego.csv")) {
            if (is == null) {
                throw new IllegalStateException("No se encuentra pairwise_completo_riego.csv");
            }
            BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
            List<CasoUP1> casos = new ArrayList<>();
            String linea = br.readLine(); // cabecera
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                String[] c = linea.split(";", -1);
                casos.add(new CasoUP1(
                        c[0].trim(),
                        parseDecimal(c[5]),
                        parseDecimal(c[6]),
                        parseLluvia(c[7]),
                        LocalTime.parse(c[8].trim(), FORMATO_HORA),
                        Recomendacion.valueOf(c[9].trim()),
                        null));
            }
            return casos;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static List<CasoUP1> pairwisePorIds(String... ids) {
        List<String> seleccion = Arrays.asList(ids);
        return pairwise().stream().filter(c -> seleccion.contains(c.id())).toList();
    }

    // ------------------------------------------------------------- UP1: EU/IN

    public static List<CasoUP1> eachUse() {
        return List.of(
                ok("EU01", 0, -50, false, "00:00", Recomendacion.SIN_ACCION),
                ok("EU02", 5, -20, true, "08:00", Recomendacion.NO_REGAR),
                ok("EU03", 9.99, 4.99, false, "11:59", Recomendacion.SIN_ACCION),
                ok("EU04", 10, 5, true, "12:00", Recomendacion.NO_REGAR),
                ok("EU05", 15, 15, false, "14:00", Recomendacion.SIN_ACCION),
                ok("EU06", 19.99, 25, true, "16:00", Recomendacion.NO_REGAR),
                ok("EU07", 20, 25.01, false, "16:01", Recomendacion.RIEGO_LIGERO),
                ok("EU08", 30, 40, true, "20:00", Recomendacion.NO_REGAR),
                ok("EU09", 39.99, 60, false, "23:59", Recomendacion.RIEGO_LIGERO),
                ok("EU10", 40, -50, true, "00:00", Recomendacion.SIN_ACCION),
                ok("EU11", 40.01, -20, false, "08:00", Recomendacion.SIN_ACCION),
                ok("EU12", 50, 4.99, true, "11:59", Recomendacion.SIN_ACCION),
                ok("EU13", 60, 5, false, "12:00", Recomendacion.SIN_ACCION),
                ok("EU14", 60.01, 15, true, "14:00", Recomendacion.SIN_ACCION),
                ok("EU15", 80, 25, false, "16:00", Recomendacion.SIN_ACCION),
                ok("EU16", 100, 25.01, true, "16:01", Recomendacion.SIN_ACCION));
    }

    public static List<CasoUP1> invalidos() {
        return List.of(
                mal("IN01", -5, 15, false, "08:00",
                        es.uclm.esi.iso2.riego.excepciones.HumedadInvalidaException.class),
                mal("IN02", -0.01, 15, false, "08:00",
                        es.uclm.esi.iso2.riego.excepciones.HumedadInvalidaException.class),
                mal("IN03", 100.01, 15, false, "08:00",
                        es.uclm.esi.iso2.riego.excepciones.HumedadInvalidaException.class),
                mal("IN04", 120, 15, false, "08:00",
                        es.uclm.esi.iso2.riego.excepciones.HumedadInvalidaException.class),
                mal("IN05", Double.NaN, 15, false, "08:00",
                        es.uclm.esi.iso2.riego.excepciones.HumedadInvalidaException.class),
                mal("IN06", Double.POSITIVE_INFINITY, 15, false, "08:00",
                        es.uclm.esi.iso2.riego.excepciones.HumedadInvalidaException.class),
                mal("IN07", 30, -80, false, "08:00",
                        es.uclm.esi.iso2.riego.excepciones.TemperaturaInvalidaException.class),
                mal("IN08", 30, -50.01, false, "08:00",
                        es.uclm.esi.iso2.riego.excepciones.TemperaturaInvalidaException.class),
                mal("IN09", 30, 60.01, false, "08:00",
                        es.uclm.esi.iso2.riego.excepciones.TemperaturaInvalidaException.class),
                mal("IN10", 30, 75, false, "08:00",
                        es.uclm.esi.iso2.riego.excepciones.TemperaturaInvalidaException.class),
                mal("IN11", 30, Double.NaN, false, "08:00",
                        es.uclm.esi.iso2.riego.excepciones.TemperaturaInvalidaException.class),
                mal("IN12", 30, Double.NEGATIVE_INFINITY, false, "08:00",
                        es.uclm.esi.iso2.riego.excepciones.TemperaturaInvalidaException.class),
                mal("IN13", 30, 15, false, null,
                        es.uclm.esi.iso2.riego.excepciones.HoraInvalidaException.class));
    }

    public static List<CasoUP1> invalidosPorIds(String... ids) {
        List<String> seleccion = Arrays.asList(ids);
        return invalidos().stream().filter(c -> seleccion.contains(c.id())).toList();
    }

    // ---------------------------------------------------------------- UP2

    public static List<CasoDecimal> decimales() {
        Class<? extends LecturaInvalidaException> e = LecturaInvalidaException.class;
        return List.of(
                new CasoDecimal("LD01", null, null, e, "obligatorio"),
                new CasoDecimal("LD02", "", null, e, "obligatorio"),
                new CasoDecimal("LD03", "   ", null, e, "obligatorio"),
                new CasoDecimal("LD04", "55", 55.0, null, null),
                new CasoDecimal("LD05", "12,5", 12.5, null, null),
                new CasoDecimal("LD06", "12.5", 12.5, null, null),
                new CasoDecimal("LD07", " 7 ", 7.0, null, null),
                new CasoDecimal("LD08", "-3", -3.0, null, null),
                new CasoDecimal("LD09", "abc", null, e, "debe ser numérico"),
                new CasoDecimal("LD10", "1,2,3", null, e, "debe ser numérico"),
                new CasoDecimal("LD11", "12d", null, e, "debe ser numérico"),
                new CasoDecimal("LD12", "NaN", Double.NaN, null, null),
                new CasoDecimal("LD13", "1e1", 10.0, null, null));
    }

    public static List<CasoSiNo> siNo() {
        Class<? extends LecturaInvalidaException> e = LecturaInvalidaException.class;
        return List.of(
                new CasoSiNo("LS01", null, null, e, "obligatorio"),
                new CasoSiNo("LS02", "", null, e, "debe ser S o N"),
                new CasoSiNo("LS03", "s", true, null, null),
                new CasoSiNo("LS04", "S", true, null, null),
                new CasoSiNo("LS05", "si", true, null, null),
                new CasoSiNo("LS06", "SI", true, null, null),
                new CasoSiNo("LS07", "sí", true, null, null),
                new CasoSiNo("LS08", "SÍ", true, null, null),
                new CasoSiNo("LS09", "n", false, null, null),
                new CasoSiNo("LS10", "N", false, null, null),
                new CasoSiNo("LS11", "no", false, null, null),
                new CasoSiNo("LS12", "NO", false, null, null),
                new CasoSiNo("LS13", "  s  ", true, null, null),
                new CasoSiNo("LS14", "x", null, e, "debe ser S o N"),
                new CasoSiNo("LS15", "yes", null, e, "debe ser S o N"),
                new CasoSiNo("LS16", "ss", null, e, "debe ser S o N"));
    }

    public static List<CasoHora> horas() {
        Class<? extends LecturaInvalidaException> e = es.uclm.esi.iso2.riego.excepciones.HoraInvalidaException.class;
        return List.of(
                new CasoHora("LH01", null, null, e, "obligatoria"),
                new CasoHora("LH02", "", null, e, "obligatoria"),
                new CasoHora("LH03", " ", null, e, "obligatoria"),
                new CasoHora("LH04", "9:30", LocalTime.of(9, 30), null, null),
                new CasoHora("LH05", "09:30", LocalTime.of(9, 30), null, null),
                new CasoHora("LH06", "00:00", LocalTime.of(0, 0), null, null),
                new CasoHora("LH07", "23:59", LocalTime.of(23, 59), null, null),
                new CasoHora("LH08", "12:00", LocalTime.of(12, 0), null, null),
                new CasoHora("LH09", "24:00", null, e, "formato"),
                new CasoHora("LH10", "12:60", null, e, "formato"),
                new CasoHora("LH11", "9.30", null, e, "formato"),
                new CasoHora("LH12", "abc", null, e, "formato"),
                new CasoHora("LH13", "9:3", null, e, "formato"),
                new CasoHora("LH14", " 14:00 ", LocalTime.of(14, 0), null, null),
                new CasoHora("LH15", "12:00:30", null, e, "formato"));
    }

    public static List<CasoDecimal> decimalesPorIds(String... ids) {
        List<String> seleccion = Arrays.asList(ids);
        return decimales().stream().filter(c -> seleccion.contains(c.id())).toList();
    }

    public static List<CasoSiNo> siNoPorIds(String... ids) {
        List<String> seleccion = Arrays.asList(ids);
        return siNo().stream().filter(c -> seleccion.contains(c.id())).toList();
    }

    public static List<CasoHora> horasPorIds(String... ids) {
        List<String> seleccion = Arrays.asList(ids);
        return horas().stream().filter(c -> seleccion.contains(c.id())).toList();
    }

    // ---------------------------------------------------------------- UP3

    public static List<CasoGuion> guiones() {
        return List.of(
                new CasoGuion("CT01", lines("55", "30", "n", "10:00", "n"),
                        fragments("Recomendación: Sin acción", "Fin del programa.")),
                new CasoGuion("CT02", lines("30", "30", "n", "10:00", "s", "15", "30", "n", "10:00", "n"),
                        fragments("Recomendación: Riego Ligero", "Recomendación: Riego Intenso",
                                "Fin del programa.")),
                new CasoGuion("CT03", lines("abc", "n"),
                        fragments("Error: El campo humedad debe ser numérico: abc", "Fin del programa.")),
                new CasoGuion("CT04", lines("120", "30", "n", "10:00", "s", "80", "2", "n", "10:00", "n"),
                        fragments("Error: La humedad debe estar entre 0.0 y 100.0 %: 120.0",
                                "Recomendación: Drenaje de Emergencia", "Fin del programa.")),
                new CasoGuion("CT05", lines(),
                        fragments("Error: El campo humedad es obligatorio", "Fin del programa.")),
                new CasoGuion("CT06", lines("30", "30", "n", "10:00", "quizá"),
                        fragments("Recomendación: Riego Ligero", "Fin del programa.")),
                new CasoGuion("CT07", lines("30", "30", "n", "10:00"),
                        fragments("Recomendación: Riego Ligero", "Fin del programa.")),
                new CasoGuion("CT08", lines("30", "30", "n", "25:00", "n"),
                        fragments("Error: La hora debe tener formato HH:mm: 25:00",
                                "Fin del programa.")),
                new CasoGuion("CT09", lines("30", "30", "x", "10:00", "n"),
                        fragments("Error: El campo lluvia debe ser S o N: x", "Fin del programa.")),
                new CasoGuion("CT10", lines("9", "30", "n", "13:00", "N"),
                        fragments("Recomendación: Riego Crítico", "Fin del programa.")));
    }

    public static List<CasoGuion> guionesPorIds(String... ids) {
        List<String> seleccion = Arrays.asList(ids);
        return guiones().stream().filter(c -> seleccion.contains(c.id())).toList();
    }

    // ---------------------------------------------------------------- utils

    private static CasoUP1 ok(String id, double h, double t, boolean lluvia, String hora,
            Recomendacion esperada) {
        return new CasoUP1(id, h, t, lluvia, LocalTime.parse(hora, FORMATO_HORA), esperada, null);
    }

    private static CasoUP1 mal(String id, double h, double t, boolean lluvia, String hora,
            Class<? extends LecturaInvalidaException> excepcion) {
        LocalTime hh = hora == null ? null : LocalTime.parse(hora, FORMATO_HORA);
        return new CasoUP1(id, h, t, lluvia, hh, null, excepcion);
    }

    private static double parseDecimal(String texto) {
        return Double.parseDouble(texto.trim().replace(',', '.'));
    }

    private static boolean parseLluvia(String texto) {
        String v = texto.trim();
        return v.equalsIgnoreCase("Sí") || v.equalsIgnoreCase("Si") || v.equalsIgnoreCase("S");
    }

    private static List<String> lines(String... valores) {
        return List.of(valores);
    }

    private static List<String> fragments(String... valores) {
        return List.of(valores);
    }

    /** Utilidad para comprobar la construccion de horas de los Anexos. */
    public static LocalTime hora(String texto) {
        try {
            return LocalTime.parse(texto, FORMATO_HORA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Hora no valida en los datos: " + texto, e);
        }
    }
}
