package mx.edu.soporte.patrones.factorymethod;

/**
 * PRODUCTO del patrón Factory Method: un canal por el cual se envían avisos al solicitante.
 * Define lo que todo canal debe saber hacer, sin importar si es correo, SMS o aplicación.
 */
public interface CanalNotificacion {

    /** @return nombre del canal (por ejemplo "Correo electrónico"). */
    String obtenerNombre();

    /**
     * Envía (simula el envío de) un aviso.
     *
     * @param destinatario dato de contacto del destinatario (correo, celular o usuario).
     * @param asunto       título breve del aviso.
     * @param mensaje      contenido del aviso.
     * @return texto que describe el aviso enviado.
     * @throws IllegalArgumentException si el destinatario no es válido para este canal.
     */
    String enviar(String destinatario, String asunto, String mensaje);
}
