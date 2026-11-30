package mx.edu.soporte.patrones.abstractfactory;

import java.util.List;

import mx.edu.soporte.modelo.SistemaOperativo;

/** PRODUCTO CONCRETO (familia Linux): rutina de mantenimiento para equipos Linux. */
public class MantenimientoLinux implements Mantenimiento {

    @Override
    public SistemaOperativo obtenerSistema() {
        return SistemaOperativo.LINUX;
    }

    @Override
    public List<String> obtenerPasos() {
        return List.of(
                "Limpiar archivos temporales (/tmp y caché de paquetes)",
                "Actualizar la lista de paquetes (apt update)",
                "Instalar actualizaciones de seguridad (apt upgrade)",
                "Eliminar paquetes que ya no se usan (apt autoremove)");
    }
}
