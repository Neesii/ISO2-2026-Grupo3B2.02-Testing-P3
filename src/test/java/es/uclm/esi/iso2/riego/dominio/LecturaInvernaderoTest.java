package es.uclm.esi.iso2.riego.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalTime;

import org.junit.jupiter.api.Test;

/** Comprueba que la lectura guarda los datos tal cual y que los mensajes de error son claros. */
class LecturaInvernaderoTest {

    @Test
    void guardaLosDatos() throws LecturaInvalidaException {
        LecturaInvernadero lectura = new LecturaInvernadero(35.5, 22.0, true, LocalTime.of(9, 30));
        assertEquals(35.5, lectura.getHumedadSuelo());
        assertEquals(22.0, lectura.getTemperatura());
        assertTrue(lectura.isPrevisionLluvia());
        assertEquals(LocalTime.of(9, 30), lectura.getHora());
    }

    @Test
    void previsionLluviaFalsa() throws LecturaInvalidaException {
        assertFalse(new LecturaInvernadero(50, 15, false, LocalTime.NOON).isPrevisionLluvia());
    }

    @Test
    void admiteLosLimitesDelDominio() throws LecturaInvalidaException {
        new LecturaInvernadero(0, -50, false, LocalTime.MIDNIGHT);
        new LecturaInvernadero(100, 60, false, LocalTime.of(23, 59));
    }

    @Test
    void losMensajesDeErrorIncluyenElValorRecibido() {
        assertTrue(new HumedadFueraDeRangoException(120.0).getMessage().contains("120.0"));
        assertTrue(new TemperaturaFueraDeRangoException(80.0).getMessage().contains("80.0"));
        assertTrue(new HoraNulaException().getMessage().contains("nula"));
    }
}
