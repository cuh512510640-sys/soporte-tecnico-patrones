package mx.edu.soporte.patrones.abstractfactory;

import mx.edu.soporte.modelo.SistemaOperativo;

/** PRODUCTO CONCRETO (familia Linux): conexión remota mediante SSH. */
public class AccesoRemotoLinux implements AccesoRemoto {

    @Override
    public SistemaOperativo obtenerSistema() {
        return SistemaOperativo.LINUX;
    }

    @Override
    public String obtenerProtocolo() {
        return "SSH";
    }

    @Override
    public String conectar(String equipo) {
        return "Conexión " + obtenerProtocolo() + " a " + equipo + ": ssh soporte@" + equipo;
    }
}
