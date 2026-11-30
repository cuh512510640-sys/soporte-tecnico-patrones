package mx.edu.soporte.casosdeuso;

import mx.edu.soporte.modelo.CanalContacto;
import mx.edu.soporte.modelo.Prioridad;
import mx.edu.soporte.modelo.SistemaOperativo;
import mx.edu.soporte.modelo.TipoIncidencia;
import mx.edu.soporte.patrones.builder.ConstructorSolicitud;
import mx.edu.soporte.patrones.builder.DirectorSolicitudes;
import mx.edu.soporte.patrones.builder.SolicitudSoporte;

/**
 * CASO DE USO 4 - BUILDER: "Registrar una solicitud de soporte".
 *
 * Muestra tres formas de crear una solicitud: paso a paso, con una receta del director y
 * con datos inválidos (que el constructor rechaza).
 */
public final class CasoUsoBuilder {

    private CasoUsoBuilder() {
    }

    /** Ejecuta la demostración e imprime el resultado en consola. */
    public static void ejecutar() {
        Consola.titulo("CASO DE USO 4 - BUILDER: Registro de solicitudes de soporte");

        Consola.paso("Construcción paso a paso (interfaz fluida)");
        SolicitudSoporte manual = new ConstructorSolicitud()
                .solicitante("Pedro Núñez")
                .contacto("pedro.nunez@centro.edu.mx")
                .canalContacto(CanalContacto.CORREO)
                .laboratorio("Laboratorio 2")
                .equipo("PC-021")
                .tipo(TipoIncidencia.SOFTWARE)
                .prioridad(Prioridad.ALTA)
                .sistemaOperativo(SistemaOperativo.LINUX)
                .descripcion("El compilador de Java no se encuentra en el sistema.")
                .agregarEtiqueta("java")
                .construir();
        Consola.linea(manual.toString());
        Consola.linea("Etiquetas: " + manual.getEtiquetas());

        Consola.paso("Construcción con una receta del Director");
        DirectorSolicitudes director = new DirectorSolicitudes(new ConstructorSolicitud());
        SolicitudSoporte preventivo = director.construirMantenimientoPreventivo(
                "Jefatura de laboratorios", "jefatura@centro.edu.mx", "Laboratorio 4", SistemaOperativo.LINUX);
        Consola.linea(preventivo.toString());
        Consola.linea("¿Requiere visita? " + preventivo.isRequiereVisita());

        Consola.paso("Intento de construir una solicitud inválida");
        try {
            new ConstructorSolicitud()
                    .solicitante("")
                    .contacto("correo-sin-arroba")
                    .laboratorio("Laboratorio 1")
                    .tipo(TipoIncidencia.MANTENIMIENTO_PREVENTIVO)
                    .prioridad(Prioridad.CRITICA)
                    .descripcion("corto")
                    .construir();
        } catch (IllegalStateException error) {
            Consola.linea("Rechazada -> " + error.getMessage());
        }
    }
}
