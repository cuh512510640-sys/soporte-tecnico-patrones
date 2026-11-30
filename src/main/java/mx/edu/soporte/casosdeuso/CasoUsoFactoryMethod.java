package mx.edu.soporte.casosdeuso;

import mx.edu.soporte.modelo.CanalContacto;
import mx.edu.soporte.modelo.EstadoSolicitud;
import mx.edu.soporte.patrones.builder.ConstructorSolicitud;
import mx.edu.soporte.patrones.builder.DirectorSolicitudes;
import mx.edu.soporte.patrones.builder.SolicitudSoporte;
import mx.edu.soporte.patrones.factorymethod.Notificador;
import mx.edu.soporte.patrones.factorymethod.NotificadorAplicacion;
import mx.edu.soporte.patrones.factorymethod.NotificadorCorreo;
import mx.edu.soporte.patrones.factorymethod.NotificadorSms;

/**
 * CASO DE USO 2 - FACTORY METHOD: "Avisar al solicitante por su canal preferido".
 *
 * El mismo código cliente envía el aviso sin saber qué canal concreto se usa.
 */
public final class CasoUsoFactoryMethod {

    private CasoUsoFactoryMethod() {
    }

    /**
     * Elige el notificador según el canal preferido. Esta es la ÚNICA decisión que depende
     * del canal; el resto del código solo conoce la clase abstracta {@link Notificador}.
     */
    static Notificador elegirNotificador(CanalContacto canal) {
        switch (canal) {
            case SMS:
                return new NotificadorSms();
            case APLICACION:
                return new NotificadorAplicacion();
            case CORREO:
            default:
                return new NotificadorCorreo();
        }
    }

    /** Ejecuta la demostración e imprime el resultado en consola. */
    public static void ejecutar() {
        Consola.titulo("CASO DE USO 2 - FACTORY METHOD: Notificaciones por canal");

        DirectorSolicitudes director = new DirectorSolicitudes(new ConstructorSolicitud());

        Consola.paso("Solicitante que prefiere CORREO");
        SolicitudSoporte porCorreo = director.construirFallaDeRedUrgente(
                "Ana Torres", "ana.torres@centro.edu.mx", "Laboratorio 3");
        porCorreo.cambiarEstado(EstadoSolicitud.ASIGNADA);
        Notificador notificador = elegirNotificador(porCorreo.getCanalContacto());
        Consola.linea(notificador.notificarCambioEstado(porCorreo));

        Consola.paso("Solicitante que prefiere SMS");
        SolicitudSoporte porSms = director.construirEquipoNoEnciende(
                "Luis Ramírez", "7711234567", "Laboratorio 1", "PC-014");
        porSms.cambiarEstado(EstadoSolicitud.EN_PROCESO);
        notificador = elegirNotificador(porSms.getCanalContacto());
        Consola.linea(notificador.notificarCambioEstado(porSms));

        Consola.paso("Solicitante que prefiere APLICACIÓN MÓVIL");
        SolicitudSoporte porApp = new ConstructorSolicitud()
                .solicitante("María López")
                .contacto("usuario-mlopez")
                .canalContacto(CanalContacto.APLICACION)
                .laboratorio("Laboratorio 2")
                .tipo(mx.edu.soporte.modelo.TipoIncidencia.SOFTWARE)
                .descripcion("No abre el entorno de programación instalado.")
                .construir();
        porApp.cambiarEstado(EstadoSolicitud.RESUELTA);
        notificador = elegirNotificador(porApp.getCanalContacto());
        Consola.linea(notificador.notificarCambioEstado(porApp));
    }
}
