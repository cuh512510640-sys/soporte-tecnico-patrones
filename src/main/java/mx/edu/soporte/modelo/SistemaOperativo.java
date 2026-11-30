package mx.edu.soporte.modelo;

/**
 * Sistema operativo instalado en los equipos de un laboratorio.
 * La Abstract Factory lo usa para elegir la familia de herramientas de soporte.
 */
public enum SistemaOperativo {
    WINDOWS("Windows"),
    LINUX("Linux");

    // Texto legible para mostrar al usuario
    private final String etiqueta;

    SistemaOperativo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /** @return nombre legible del sistema operativo. */
    public String getEtiqueta() {
        return etiqueta;
    }
}
