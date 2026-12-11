package es.uclm.esi.iso2.riego;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class MainTest {

    @Test
    void elProgramaFuncionaDeExtremoAExtremo() {
        InputStream tecladoOriginal = System.in;
        PrintStream pantallaOriginal = System.out;
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream("15\n30\nn\n09:00\nn\n".getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(salida, true, StandardCharsets.UTF_8));
            Main.main(new String[0]);
        } finally {
            System.setIn(tecladoOriginal);
            System.setOut(pantallaOriginal);
        }
        String pantalla = salida.toString(StandardCharsets.UTF_8);
        assertTrue(pantalla.contains("Recomendacion: Riego Intenso"));
        assertTrue(pantalla.contains("Hasta pronto!"));
    }
}
