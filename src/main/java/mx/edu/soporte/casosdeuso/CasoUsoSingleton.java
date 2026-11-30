package mx.edu.soporte.casosdeuso;

import java.util.List;

import mx.edu.soporte.modelo.Prioridad;
import mx.edu.soporte.patrones.singleton.BitacoraEventos;
import mx.edu.soporte.patrones.singleton.ConfiguracionSistema;

/**
 * CASO DE USO 1 - SINGLETON: "Configuración y bitácora únicas del sistema".
 *
 * Muestra que dos módulos distintos que piden la configuración reciben el MISMO objeto,
 * por lo que un cambio hecho por uno lo ve el otro, y que todos escriben en una sola bitácora.
 */
public final class CasoUsoSingleton {

    private CasoUsoSingleton() {
    }

    /** Ejecuta la demostración e imprime el resultado en consola. */
    public static void ejecutar() {
        Consola.titulo("CASO DE USO 1 - SINGLETON: Configuración y bitácora únicas");

        Consola.paso("Dos módulos piden la configuración del sistema");
        ConfiguracionSistema moduloRecepcion = ConfiguracionSistema.obtenerInstancia();
        ConfiguracionSistema moduloReportes = ConfiguracionSistema.obtenerInstancia();
        Consola.linea("¿Son el mismo objeto? " + (moduloRecepcion == moduloReportes));
        Consola.linea("Veces que se construyó la clase: " + ConfiguracionSistema.obtenerVecesCreada());
        Consola.linea("Centro: " + moduloRecepcion.getNombreCentro());

        Consola.paso("Recepción cambia el tiempo límite de prioridad ALTA; Reportes lo consulta");
        int original = moduloRecepcion.obtenerHorasLimite(Prioridad.ALTA);
        Consola.linea("Antes: " + moduloReportes.obtenerHorasLimite(Prioridad.ALTA) + " horas");
        moduloRecepcion.establecerHorasLimite(Prioridad.ALTA, 12);
        Consola.linea("Después (visto desde Reportes): " + moduloReportes.obtenerHorasLimite(Prioridad.ALTA) + " horas");
        moduloRecepcion.establecerHorasLimite(Prioridad.ALTA, original); // se restaura el valor
        Consola.linea("Valor restaurado a " + original + " horas");

        Consola.paso("Los módulos escriben en la bitácora única");
        BitacoraEventos bitacora = BitacoraEventos.obtenerInstancia();
        bitacora.limpiar();
        bitacora.registrar("Recepción", "Se abrió el turno de atención");
        BitacoraEventos.obtenerInstancia().registrar("Reportes", "Se generó el reporte diario");
        List<String> registros = bitacora.obtenerRegistros();
        for (String renglon : registros) {
            Consola.linea(renglon);
        }
        Consola.linea("Total de renglones en la bitácora: " + bitacora.contarRegistros());
    }
}
