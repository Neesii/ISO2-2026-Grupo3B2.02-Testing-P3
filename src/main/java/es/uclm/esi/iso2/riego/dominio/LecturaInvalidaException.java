package es.uclm.esi.iso2.riego.dominio;

/**
 * Los datos de una lectura de sensores no son válidos. Es una excepción comprobada: quien crea
 * una lectura está obligado a decidir qué hacer si los datos no son correctos.
 */
public abstract class LecturaInvalidaException extends Exception {

    private static final long serialVersionUID = 1L;

    protected LecturaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
