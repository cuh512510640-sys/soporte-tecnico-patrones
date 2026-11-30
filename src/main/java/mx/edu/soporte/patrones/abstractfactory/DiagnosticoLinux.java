package mx.edu.soporte.patrones.abstractfactory;

import mx.edu.soporte.modelo.SistemaOperativo;

/** PRODUCTO CONCRETO (familia Linux): diagnóstico con herramientas de la terminal de Linux. */
public class DiagnosticoLinux implements Diagnostico {

    @Override
    public SistemaOperativo obtenerSistema() {
        return SistemaOperativo.LINUX;
    }

    @Override
    public String obtenerComando() {
        return "journalctl -p err -b";
    }

    @Override
    public String ejecutar(String equipo) {
        return "Diagnóstico Linux en " + equipo + ": se ejecuta '" + obtenerComando()
                + "' para listar errores del arranque y se revisa el espacio con 'df -h'.";
    }
}
