package es.uclm.esi.iso2.riego.ui;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Objects;
import java.util.Scanner;

/**
 * Componente de entrada y salida por línea de comandos: lee del teclado y escribe en pantalla.
 *
 * <p>Recibe los flujos por constructor para que se pueda usar con un texto preparado
 * y una salida en memoria, sin teclado real.</p>
 */
public class Consola {

    private final Scanner lector;
    private final PrintStream pantalla;

    /**
     * @param teclado  flujo de entrada (normalmente {@code System.in})
     * @param pantalla flujo de salida (normalmente {@code System.out})
     */
    public Consola(InputStream teclado, PrintStream pantalla) {
        this.lector = new Scanner(Objects.requireNonNull(teclado, "teclado"));
        this.pantalla = Objects.requireNonNull(pantalla, "pantalla");
    }

    /**
     * Muestra un mensaje y lee la línea que escribe el usuario.
     *
     * @param mensaje texto que se muestra antes de leer
     * @return la línea leída, sin espacios al principio ni al final
     * @throws EntradaFinalizadaException si ya no hay más entrada (fin de fichero o Ctrl+Z / Ctrl+D)
     */
    public String leerLinea(String mensaje) {
        pantalla.print(mensaje);
        pantalla.flush();
        if (!lector.hasNextLine()) {
            throw new EntradaFinalizadaException();
        }
        return lector.nextLine().trim();
    }

    /**
     * Escribe una línea en pantalla.
     *
     * @param texto texto que se escribe
     */
    public void escribir(String texto) {
        pantalla.println(texto);
    }
}
