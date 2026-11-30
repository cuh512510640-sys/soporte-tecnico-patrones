package mx.edu.soporte.patrones.abstractfactory;

import java.util.List;

import mx.edu.soporte.modelo.SistemaOperativo;

/** PRODUCTO CONCRETO (familia Windows): rutina de mantenimiento para equipos Windows. */
public class MantenimientoWindows implements Mantenimiento {

    @Override
    public SistemaOperativo obtenerSistema() {
        return SistemaOperativo.WINDOWS;
    }

    @Override
    public List<String> obtenerPasos() {
        return List.of(
                "Vaciar la carpeta de archivos temporales (%TEMP%)",
                "Ejecutar el liberador de espacio en disco (cleanmgr)",
                "Instalar actualizaciones pendientes de Windows Update",
                "Verificar que el antivirus esté activo y actualizado");
    }
}
