package es.uclm.esi.iso2.riego.dominio;

import java.time.LocalTime;

/**
 * Implementación de las reglas de riego del enunciado (ET.02.04). El orden de evaluación
 * está justificado en la decisión D5 del README.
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
        boolean insolacion = esFranjaMaximaInsolacion(lectura.getHora());

        // 1. Drenaje de Emergencia: no es un riego, así que la franja horaria no lo pospone.
        if (humedad > HUMEDAD_ALTA && temperatura < TEMPERATURA_HELADA) {
            return RecomendacionRiego.DRENAJE_EMERGENCIA;
        }
        // 2. Riego Crítico: en la franja de insolación, con humedad < 10 %, aunque se prevea lluvia.
        if (insolacion && humedad < HUMEDAD_CRITICA) {
            return RecomendacionRiego.RIEGO_CRITICO;
        }
        // 3. Reglas de humedad, temperatura y lluvia.
        RecomendacionRiego recomendacion = recomendarSegunClima(humedad, temperatura, lluvia);
        // 4. En la franja de insolación se pospone cualquier riego; lo que no es riego se queda igual.
        if (insolacion && recomendacion.esRiego()) {
            return RecomendacionRiego.POSPONER_RIEGO;
        }
        return recomendacion;
    }

    private RecomendacionRiego recomendarSegunClima(double humedad, double temperatura, boolean lluvia) {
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
