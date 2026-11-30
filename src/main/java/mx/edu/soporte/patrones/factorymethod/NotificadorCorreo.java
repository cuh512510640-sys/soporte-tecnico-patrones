package mx.edu.soporte.patrones.factorymethod;

/** CREADOR CONCRETO: fabrica el canal de correo electrónico. */
public class NotificadorCorreo extends Notificador {

    @Override
    protected CanalNotificacion crearCanal() {
        return new CanalCorreo();
    }
}
