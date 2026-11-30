package mx.edu.soporte.modelo;

/**
 * Ciclo de vida de una solicitud de soporte, desde que se abre hasta que se cierra.
 */
public enum EstadoSolicitud {
    ABIERTA("Abierta"),
    ASIGNADA("Asignada"),
    EN_PROCESO("En proceso"),
    RESUELTA("Resuelta"),
    CERRADA("Cerrada");

    // Texto legible para mostrar al usuario
    private final String etiqueta;

    EstadoSolicitud(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /** @return nombre legible del estado. */
    public String getEtiqueta() {
        return etiqueta;
    }
}
