package mx.edu.soporte.patrones.factorymethod;

/**
 * PRODUCTO CONCRETO: envía avisos por correo electrónico (simulado).
 */
public class CanalCorreo implements CanalNotificacion {

    @Override
    public String obtenerNombre() {
        return "Correo electrónico";
    }

    @Override
    public String enviar(String destinatario, String asunto, String mensaje) {
        // Un correo necesita al menos una arroba para considerarse válido
        if (destinatario == null || !destinatario.contains("@")) {
            throw new IllegalArgumentException("Correo inválido: " + destinatario);
        }
        return String.format("[CORREO] Para: %s | Asunto: %s | Mensaje: %s",
                destinatario, asunto, mensaje);
    }
}
