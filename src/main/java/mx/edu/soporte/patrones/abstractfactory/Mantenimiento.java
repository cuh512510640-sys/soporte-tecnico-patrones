package mx.edu.soporte.patrones.abstractfactory;

import java.util.List;

import mx.edu.soporte.modelo.SistemaOperativo;

/**
 * PRODUCTO ABSTRACTO C: rutina de mantenimiento preventivo de un equipo.
 */
public interface Mantenimiento {

    /** @return sistema operativo al que pertenece esta rutina (su "familia"). */
    SistemaOperativo obtenerSistema();

    /** @return pasos ordenados de la rutina de mantenimiento. */
    List<String> obtenerPasos();
}
