package mx.edu.soporte.patrones.factorymethod;

import mx.edu.soporte.modelo.Prioridad;
import mx.edu.soporte.patrones.builder.SolicitudSoporte;
import mx.edu.soporte.patrones.singleton.BitacoraEventos;
import mx.edu.soporte.patrones.singleton.ConfiguracionSistema;

/**
 * CREADOR del patrón Factory Method.
 *
 * Problema: el sistema debe avisar al solicitante cada vez que cambia el estado de su
 * solicitud, pero el medio (correo, SMS, app) puede variar y mañana podría agregarse otro
 * (por ejemplo WhatsApp). No conviene llenar el código de "if (canal == ...)".
 *
 * Solución: esta clase define el algoritmo general de notificación y delega a sus
 * subclases UNA decisión: qué canal concreto crear, mediante el método fábrica
 * {@link #crearCanal()}. Para agregar un canal nuevo basta con una subclase nueva,
 * sin modificar el código existente (principio abierto/cerrado).
 */
public abstract class Notificador {

    /**
     * MÉTODO FÁBRICA: cada subclase decide qué canal concreto instanciar.
     *
     * @return el canal de notificación que usará este notificador.
     */
    protected abstract CanalNotificacion crearCanal();

    /**
     * Algoritmo común: arma el aviso y lo envía por el canal que fabrique la subclase.
     *
     * @param solicitud solicitud cuyo estado actual se va a notificar.
     * @return texto del aviso enviado.
     */
    public String notificarCambioEstado(SolicitudSoporte solicitud) {
        // 1. Se pide el producto al método fábrica (no sabemos cuál clase concreta es)
        CanalNotificacion canal = crearCanal();

        // 2. Se arma el contenido con datos de la solicitud y de la configuración global
        Prioridad prioridad = solicitud.getPrioridad();
        int horasLimite = ConfiguracionSistema.obtenerInstancia().obtenerHorasLimite(prioridad);
        String asunto = "Solicitud " + solicitud.getFolio() + ": " + solicitud.getEstado().getEtiqueta();
        String mensaje = String.format(
                "Hola %s, tu solicitud de %s (prioridad %s) está en estado \"%s\". "
                        + "Tiempo máximo de atención: %d horas.",
                solicitud.getSolicitante(), solicitud.getTipo().getEtiqueta(),
                prioridad.getEtiqueta(), solicitud.getEstado().getEtiqueta(), horasLimite);

        // 3. Se envía por el canal y se deja constancia en la bitácora (Singleton)
        String resultado = canal.enviar(solicitud.getContacto(), asunto, mensaje);
        BitacoraEventos.obtenerInstancia().registrar("Notificador",
                "Aviso enviado por " + canal.obtenerNombre() + " (folio " + solicitud.getFolio() + ")");
        return resultado;
    }

    /** @return nombre del canal que fabrica esta subclase (útil para mostrar o probar). */
    public String obtenerNombreCanal() {
        return crearCanal().obtenerNombre();
    }
}
