package mx.edu.soporte.patrones.factorymethod;

/** CREADOR CONCRETO: fabrica el canal de mensajes SMS. */
public class NotificadorSms extends Notificador {

    @Override
    protected CanalNotificacion crearCanal() {
        return new CanalSms();
    }
}
