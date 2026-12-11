package es.uclm.esi.iso2.riego.dominio;

import java.time.LocalTime;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/** Apartado 5 (Combinatoria) del PDF: casos CB-001 a CB-256 (CSV riego-combinatoria.csv). */
class CombinatoriaTest {

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/riego-combinatoria.csv", numLinesToSkip = 1)
    void combinatoria(String caso, double humedad, double temperatura, boolean lluvia, LocalTime hora, String esperado)
            throws LecturaInvalidaException {
        ComprobadorCaso.comprobar(humedad, temperatura, lluvia, hora, esperado);
    }
}
