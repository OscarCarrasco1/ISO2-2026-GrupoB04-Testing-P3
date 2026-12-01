package es.uclm.esi.iso2.riego.dominio;

/**
 * Posibles recomendaciones que devuelve el sistema.
 */
public enum Recomendacion {

    RIEGO_INTENSO("Riego Intenso"),
    RIEGO_LIGERO("Riego Ligero"),
    NO_REGAR("No Regar"),
    DRENAJE_EMERGENCIA("Drenaje de Emergencia"),
    RIEGO_CRITICO("Riego Crítico"),
    POSPONER_RIEGO("Posponer riego (franja de máxima insolación)"),
    SIN_ACCION("Sin acción");

    private final String descripcion;

    Recomendacion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    /** Indica si la recomendación supone regar (y por tanto puede posponerse). */
    public boolean esRiego() {
        return this == RIEGO_INTENSO || this == RIEGO_LIGERO;
    }
}
