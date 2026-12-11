package es.uclm.esi.iso2.riego.dominio;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/** Apartado 9 del PDF: cobertura MC/DC, casos MC-01 a MC-34 (CSV, y MC-11 aparte). */
class McdcTest {

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/riego-mcdc.csv", numLinesToSkip = 1)
    void mcdc(String caso, double humedad, double temperatura, boolean lluvia, LocalTime hora,
            String esperado) throws LecturaInvalidaException {
        ComprobadorCaso.comprobar(humedad, temperatura, lluvia, hora, esperado);
    }

    @Test
    @DisplayName("MC-11")
    void lecturaNulaLanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new RiegoServiceImpl().recomendar(null));
    }
}
