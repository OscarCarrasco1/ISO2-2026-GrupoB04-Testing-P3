package es.uclm.esi.iso2.riego.dominio;

import java.time.LocalTime;

/**
 * Implementación de las reglas de negocio del riego.
 * El orden de evaluación (prioridad) está justificado en el README.
 */
public class RecomendadorRiego implements IRecomendadorRiego {

    public static final double HUMEDAD_CRITICA = 10.0;
    public static final double HUMEDAD_BAJA = 20.0;
    public static final double HUMEDAD_MEDIA = 40.0;
    public static final double HUMEDAD_ALTA = 60.0;
    public static final double TEMPERATURA_CALOR = 25.0;
    public static final double TEMPERATURA_HELADA = 5.0;
    public static final LocalTime INICIO_INSOLACION = LocalTime.of(12, 0);
    public static final LocalTime FIN_INSOLACION = LocalTime.of(16, 0);

    @Override
    public Recomendacion recomendar(LecturaSensores lectura) {
        if (lectura == null) {
            throw new IllegalArgumentException("La lectura no puede ser nula");
        }
        double humedad = lectura.getHumedad();
        double temperatura = lectura.getTemperatura();
        boolean lluvia = lectura.isPrevisionLluvia();
        boolean insolacion = esFranjaInsolacion(lectura.getHora());

        // 1. Seguridad: riesgo de congelación de raíces.
        if (humedad > HUMEDAD_ALTA && temperatura < TEMPERATURA_HELADA) {
            return Recomendacion.DRENAJE_EMERGENCIA;
        }
        // 2. Lluvia inminente con suelo no saturado: no se riega.
        if (lluvia && humedad < HUMEDAD_MEDIA) {
            return Recomendacion.NO_REGAR;
        }
        // 3. Excepción de la franja de insolación: humedad crítica.
        if (insolacion && humedad < HUMEDAD_CRITICA) {
            return Recomendacion.RIEGO_CRITICO;
        }
        // 4. Reglas de riego normales.
        // En Riego Intenso no se comprueba !lluvia: si llegamos aquí con humedad < 20
        // y lluvia, ya habríamos devuelto NO_REGAR en la regla 2 (la condición sería
        // siempre cierta y haría imposible la cobertura MC/DC).
        Recomendacion riego = Recomendacion.SIN_ACCION;
        if (humedad < HUMEDAD_BAJA && temperatura > TEMPERATURA_CALOR) {
            riego = Recomendacion.RIEGO_INTENSO;
        } else if (humedad >= HUMEDAD_BAJA && humedad <= HUMEDAD_MEDIA && temperatura > TEMPERATURA_CALOR
                && !lluvia) {
            riego = Recomendacion.RIEGO_LIGERO;
        }
        // 5. En la franja de insolación se pospone cualquier riego.
        if (insolacion && riego.esRiego()) {
            return Recomendacion.POSPONER_RIEGO;
        }
        return riego;
    }

    /**
     * Franja de máxima insolación: de 12:00 a 16:00, ambos extremos incluidos.
     */
    public static boolean esFranjaInsolacion(LocalTime hora) {
        if (hora == null) {
            throw new IllegalArgumentException("La hora no puede ser nula");
        }
        return !hora.isBefore(INICIO_INSOLACION) && !hora.isAfter(FIN_INSOLACION);
    }
}
