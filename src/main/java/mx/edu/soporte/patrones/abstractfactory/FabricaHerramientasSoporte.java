package mx.edu.soporte.patrones.abstractfactory;

/**
 * FÁBRICA ABSTRACTA del patrón Abstract Factory.
 *
 * Problema: un técnico necesita un JUEGO de herramientas que funcionen entre sí
 * (diagnóstico + acceso remoto + mantenimiento) y que sean del mismo sistema operativo.
 * Mezclar, por ejemplo, un diagnóstico de Windows con un acceso remoto de Linux sería un error.
 *
 * Solución: esta interfaz declara un método de creación por cada producto de la familia.
 * Cada fábrica concreta crea una familia completa y coherente.
 */
public interface FabricaHerramientasSoporte {

    /** @return herramienta de diagnóstico de la familia. */
    Diagnostico crearDiagnostico();

    /** @return herramienta de acceso remoto de la familia. */
    AccesoRemoto crearAccesoRemoto();

    /** @return rutina de mantenimiento de la familia. */
    Mantenimiento crearMantenimiento();
}
