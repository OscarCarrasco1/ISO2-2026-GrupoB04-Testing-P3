package es.uclm.esi.iso2.riego;

import es.uclm.esi.iso2.riego.dominio.RecomendadorRiego;
import es.uclm.esi.iso2.riego.ui.Consola;
import es.uclm.esi.iso2.riego.ui.ControladorRiego;

/**
 * Punto de entrada: monta las dependencias y arranca el programa.
 */
public class Main {

    public static void main(String[] args) {
        new ControladorRiego(new Consola(), new RecomendadorRiego()).ejecutar();
    }
}
