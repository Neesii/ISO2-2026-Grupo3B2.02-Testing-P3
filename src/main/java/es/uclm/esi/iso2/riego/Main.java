package es.uclm.esi.iso2.riego;

import es.uclm.esi.iso2.riego.dominio.RiegoServiceImpl;
import es.uclm.esi.iso2.riego.ui.AplicacionRiego;
import es.uclm.esi.iso2.riego.ui.Consola;
import es.uclm.esi.iso2.riego.ui.ConversorEntrada;

/** Arranque: crea las piezas y las conecta. Es la única clase que conoce todas las implementaciones. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Consola consola = new Consola(System.in, System.out);
        new AplicacionRiego(consola, new RiegoServiceImpl(), new ConversorEntrada()).ejecutar();
    }
}
