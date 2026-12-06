package es.uclm.esi.iso2.riego;

import java.time.LocalTime;

public class Main {
    public static void main(String[] args) {
        IRiegoService service = new RiegoServiceImpl();
        LecturaInvernadero ejemplo = new LecturaInvernadero(15.0, 30.0, false, LocalTime.of(9, 0));
        System.out.println("Resultado: " + service.recomendar(ejemplo).getDescripcion());
    }
}
