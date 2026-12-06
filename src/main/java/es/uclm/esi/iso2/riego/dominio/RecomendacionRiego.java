package es.uclm.esi.iso2.riego.dominio;

/**
 * Recomendaciones que puede emitir el sistema de riego.
 */
public enum RecomendacionRiego {
    RIEGO_INTENSO("Riego Intenso", true),
    RIEGO_LIGERO("Riego Ligero", true),
    NO_REGAR("No Regar", false),
    DRENAJE_EMERGENCIA("Drenaje de Emergencia", false),
    RIEGO_CRITICO("Riego Critico", true),
    POSPONER_RIEGO("Posponer Riego", false),
    SIN_RECOMENDACION("Sin recomendacion", false);

    private final String descripcion;
    private final boolean riego;

    RecomendacionRiego(String descripcion, boolean riego) {
        this.descripcion = descripcion;
        this.riego = riego;
    }

    /** @return el nombre de la recomendación tal como lo da el enunciado (sin tildes, decisión D9) */
    public String getDescripcion() {
        return descripcion;
    }

    /** @return {@code true} si la recomendación supone regar, y por tanto se pospone en la franja de insolación */
    public boolean esRiego() {
        return riego;
    }
}
