package es.uclm.esi.iso2.riego.dominio;

/**
 * Contrato del componente que decide el ciclo de riego.
 */
public interface IRecomendadorRiego {

    /**
     * Devuelve la recomendación para una lectura de sensores.
     *
     * @param lectura lectura ya validada (no nula)
     * @return recomendación del sistema
     * @throws IllegalArgumentException si la lectura es nula
     */
    Recomendacion recomendar(LecturaSensores lectura);
}
