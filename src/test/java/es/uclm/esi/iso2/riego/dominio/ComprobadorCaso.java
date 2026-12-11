package es.uclm.esi.iso2.riego.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalTime;
import java.util.Map;

/**
 * Comprueba un caso de los CSV del Paso 2: si la columna "esperado" es el nombre de una
 * excepción, la lectura debe fallar al crearse; si no, es una constante de RecomendacionRiego.
 */
final class ComprobadorCaso {

    private static final Map<String, Class<? extends LecturaInvalidaException>> EXCEPCIONES = Map.of(
            "HumedadFueraDeRangoException", HumedadFueraDeRangoException.class,
            "TemperaturaFueraDeRangoException", TemperaturaFueraDeRangoException.class,
            "HoraNulaException", HoraNulaException.class);

    private static final IRiegoService SERVICIO = new RiegoServiceImpl();

    private ComprobadorCaso() {
    }

    static void comprobar(double humedad, double temperatura, boolean lluvia, LocalTime hora, String esperado)
            throws LecturaInvalidaException {
        if (esperado.endsWith("Exception")) {
            Class<? extends LecturaInvalidaException> clase = EXCEPCIONES.get(esperado);
            LecturaInvalidaException lanzada = assertThrows(clase,
                    () -> new LecturaInvernadero(humedad, temperatura, lluvia, hora));
            assertSame(clase, lanzada.getClass());
        } else {
            LecturaInvernadero lectura = new LecturaInvernadero(humedad, temperatura, lluvia, hora);
            assertEquals(RecomendacionRiego.valueOf(esperado), SERVICIO.recomendar(lectura));
        }
    }
}
