package mx.edu.soporte.patrones.abstractfactory;

import mx.edu.soporte.modelo.SistemaOperativo;

/** PRODUCTO CONCRETO (familia Windows): diagnóstico con herramientas nativas de Windows. */
public class DiagnosticoWindows implements Diagnostico {

    @Override
    public SistemaOperativo obtenerSistema() {
        return SistemaOperativo.WINDOWS;
    }

    @Override
    public String obtenerComando() {
        return "sfc /scannow";
    }

    @Override
    public String ejecutar(String equipo) {
        return "Diagnóstico Windows en " + equipo + ": se ejecuta '" + obtenerComando()
                + "' para verificar archivos del sistema y se revisa el Visor de eventos.";
    }
}
