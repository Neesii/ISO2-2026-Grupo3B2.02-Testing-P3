package es.uclm.esi.iso2.riego.ui;

/** El texto que ha escrito el usuario no tiene el formato esperado. */
public class FormatoInvalidoException extends Exception {

    private static final long serialVersionUID = 1L;

    public FormatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
