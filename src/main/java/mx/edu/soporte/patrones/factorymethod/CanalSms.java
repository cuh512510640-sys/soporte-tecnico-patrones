package mx.edu.soporte.patrones.factorymethod;

/**
 * PRODUCTO CONCRETO: envía avisos por mensaje SMS (simulado).
 * Un SMS está limitado a 160 caracteres, por eso se recorta el texto si es muy largo.
 */
public class CanalSms implements CanalNotificacion {

    // Límite de caracteres de un SMS estándar
    private static final int LIMITE_CARACTERES = 160;

    @Override
    public String obtenerNombre() {
        return "Mensaje SMS";
    }

    @Override
    public String enviar(String destinatario, String asunto, String mensaje) {
        // El número celular debe tener exactamente 10 dígitos
        if (destinatario == null || !destinatario.matches("\\d{10}")) {
            throw new IllegalArgumentException("Número celular inválido: " + destinatario);
        }
        String texto = asunto + ": " + mensaje;
        if (texto.length() > LIMITE_CARACTERES) {
            texto = texto.substring(0, LIMITE_CARACTERES - 3) + "...";
        }
        return String.format("[SMS] Al número %s: %s", destinatario, texto);
    }
}
