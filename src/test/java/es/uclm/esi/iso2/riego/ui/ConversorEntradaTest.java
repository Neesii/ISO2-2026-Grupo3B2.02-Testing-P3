package es.uclm.esi.iso2.riego.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ConversorEntradaTest {

    private final ConversorEntrada conversor = new ConversorEntrada();

    @Test
    void numeroConPuntoYConComa() throws FormatoInvalidoException {
        assertEquals(35.5, conversor.convertirNumero("35.5"));
        assertEquals(35.5, conversor.convertirNumero(" 35,5 "));
        assertEquals(-4.0, conversor.convertirNumero("-4"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "  ", "abc", "NaN", "Infinity", "1,2,3" })
    void numeroInvalido(String texto) {
        assertThrows(FormatoInvalidoException.class, () -> conversor.convertirNumero(texto));
    }

    @ParameterizedTest
    @ValueSource(strings = { "s", "si", "sí", "S", "SÍ", " Si " })
    void respuestasAfirmativas(String texto) throws FormatoInvalidoException {
        assertTrue(conversor.convertirSiNo(texto));
    }

    @ParameterizedTest
    @ValueSource(strings = { "n", "no", "N", " NO " })
    void respuestasNegativas(String texto) throws FormatoInvalidoException {
        assertFalse(conversor.convertirSiNo(texto));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "quizas", "1", "sii" })
    void respuestaSiNoInvalida(String texto) {
        assertThrows(FormatoInvalidoException.class, () -> conversor.convertirSiNo(texto));
    }

    @Test
    void horaValida() throws FormatoInvalidoException {
        assertEquals(LocalTime.of(0, 0), conversor.convertirHora("00:00"));
        assertEquals(LocalTime.of(12, 0), conversor.convertirHora("12:00"));
        assertEquals(LocalTime.of(23, 59), conversor.convertirHora(" 23:59 "));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "24:00", "12:60", "9:00", "12.30", "mediodia", "12:00:00" })
    void horaInvalida(String texto) {
        assertThrows(FormatoInvalidoException.class, () -> conversor.convertirHora(texto));
    }
}
