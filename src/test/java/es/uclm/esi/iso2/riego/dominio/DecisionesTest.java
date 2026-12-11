package es.uclm.esi.iso2.riego.dominio;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/** Apartado 8 del PDF: cobertura de decisiones, casos CD-01 a CD-12 (CSV y un test aparte). */
class DecisionesTest {

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/riego-decisiones.csv", numLinesToSkip = 1)
    void decisiones(String caso, double humedad, double temperatura, boolean lluvia, LocalTime hora,
            String esperado) throws LecturaInvalidaException {
        ComprobadorCaso.comprobar(humedad, temperatura, lluvia, hora, esperado);
    }

    @Test
    @DisplayName("CD-01")
    void lecturaNulaLanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new RiegoServiceImpl().recomendar(null));
    }
}
