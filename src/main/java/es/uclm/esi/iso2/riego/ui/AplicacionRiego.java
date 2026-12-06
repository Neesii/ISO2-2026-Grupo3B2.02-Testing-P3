package es.uclm.esi.iso2.riego.ui;

import java.time.LocalTime;
import java.util.Objects;

import es.uclm.esi.iso2.riego.dominio.IRiegoService;
import es.uclm.esi.iso2.riego.dominio.LecturaInvalidaException;
import es.uclm.esi.iso2.riego.dominio.LecturaInvernadero;
import es.uclm.esi.iso2.riego.dominio.RecomendacionRiego;

/**
 * Diálogo con el usuario: pide los datos de los sensores, muestra la recomendación y pregunta
 * si quiere otra. Solo coordina; las reglas las aplica {@link IRiegoService}.
 */
public class AplicacionRiego {

    private final Consola consola;
    private final IRiegoService servicio;
    private final ConversorEntrada conversor;

    public AplicacionRiego(Consola consola, IRiegoService servicio, ConversorEntrada conversor) {
        this.consola = Objects.requireNonNull(consola, "consola");
        this.servicio = Objects.requireNonNull(servicio, "servicio");
        this.conversor = Objects.requireNonNull(conversor, "conversor");
    }

    /**
     * Ejecuta el programa hasta que el usuario no quiere más recomendaciones o se acaba la entrada.
     * Los mensajes van sin tildes para que se lean bien en cualquier consola de Windows (decisión D9).
     */
    public void ejecutar() {
        consola.escribir("=== Riego de invernaderos - Recomendacion del ciclo de riego ===");
        try {
            do {
                recomendarUnaVez();
            } while (pedirSiNo("Otra recomendacion? (s/n): "));
        } catch (EntradaFinalizadaException e) {
            consola.escribir("");
        }
        consola.escribir("Hasta pronto!");
    }

    private void recomendarUnaVez() {
        double humedad = pedirNumero("Humedad del suelo (%): ");
        double temperatura = pedirNumero("Temperatura ambiente (C): ");
        boolean lluvia = pedirSiNo("Hay prevision de lluvia en las proximas 24 h? (s/n): ");
        LocalTime hora = pedirHora("Hora (" + ConversorEntrada.PATRON_HORA + "): ");
        try {
            LecturaInvernadero lectura = new LecturaInvernadero(humedad, temperatura, lluvia, hora);
            RecomendacionRiego recomendacion = servicio.recomendar(lectura);
            consola.escribir("Recomendacion: " + recomendacion.getDescripcion());
        } catch (LecturaInvalidaException e) {
            consola.escribir("No se puede recomendar: " + e.getMessage());
        }
    }

    private double pedirNumero(String mensaje) {
        while (true) {
            try {
                return conversor.convertirNumero(consola.leerLinea(mensaje));
            } catch (FormatoInvalidoException e) {
                consola.escribir(e.getMessage());
            }
        }
    }

    private boolean pedirSiNo(String mensaje) {
        while (true) {
            try {
                return conversor.convertirSiNo(consola.leerLinea(mensaje));
            } catch (FormatoInvalidoException e) {
                consola.escribir(e.getMessage());
            }
        }
    }

    private LocalTime pedirHora(String mensaje) {
        while (true) {
            try {
                return conversor.convertirHora(consola.leerLinea(mensaje));
            } catch (FormatoInvalidoException e) {
                consola.escribir(e.getMessage());
            }
        }
    }
}
