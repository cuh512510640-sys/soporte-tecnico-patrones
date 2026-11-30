package mx.edu.soporte.patrones.prototype;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * PROTOTIPO CONCRETO: lista de verificación de mantenimiento de un laboratorio.
 *
 * Problema: cada mes hay que preparar la misma lista para muchos laboratorios. Armarla desde
 * cero (con todas sus tareas) cada vez es repetitivo y propenso a olvidos.
 *
 * Solución: se arma UNA plantilla y se clona para cada laboratorio; después solo se
 * cambian los datos propios de cada copia (laboratorio y responsable).
 */
public class ChecklistMantenimiento implements Prototipo<ChecklistMantenimiento> {

    private final String nombre;
    private String laboratorio;
    private String responsable;
    private final List<TareaMantenimiento> tareas = new ArrayList<>();

    /**
     * @param nombre      nombre de la lista (por ejemplo "Preventivo mensual").
     * @param laboratorio laboratorio al que pertenece (puede ser "Sin asignar" en una plantilla).
     * @param responsable técnico encargado.
     */
    public ChecklistMantenimiento(String nombre, String laboratorio, String responsable) {
        this.nombre = nombre;
        this.laboratorio = laboratorio;
        this.responsable = responsable;
    }

    /** Agrega una tarea al final de la lista. */
    public void agregarTarea(TareaMantenimiento tarea) {
        tareas.add(tarea);
    }

    /** @return vista de solo lectura de las tareas (los objetos tarea sí son modificables). */
    public List<TareaMantenimiento> obtenerTareas() {
        return Collections.unmodifiableList(tareas);
    }

    /** @return suma de los minutos estimados de todas las tareas. */
    public int totalMinutosEstimados() {
        int total = 0;
        for (TareaMantenimiento tarea : tareas) {
            total += tarea.getMinutosEstimados();
        }
        return total;
    }

    /** @return porcentaje (0 a 100) de tareas completadas. */
    public int porcentajeAvance() {
        if (tareas.isEmpty()) {
            return 0;
        }
        int completadas = 0;
        for (TareaMantenimiento tarea : tareas) {
            if (tarea.isCompletada()) {
                completadas++;
            }
        }
        return completadas * 100 / tareas.size();
    }

    /**
     * CLONADO PROFUNDO: copia la lista y también cada una de sus tareas.
     * La copia es totalmente independiente del original.
     */
    @Override
    public ChecklistMantenimiento clonar() {
        ChecklistMantenimiento copia = new ChecklistMantenimiento(nombre, laboratorio, responsable);
        for (TareaMantenimiento tarea : tareas) {
            copia.tareas.add(tarea.clonar()); // se clona cada tarea
        }
        return copia;
    }

    /**
     * CLONADO SUPERFICIAL (solo con fines didácticos): la copia reutiliza los MISMOS objetos
     * tarea del original. Sirve para demostrar por qué el clonado profundo es necesario:
     * completar una tarea en la copia también la completa en el original.
     */
    public ChecklistMantenimiento clonarSuperficial() {
        ChecklistMantenimiento copia = new ChecklistMantenimiento(nombre, laboratorio, responsable);
        copia.tareas.addAll(this.tareas); // mismas referencias: ¡compartidas!
        return copia;
    }

    public String getNombre() { return nombre; }

    public String getLaboratorio() { return laboratorio; }

    public void setLaboratorio(String laboratorio) { this.laboratorio = laboratorio; }

    public String getResponsable() { return responsable; }

    public void setResponsable(String responsable) { this.responsable = responsable; }
}
