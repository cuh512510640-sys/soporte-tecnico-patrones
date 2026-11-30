package mx.edu.soporte.casosdeuso;

import mx.edu.soporte.modelo.EstadoSolicitud;
import mx.edu.soporte.patrones.abstractfactory.TecnicoSoporte;
import mx.edu.soporte.patrones.builder.ConstructorSolicitud;
import mx.edu.soporte.patrones.builder.DirectorSolicitudes;
import mx.edu.soporte.patrones.builder.SolicitudSoporte;
import mx.edu.soporte.patrones.factorymethod.Notificador;
import mx.edu.soporte.patrones.prototype.ChecklistMantenimiento;
import mx.edu.soporte.patrones.prototype.RegistroPlantillas;
import mx.edu.soporte.patrones.singleton.BitacoraEventos;
import mx.edu.soporte.patrones.singleton.ConfiguracionSistema;

/**
 * CASO DE USO 6 - INTEGRADO: "Atender un mantenimiento preventivo de principio a fin".
 *
 * Los cinco patrones trabajan juntos en un solo flujo:
 *  1. Singleton        -> configuración y bitácora compartidas.
 *  2. Builder          -> se registra la solicitud.
 *  3. Abstract Factory -> se obtienen las herramientas según el sistema operativo.
 *  4. Prototype        -> se genera la lista de verificación a partir de una plantilla.
 *  5. Factory Method   -> se avisa al solicitante por su canal preferido.
 */
public final class CasoUsoIntegrado {

    private CasoUsoIntegrado() {
    }

    /** Ejecuta la demostración e imprime el resultado en consola. */
    public static void ejecutar() {
        Consola.titulo("CASO DE USO 6 - INTEGRADO: Mantenimiento preventivo de principio a fin");

        // 1. SINGLETON: configuración y bitácora únicas
        ConfiguracionSistema configuracion = ConfiguracionSistema.obtenerInstancia();
        BitacoraEventos bitacora = BitacoraEventos.obtenerInstancia();
        bitacora.limpiar();
        Consola.paso("1) Singleton: sistema de " + configuracion.getNombreCentro());

        // 2. BUILDER: se registra la solicitud usando una receta del director
        Consola.paso("2) Builder: se registra la solicitud");
        DirectorSolicitudes director = new DirectorSolicitudes(new ConstructorSolicitud());
        SolicitudSoporte solicitud = director.construirMantenimientoPreventivo(
                "Jefatura de laboratorios", "jefatura@centro.edu.mx",
                "Laboratorio 4", mx.edu.soporte.modelo.SistemaOperativo.LINUX);
        Consola.linea(solicitud.toString());

        // 3. ABSTRACT FACTORY: herramientas de la familia del laboratorio (Linux)
        Consola.paso("3) Abstract Factory: herramientas para equipos " + solicitud.getSistemaOperativo().getEtiqueta());
        TecnicoSoporte tecnico = new TecnicoSoporte("Carlos",
                CasoUsoAbstractFactory.elegirFabrica(solicitud.getSistemaOperativo()));
        solicitud.cambiarEstado(EstadoSolicitud.ASIGNADA);
        for (String renglon : tecnico.atenderEquipo("LNX-001")) {
            Consola.linea(renglon);
        }

        // 4. PROTOTYPE: lista de verificación clonada desde la plantilla mensual
        Consola.paso("4) Prototype: lista de verificación clonada de la plantilla");
        ChecklistMantenimiento lista = new RegistroPlantillas().crear("preventivo-mensual");
        lista.setLaboratorio(solicitud.getLaboratorio());
        lista.setResponsable("Carlos");
        for (int i = 0; i < lista.obtenerTareas().size(); i++) {
            lista.obtenerTareas().get(i).marcarCompletada(); // el técnico realiza todas las tareas
        }
        Consola.linea("Lista para " + lista.getLaboratorio() + ": avance " + lista.porcentajeAvance() + "%");
        solicitud.cambiarEstado(EstadoSolicitud.RESUELTA);

        // 5. FACTORY METHOD: aviso por el canal preferido del solicitante
        Consola.paso("5) Factory Method: se avisa al solicitante");
        Notificador notificador = CasoUsoFactoryMethod.elegirNotificador(solicitud.getCanalContacto());
        Consola.linea(notificador.notificarCambioEstado(solicitud));

        // Resultado: la bitácora (Singleton) guardó el rastro de todo el flujo
        Consola.paso("Bitácora final del flujo");
        for (String renglon : bitacora.obtenerRegistros()) {
            Consola.linea(renglon);
        }
    }
}
