package es.uclm.esi.iso2.riego.dominio;

/** La lectura no trae la hora del día. */
public class HoraNulaException extends LecturaInvalidaException {

    private static final long serialVersionUID = 1L;

    public HoraNulaException() {
        super("La hora de la lectura no puede ser nula");
    }
}
