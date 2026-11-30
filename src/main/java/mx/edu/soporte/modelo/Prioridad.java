package mx.edu.soporte.modelo;

/**
 * Nivel de urgencia con el que debe atenderse una solicitud de soporte técnico.
 * Se usa en el Builder (al construir la solicitud) y en el Singleton
 * (que guarda el tiempo máximo de atención de cada prioridad).
 */
public enum Prioridad {
    BAJA("Baja"),
    MEDIA("Media"),
    ALTA("Alta"),
    CRITICA("Crítica");

    // Texto legible para mostrar al usuario
    private final String etiqueta;

    Prioridad(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /** @return nombre legible de la prioridad (por ejemplo "Crítica"). */
    public String getEtiqueta() {
        return etiqueta;
    }
}
