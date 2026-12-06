package es.uclm.esi.iso2.riego.dominio;

/** La humedad del suelo no está en [0, 100] % o no es un número (NaN). */
public class HumedadFueraDeRangoException extends LecturaInvalidaException {

    private static final long serialVersionUID = 1L;

    public HumedadFueraDeRangoException(double humedad) {
        super("La humedad del suelo debe estar entre 0 y 100 %: " + humedad);
    }
}
