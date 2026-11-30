package mx.edu.soporte.patrones.factorymethod;

/**
 * PRODUCTO CONCRETO: envía avisos como notificación dentro de la aplicación móvil (simulado).
 */
public class CanalAplicacion implements CanalNotificacion {

    @Override
    public String obtenerNombre() {
        return "Aplicación móvil";
    }

    @Override
    public String enviar(String destinatario, String asunto, String mensaje) {
        // En este canal el destinatario es el identificador del usuario en la app
        if (destinatario == null || destinatario.trim().isEmpty()) {
            throw new IllegalArgumentException("Falta el identificador de usuario de la aplicación.");
        }
        return String.format("[APP] Notificación push al usuario %s: %s - %s",
                destinatario, asunto, mensaje);
    }
}
