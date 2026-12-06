package es.uclm.esi.iso2.riego.dominio;

/** La temperatura no está en el rango admitido por los sensores o no es un número (NaN). */
public class TemperaturaFueraDeRangoException extends LecturaInvalidaException {

    private static final long serialVersionUID = 1L;

    public TemperaturaFueraDeRangoException(double temperatura) {
        super("La temperatura debe estar entre " + LecturaInvernadero.TEMPERATURA_MINIMA + " y "
                + LecturaInvernadero.TEMPERATURA_MAXIMA + " grados: " + temperatura);
    }
}
