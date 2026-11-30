package mx.edu.soporte.modelo;

/**
 * Clasificación de los problemas que se pueden reportar en un laboratorio de informática.
 */
public enum TipoIncidencia {
    HARDWARE("Hardware"),
    SOFTWARE("Software"),
    RED("Red"),
    PERIFERICO("Periférico"),
    MANTENIMIENTO_PREVENTIVO("Mantenimiento preventivo");

    // Texto legible para mostrar al usuario
    private final String etiqueta;

    TipoIncidencia(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /** @return nombre legible del tipo de incidencia. */
    public String getEtiqueta() {
        return etiqueta;
    }
}
