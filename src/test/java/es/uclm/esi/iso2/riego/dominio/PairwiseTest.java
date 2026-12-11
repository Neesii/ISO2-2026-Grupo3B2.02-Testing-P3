package es.uclm.esi.iso2.riego.dominio;

import java.time.LocalTime;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/** Apartado 7 (Pairwise) del PDF: casos PW-01 a PW-32 (CSV riego-pairwise.csv). */
class PairwiseTest {

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/riego-pairwise.csv", numLinesToSkip = 1)
    void pairwise(String caso, double humedad, double temperatura, boolean lluvia, LocalTime hora, String esperado)
            throws LecturaInvalidaException {
        ComprobadorCaso.comprobar(humedad, temperatura, lluvia, hora, esperado);
    }
}
