package es.uclm.esi.iso2.riego;

import java.time.LocalTime;

/**
 * Implementación de las reglas de riego. Las reglas se evalúan por orden de prioridad (ver DECISIONS.md).
 */
public class RiegoServiceImpl implements IRiegoService {

    static final double HUMEDAD_CRITICA = 10.0;
    static final double HUMEDAD_BAJA = 20.0;
    static final double HUMEDAD_MEDIA = 40.0;
    static final double HUMEDAD_ALTA = 60.0;
    static final double TEMPERATURA_CALOR = 25.0;
    static final double TEMPERATURA_HELADA = 5.0;
    static final LocalTime INICIO_INSOLACION = LocalTime.of(12, 0);
    static final LocalTime FIN_INSOLACION = LocalTime.of(16, 0);

    @Override
    public RecomendacionRiego recomendar(LecturaInvernadero lectura) {
        if (lectura == null) {
            throw new IllegalArgumentException("La lectura no puede ser nula");
        }
        double humedad = lectura.getHumedadSuelo();
        double temperatura = lectura.getTemperatura();
        boolean lluvia = lectura.isPrevisionLluvia();

        if (humedad > HUMEDAD_ALTA && temperatura < TEMPERATURA_HELADA) {
            return RecomendacionRiego.DRENAJE_EMERGENCIA;
        }
        if (esFranjaMaximaInsolacion(lectura.getHora())) {
            return humedad < HUMEDAD_CRITICA ? RecomendacionRiego.RIEGO_CRITICO : RecomendacionRiego.POSPONER_RIEGO;
        }
        if (humedad < HUMEDAD_MEDIA && lluvia) {
            return RecomendacionRiego.NO_REGAR;
        }
        if (temperatura > TEMPERATURA_CALOR && !lluvia) {
            if (humedad < HUMEDAD_BAJA) {
                return RecomendacionRiego.RIEGO_INTENSO;
            }
            if (humedad < HUMEDAD_MEDIA) {
                return RecomendacionRiego.RIEGO_LIGERO;
            }
        }
        return RecomendacionRiego.SIN_RECOMENDACION;
    }

    private boolean esFranjaMaximaInsolacion(LocalTime hora) {
        return !hora.isBefore(INICIO_INSOLACION) && hora.isBefore(FIN_INSOLACION);
    }
}
