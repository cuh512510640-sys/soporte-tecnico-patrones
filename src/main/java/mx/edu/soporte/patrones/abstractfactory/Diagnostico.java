package mx.edu.soporte.patrones.abstractfactory;

import mx.edu.soporte.modelo.SistemaOperativo;

/**
 * PRODUCTO ABSTRACTO A: herramienta que revisa el estado de un equipo.
 * Cada familia (Windows, Linux) la implementa con sus propios comandos.
 */
public interface Diagnostico {

    /** @return sistema operativo al que pertenece esta herramienta (su "familia"). */
    SistemaOperativo obtenerSistema();

    /** @return comando que ejecutaría el diagnóstico. */
    String obtenerComando();

    /**
     * Simula la ejecución del diagnóstico sobre un equipo.
     *
     * @param equipo etiqueta de inventario del equipo.
     * @return resumen de lo que se ejecutó.
     */
    String ejecutar(String equipo);
}
