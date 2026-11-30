package mx.edu.soporte.modelo;

/**
 * Medio por el cual el solicitante prefiere recibir avisos sobre su solicitud.
 * El Factory Method crea el canal de notificación que corresponde a cada valor.
 */
public enum CanalContacto {
    CORREO("Correo electrónico"),
    SMS("Mensaje SMS"),
    APLICACION("Aplicación móvil");

    // Texto legible para mostrar al usuario
    private final String etiqueta;

    CanalContacto(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /** @return nombre legible del canal de contacto. */
    public String getEtiqueta() {
        return etiqueta;
    }
}
