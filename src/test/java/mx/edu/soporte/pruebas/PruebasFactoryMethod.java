package mx.edu.soporte.pruebas;

import static mx.edu.soporte.pruebas.Afirmaciones.afirmarIgual;
import static mx.edu.soporte.pruebas.Afirmaciones.afirmarLanza;
import static mx.edu.soporte.pruebas.Afirmaciones.afirmarVerdadero;

import mx.edu.soporte.modelo.CanalContacto;
import mx.edu.soporte.modelo.TipoIncidencia;
import mx.edu.soporte.patrones.builder.ConstructorSolicitud;
import mx.edu.soporte.patrones.builder.SolicitudSoporte;
import mx.edu.soporte.patrones.factorymethod.CanalSms;
import mx.edu.soporte.patrones.factorymethod.Notificador;
import mx.edu.soporte.patrones.factorymethod.NotificadorAplicacion;
import mx.edu.soporte.patrones.factorymethod.NotificadorCorreo;
import mx.edu.soporte.patrones.factorymethod.NotificadorSms;
import mx.edu.soporte.patrones.singleton.BitacoraEventos;

/** Pruebas del patrón Factory Method. */
public class PruebasFactoryMethod {

    /** Crea una solicitud válida con el canal y contacto indicados. */
    private SolicitudSoporte crearSolicitud(CanalContacto canal, String contacto) {
        return new ConstructorSolicitud()
                .solicitante("Ana Torres")
                .contacto(contacto)
                .canalContacto(canal)
                .laboratorio("Laboratorio 1")
                .tipo(TipoIncidencia.SOFTWARE)
                .descripcion("El programa se cierra solo al abrirlo.")
                .construir();
    }

    @Prueba("Cada creador concreto fabrica el canal que le corresponde")
    public void cadaCreadorFabricaSuCanal() {
        afirmarIgual("Correo electrónico", new NotificadorCorreo().obtenerNombreCanal(), "Canal de correo");
        afirmarIgual("Mensaje SMS", new NotificadorSms().obtenerNombreCanal(), "Canal SMS");
        afirmarIgual("Aplicación móvil", new NotificadorAplicacion().obtenerNombreCanal(), "Canal app");
    }

    @Prueba("El notificador de correo envía el aviso con el folio de la solicitud")
    public void notificaPorCorreo() {
        SolicitudSoporte solicitud = crearSolicitud(CanalContacto.CORREO, "ana@centro.edu.mx");
        String aviso = new NotificadorCorreo().notificarCambioEstado(solicitud);
        afirmarVerdadero(aviso.startsWith("[CORREO]"), "Debe salir por correo");
        afirmarVerdadero(aviso.contains(solicitud.getFolio()), "Debe incluir el folio");
        afirmarVerdadero(aviso.contains("ana@centro.edu.mx"), "Debe incluir el destinatario");
    }

    @Prueba("El notificador SMS envía el aviso a un número de 10 dígitos")
    public void notificaPorSms() {
        SolicitudSoporte solicitud = crearSolicitud(CanalContacto.SMS, "7711234567");
        String aviso = new NotificadorSms().notificarCambioEstado(solicitud);
        afirmarVerdadero(aviso.startsWith("[SMS]"), "Debe salir por SMS");
        afirmarVerdadero(aviso.contains("7711234567"), "Debe incluir el número");
    }

    @Prueba("El canal SMS recorta los mensajes a 160 caracteres")
    public void smsRecortaMensajesLargos() {
        String mensajeLargo = "x".repeat(400);
        String aviso = new CanalSms().enviar("7711234567", "Asunto", mensajeLargo);
        String texto = aviso.substring(aviso.indexOf(": ") + 2);
        afirmarIgual(160, texto.length(), "El texto del SMS debe medir 160 caracteres");
        afirmarVerdadero(texto.endsWith("..."), "Debe terminar con puntos suspensivos");
    }

    @Prueba("Los canales rechazan destinatarios inválidos")
    public void canalesRechazanDestinatariosInvalidos() {
        SolicitudSoporte conCorreo = crearSolicitud(CanalContacto.CORREO, "ana@centro.edu.mx");
        afirmarLanza(IllegalArgumentException.class,
                () -> new NotificadorSms().notificarCambioEstado(conCorreo),
                "Un correo no es un celular válido para SMS");
        SolicitudSoporte conSms = crearSolicitud(CanalContacto.SMS, "7711234567");
        afirmarLanza(IllegalArgumentException.class,
                () -> new NotificadorCorreo().notificarCambioEstado(conSms),
                "Un número no es un correo válido");
    }

    @Prueba("Toda notificación enviada queda registrada en la bitácora")
    public void notificacionSeRegistraEnBitacora() {
        int antes = BitacoraEventos.obtenerInstancia().contarRegistros();
        Notificador notificador = new NotificadorAplicacion();
        SolicitudSoporte solicitud = crearSolicitud(CanalContacto.APLICACION, "usuario-ana");
        String aviso = notificador.notificarCambioEstado(solicitud);
        afirmarVerdadero(aviso.startsWith("[APP]"), "Debe salir por la aplicación");
        // La solicitud agrega un registro al crearse y la notificación agrega otro
        afirmarVerdadero(BitacoraEventos.obtenerInstancia().contarRegistros() > antes,
                "La bitácora debe tener registros nuevos");
    }
}
