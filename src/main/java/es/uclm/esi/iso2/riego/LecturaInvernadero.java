package es.uclm.esi.iso2.riego;

import java.time.LocalTime;

/**
 * Lectura inmutable de los sensores de un invernadero. Valida los rangos en el constructor.
 */
public final class LecturaInvernadero {

    public static final double TEMPERATURA_MINIMA = -50.0;
    public static final double TEMPERATURA_MAXIMA = 60.0;

    private final double humedadSuelo;
    private final double temperatura;
    private final boolean previsionLluvia;
    private final LocalTime hora;

    /**
     * @param humedadSuelo    humedad del suelo en porcentaje, en [0, 100]
     * @param temperatura     temperatura ambiente en grados Celsius, en [-50, 60]
     * @param previsionLluvia true si hay previsión de lluvia en las próximas 24 horas
     * @param hora            hora del día de la lectura (no nula)
     * @throws IllegalArgumentException si algún dato es nulo, NaN o está fuera de rango
     */
    public LecturaInvernadero(double humedadSuelo, double temperatura, boolean previsionLluvia, LocalTime hora) {
        if (Double.isNaN(humedadSuelo) || humedadSuelo < 0.0 || humedadSuelo > 100.0) {
            throw new IllegalArgumentException("La humedad del suelo debe estar en [0, 100]: " + humedadSuelo);
        }
        if (Double.isNaN(temperatura) || temperatura < TEMPERATURA_MINIMA || temperatura > TEMPERATURA_MAXIMA) {
            throw new IllegalArgumentException("La temperatura debe estar en ["
                    + TEMPERATURA_MINIMA + ", " + TEMPERATURA_MAXIMA + "]: " + temperatura);
        }
        if (hora == null) {
            throw new IllegalArgumentException("La hora no puede ser nula");
        }
        this.humedadSuelo = humedadSuelo;
        this.temperatura = temperatura;
        this.previsionLluvia = previsionLluvia;
        this.hora = hora;
    }

    public double getHumedadSuelo() {
        return humedadSuelo;
    }

    public double getTemperatura() {
        return temperatura;
    }

    public boolean isPrevisionLluvia() {
        return previsionLluvia;
    }

    public LocalTime getHora() {
        return hora;
    }
}
