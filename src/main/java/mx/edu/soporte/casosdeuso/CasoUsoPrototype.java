package mx.edu.soporte.casosdeuso;

import mx.edu.soporte.patrones.prototype.ChecklistMantenimiento;
import mx.edu.soporte.patrones.prototype.RegistroPlantillas;
import mx.edu.soporte.patrones.prototype.TareaMantenimiento;

/**
 * CASO DE USO 5 - PROTOTYPE: "Generar listas de mantenimiento para varios laboratorios".
 *
 * Se parte de una plantilla y se clona para cada laboratorio. También se compara el clonado
 * superficial (con error) contra el profundo (correcto).
 */
public final class CasoUsoPrototype {

    private CasoUsoPrototype() {
    }

    /** Imprime una lista de verificación con su avance. */
    private static void mostrar(ChecklistMantenimiento lista) {
        Consola.linea(lista.getNombre() + " | " + lista.getLaboratorio()
                + " | responsable: " + lista.getResponsable()
                + " | avance: " + lista.porcentajeAvance() + "%"
                + " | tiempo estimado: " + lista.totalMinutosEstimados() + " min");
        for (TareaMantenimiento tarea : lista.obtenerTareas()) {
            Consola.linea("   " + tarea);
        }
    }

    /** Ejecuta la demostración e imprime el resultado en consola. */
    public static void ejecutar() {
        Consola.titulo("CASO DE USO 5 - PROTOTYPE: Listas de mantenimiento clonadas");

        RegistroPlantillas registro = new RegistroPlantillas();
        Consola.paso("Plantillas disponibles en el registro: " + registro.obtenerClaves());

        Consola.paso("Se clona la plantilla mensual para dos laboratorios");
        ChecklistMantenimiento laboratorio1 = registro.crear("preventivo-mensual");
        laboratorio1.setLaboratorio("Laboratorio 1");
        laboratorio1.setResponsable("Carlos");
        ChecklistMantenimiento laboratorio2 = registro.crear("preventivo-mensual");
        laboratorio2.setLaboratorio("Laboratorio 2");
        laboratorio2.setResponsable("Sofía");

        // Avanza solo la primera copia
        laboratorio1.obtenerTareas().get(0).marcarCompletada();
        laboratorio1.obtenerTareas().get(1).marcarCompletada();
        mostrar(laboratorio1);
        mostrar(laboratorio2);
        Consola.linea("La plantilla original sigue intacta: avance "
                + registro.crear("preventivo-mensual").porcentajeAvance() + "%");

        Consola.paso("Comparación: clonado SUPERFICIAL vs PROFUNDO");
        ChecklistMantenimiento original = registro.crear("revision-semestral");
        ChecklistMantenimiento copiaSuperficial = original.clonarSuperficial();
        copiaSuperficial.obtenerTareas().get(0).marcarCompletada();
        Consola.linea("Superficial -> se completó una tarea en la COPIA y el original quedó en "
                + original.porcentajeAvance() + "% (¡se contaminó!)");

        ChecklistMantenimiento original2 = registro.crear("revision-semestral");
        ChecklistMantenimiento copiaProfunda = original2.clonar();
        copiaProfunda.obtenerTareas().get(0).marcarCompletada();
        Consola.linea("Profundo    -> se completó una tarea en la COPIA y el original sigue en "
                + original2.porcentajeAvance() + "% (correcto)");
    }
}
