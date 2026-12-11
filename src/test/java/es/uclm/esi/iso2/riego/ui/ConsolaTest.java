package es.uclm.esi.iso2.riego.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class ConsolaTest {

    private final ByteArrayOutputStream salida = new ByteArrayOutputStream();
    private final PrintStream pantalla = new PrintStream(salida, true, StandardCharsets.UTF_8);

    private Consola consolaCon(String texto) {
        return new Consola(new ByteArrayInputStream(texto.getBytes(StandardCharsets.UTF_8)), pantalla);
    }

    @Test
    void leerLineaMuestraElMensajeYDevuelveLaLineaSinEspacios() {
        Consola consola = consolaCon("  hola  \nsegunda\n");
        assertEquals("hola", consola.leerLinea("Dato: "));
        assertEquals("segunda", consola.leerLinea("Otro: "));
        assertEquals("Dato: Otro: ", salida.toString(StandardCharsets.UTF_8));
    }

    @Test
    void sinMasEntradaLanzaEntradaFinalizadaException() {
        Consola consola = consolaCon("");
        assertThrows(EntradaFinalizadaException.class, () -> consola.leerLinea("Dato: "));
    }

    @Test
    void escribirAnadeUnaLinea() {
        consolaCon("").escribir("texto");
        assertEquals("texto" + System.lineSeparator(), salida.toString(StandardCharsets.UTF_8));
    }

    @Test
    void noAceptaFlujosNulos() {
        assertThrows(NullPointerException.class, () -> new Consola(null, pantalla));
        assertThrows(NullPointerException.class, () -> new Consola(new ByteArrayInputStream(new byte[0]), null));
    }
}
