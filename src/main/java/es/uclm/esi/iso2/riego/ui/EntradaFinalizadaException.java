package es.uclm.esi.iso2.riego.ui;

/** El usuario ha cerrado la entrada (fin de fichero, Ctrl+Z en Windows o Ctrl+D en Linux). */
public class EntradaFinalizadaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EntradaFinalizadaException() {
        super("No hay mas datos de entrada");
    }
}
