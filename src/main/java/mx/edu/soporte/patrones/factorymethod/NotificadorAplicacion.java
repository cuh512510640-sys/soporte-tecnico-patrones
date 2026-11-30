package mx.edu.soporte.patrones.factorymethod;

/** CREADOR CONCRETO: fabrica el canal de notificaciones de la aplicación móvil. */
public class NotificadorAplicacion extends Notificador {

    @Override
    protected CanalNotificacion crearCanal() {
        return new CanalAplicacion();
    }
}
