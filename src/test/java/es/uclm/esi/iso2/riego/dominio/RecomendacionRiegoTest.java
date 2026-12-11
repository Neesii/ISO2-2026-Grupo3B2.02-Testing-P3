package es.uclm.esi.iso2.riego.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Comprueba el texto de cada recomendación y cuáles cuentan como riego (las que se posponen). */
class RecomendacionRiegoTest {

    @Test
    void textosDelEnunciado() {
        assertEquals("Riego Intenso", RecomendacionRiego.RIEGO_INTENSO.getDescripcion());
        assertEquals("Riego Ligero", RecomendacionRiego.RIEGO_LIGERO.getDescripcion());
        assertEquals("No Regar", RecomendacionRiego.NO_REGAR.getDescripcion());
        assertEquals("Drenaje de Emergencia", RecomendacionRiego.DRENAJE_EMERGENCIA.getDescripcion());
        assertEquals("Riego Critico", RecomendacionRiego.RIEGO_CRITICO.getDescripcion());
        assertEquals("Posponer Riego", RecomendacionRiego.POSPONER_RIEGO.getDescripcion());
        assertEquals("Sin recomendacion", RecomendacionRiego.SIN_RECOMENDACION.getDescripcion());
    }

    @Test
    void esRiegoSoloEnLasTresDeRiego() {
        assertTrue(RecomendacionRiego.RIEGO_INTENSO.esRiego());
        assertTrue(RecomendacionRiego.RIEGO_LIGERO.esRiego());
        assertTrue(RecomendacionRiego.RIEGO_CRITICO.esRiego());
        assertFalse(RecomendacionRiego.NO_REGAR.esRiego());
        assertFalse(RecomendacionRiego.DRENAJE_EMERGENCIA.esRiego());
        assertFalse(RecomendacionRiego.POSPONER_RIEGO.esRiego());
        assertFalse(RecomendacionRiego.SIN_RECOMENDACION.esRiego());
    }
}
