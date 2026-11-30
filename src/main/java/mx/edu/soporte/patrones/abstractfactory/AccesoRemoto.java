package mx.edu.soporte.patrones.abstractfactory;

import mx.edu.soporte.modelo.SistemaOperativo;

/**
 * PRODUCTO ABSTRACTO B: herramienta para conectarse a distancia a un equipo.
 */
public interface AccesoRemoto {

    /** @return sistema operativo al que pertenece esta herramienta (su "familia"). */
    SistemaOperativo obtenerSistema();

    /** @return protocolo utilizado (por ejemplo RDP o SSH). */
    String obtenerProtocolo();

    /**
     * Simula la conexión remota a un equipo.
     *
     * @param equipo etiqueta de inventario del equipo.
     * @return texto con el comando de conexión.
     */
    String conectar(String equipo);
}
