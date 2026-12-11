package es.uclm.esi.iso2.riego.dominio;

import java.time.LocalTime;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/** Apartado 6 (Each use) del PDF: casos EU-01 a EU-20 (CSV riego-each-use.csv). */
class EachUseTest {

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/riego-each-use.csv", numLinesToSkip = 1)
    void eachUse(String caso, double humedad, double temperatura, boolean lluvia, LocalTime hora, String esperado)
            throws LecturaInvalidaException {
        ComprobadorCaso.comprobar(humedad, temperatura, lluvia, hora, esperado);
    }
}
