package mx.edu.soporte.patrones.prototype;

/**
 * Una tarea individual dentro de una lista de mantenimiento (por ejemplo "Limpiar teclados").
 * Es un objeto MUTABLE (se puede marcar como completada), por eso es importante clonarlo
 * al copiar una lista: si se compartiera, completar una tarea en una copia la completaría
 * también en el original.
 */
public class TareaMantenimiento implements Prototipo<TareaMantenimiento> {

    private final String descripcion;
    private final int minutosEstimados;
    private boolean completada;

    /**
     * @param descripcion      qué hay que hacer.
     * @param minutosEstimados tiempo estimado para hacerlo (mayor que cero).
     */
    public TareaMantenimiento(String descripcion, int minutosEstimados) {
        if (minutosEstimados <= 0) {
            throw new IllegalArgumentException("Los minutos estimados deben ser mayores que cero.");
        }
        this.descripcion = descripcion;
        this.minutosEstimados = minutosEstimados;
        this.completada = false;
    }

    /** Marca la tarea como realizada. */
    public void marcarCompletada() {
        this.completada = true;
    }

    public String getDescripcion() { return descripcion; }

    public int getMinutosEstimados() { return minutosEstimados; }

    public boolean isCompletada() { return completada; }

    /** @return una tarea nueva con los mismos datos (incluido su estado de avance). */
    @Override
    public TareaMantenimiento clonar() {
        TareaMantenimiento copia = new TareaMantenimiento(descripcion, minutosEstimados);
        copia.completada = this.completada;
        return copia;
    }

    @Override
    public String toString() {
        return (completada ? "[x] " : "[ ] ") + descripcion + " (" + minutosEstimados + " min)";
    }
}
