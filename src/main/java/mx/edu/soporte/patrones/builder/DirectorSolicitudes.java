package mx.edu.soporte.patrones.builder;

import mx.edu.soporte.modelo.CanalContacto;
import mx.edu.soporte.modelo.Prioridad;
import mx.edu.soporte.modelo.SistemaOperativo;
import mx.edu.soporte.modelo.TipoIncidencia;

/**
 * DIRECTOR del patrón Builder.
 *
 * Conoce "recetas" frecuentes (qué pasos y en qué orden usar) para que el resto del sistema
 * no tenga que repetir la misma secuencia de llamadas cada vez.
 */
public class DirectorSolicitudes {

    // Constructor que el director utiliza para armar las solicitudes
    private final ConstructorSolicitud constructor;

    /**
     * @param constructor constructor que se usará para armar cada receta.
     */
    public DirectorSolicitudes(ConstructorSolicitud constructor) {
        this.constructor = constructor;
    }

    /**
     * Receta: falla de red que deja a todo un laboratorio sin servicio.
     * Prioridad crítica y visita presencial obligatoria.
     */
    public SolicitudSoporte construirFallaDeRedUrgente(String solicitante, String correo, String laboratorio) {
        return constructor.reiniciar()
                .solicitante(solicitante)
                .contacto(correo)
                .canalContacto(CanalContacto.CORREO)
                .laboratorio(laboratorio)
                .tipo(TipoIncidencia.RED)
                .prioridad(Prioridad.CRITICA)
                .descripcion("Sin conexión de red en todo el laboratorio; las clases no pueden continuar.")
                .requiereVisita(true)
                .agregarEtiqueta("urgente")
                .agregarEtiqueta("red")
                .construir();
    }

    /**
     * Receta: mantenimiento preventivo programado de un laboratorio completo.
     * Prioridad baja y sin etiqueta de equipo (aplica a todo el laboratorio).
     */
    public SolicitudSoporte construirMantenimientoPreventivo(String solicitante, String correo,
                                                              String laboratorio, SistemaOperativo sistema) {
        return constructor.reiniciar()
                .solicitante(solicitante)
                .contacto(correo)
                .laboratorio(laboratorio)
                .tipo(TipoIncidencia.MANTENIMIENTO_PREVENTIVO)
                .prioridad(Prioridad.BAJA)
                .sistemaOperativo(sistema)
                .descripcion("Mantenimiento preventivo programado de los equipos del laboratorio.")
                .requiereVisita(true)
                .agregarEtiqueta("preventivo")
                .construir();
    }

    /**
     * Receta: un equipo específico no enciende. Prioridad alta, se avisa por SMS.
     */
    public SolicitudSoporte construirEquipoNoEnciende(String solicitante, String celular,
                                                       String laboratorio, String equipo) {
        return constructor.reiniciar()
                .solicitante(solicitante)
                .contacto(celular)
                .canalContacto(CanalContacto.SMS)
                .laboratorio(laboratorio)
                .equipo(equipo)
                .tipo(TipoIncidencia.HARDWARE)
                .prioridad(Prioridad.ALTA)
                .descripcion("El equipo no enciende al presionar el botón de encendido.")
                .requiereVisita(true)
                .agregarEtiqueta("hardware")
                .construir();
    }
}
