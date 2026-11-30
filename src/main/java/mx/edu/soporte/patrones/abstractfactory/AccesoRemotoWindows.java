package mx.edu.soporte.patrones.abstractfactory;

import mx.edu.soporte.modelo.SistemaOperativo;

/** PRODUCTO CONCRETO (familia Windows): conexión remota mediante Escritorio Remoto (RDP). */
public class AccesoRemotoWindows implements AccesoRemoto {

    @Override
    public SistemaOperativo obtenerSistema() {
        return SistemaOperativo.WINDOWS;
    }

    @Override
    public String obtenerProtocolo() {
        return "RDP";
    }

    @Override
    public String conectar(String equipo) {
        return "Conexión " + obtenerProtocolo() + " a " + equipo + ": mstsc /v:" + equipo;
    }
}
