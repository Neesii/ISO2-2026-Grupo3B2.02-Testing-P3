package es.uclm.esi.iso2.riego;

/**
 * Recomendaciones que puede emitir el sistema de riego.
 */
public enum RecomendacionRiego {
    RIEGO_INTENSO("Riego Intenso"),
    RIEGO_LIGERO("Riego Ligero"),
    NO_REGAR("No Regar"),
    DRENAJE_EMERGENCIA("Drenaje de Emergencia"),
    RIEGO_CRITICO("Riego Crítico"),
    POSPONER_RIEGO("Posponer Riego"),
    SIN_RECOMENDACION("Sin recomendación");

    private final String descripcion;

    RecomendacionRiego(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
