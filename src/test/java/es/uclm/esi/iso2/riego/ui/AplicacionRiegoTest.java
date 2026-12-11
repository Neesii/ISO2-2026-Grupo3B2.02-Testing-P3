package es.uclm.esi.iso2.riego.ui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import es.uclm.esi.iso2.riego.dominio.RiegoServiceImpl;

class AplicacionRiegoTest {

    /** Ejecuta la aplicación con las líneas dadas como teclado y devuelve lo que sale por pantalla. */
    private String ejecutar(String... lineas) {
        String teclado = String.join("\n", lineas) + (lineas.length > 0 ? "\n" : "");
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Consola consola = new Consola(new ByteArrayInputStream(teclado.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(salida, true, StandardCharsets.UTF_8));
        new AplicacionRiego(consola, new RiegoServiceImpl(), new ConversorEntrada()).ejecutar();
        return salida.toString(StandardCharsets.UTF_8);
    }

    @Test
    void unaRecomendacionYSalir() {
        String pantalla = ejecutar("15", "30", "n", "09:00", "n");
        assertTrue(pantalla.contains("Recomendacion: Riego Intenso"));
        assertTrue(pantalla.contains("Hasta pronto!"));
    }

    @Test
    void variasRecomendacionesSeguidasConComaDecimal() {
        String pantalla = ejecutar("15,5", "30", "no", "14:00", "s", "5", "10", "s", "09:00", "n");
        assertTrue(pantalla.contains("Recomendacion: Posponer Riego"));
        assertTrue(pantalla.contains("Recomendacion: No Regar"));
    }

    @Test
    void vuelveAPedirLosDatosQueNoTienenFormato() {
        String pantalla = ejecutar("abc", "15", "30", "quizas", "n", "25:00", "09:00", "n");
        assertTrue(pantalla.contains("\"abc\" no es un numero valido."));
        assertTrue(pantalla.contains("Responde s o n."));
        assertTrue(pantalla.contains("\"25:00\" no es una hora valida (HH:mm)."));
        assertTrue(pantalla.contains("Recomendacion: Riego Intenso"));
    }

    @Test
    void explicaQueLaLecturaNoEsValida() {
        String pantalla = ejecutar("150", "30", "n", "09:00", "n");
        assertTrue(pantalla.contains("No se puede recomendar: La humedad del suelo debe estar entre 0 y 100 %"));
        assertFalse(pantalla.contains("Recomendacion:"));
    }

    @Test
    void terminaSiSeAcabaLaEntrada() {
        String pantalla = ejecutar("15", "30");
        assertTrue(pantalla.contains("Hasta pronto!"));
        assertFalse(pantalla.contains("Recomendacion:"));
    }

    @Test
    void noAceptaPiezasNulas() {
        Consola consola = new Consola(new ByteArrayInputStream(new byte[0]), new PrintStream(new ByteArrayOutputStream()));
        RiegoServiceImpl servicio = new RiegoServiceImpl();
        ConversorEntrada conversor = new ConversorEntrada();
        assertThrows(NullPointerException.class, () -> new AplicacionRiego(null, servicio, conversor));
        assertThrows(NullPointerException.class, () -> new AplicacionRiego(consola, null, conversor));
        assertThrows(NullPointerException.class, () -> new AplicacionRiego(consola, servicio, null));
    }
}
