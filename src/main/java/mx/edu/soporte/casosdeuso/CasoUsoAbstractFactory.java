package mx.edu.soporte.casosdeuso;

import mx.edu.soporte.modelo.SistemaOperativo;
import mx.edu.soporte.patrones.abstractfactory.FabricaHerramientasSoporte;
import mx.edu.soporte.patrones.abstractfactory.FabricaLinux;
import mx.edu.soporte.patrones.abstractfactory.FabricaWindows;
import mx.edu.soporte.patrones.abstractfactory.TecnicoSoporte;

/**
 * CASO DE USO 3 - ABSTRACT FACTORY: "Herramientas de soporte según el sistema operativo".
 *
 * El técnico es el mismo; solo cambia la fábrica que recibe. Obtiene un juego completo y
 * coherente de herramientas (diagnóstico, acceso remoto y mantenimiento).
 */
public final class CasoUsoAbstractFactory {

    private CasoUsoAbstractFactory() {
    }

    /** Devuelve la fábrica que corresponde al sistema operativo del laboratorio. */
    static FabricaHerramientasSoporte elegirFabrica(SistemaOperativo sistema) {
        if (sistema == SistemaOperativo.LINUX) {
            return new FabricaLinux();
        }
        return new FabricaWindows();
    }

    /** Ejecuta la demostración e imprime el resultado en consola. */
    public static void ejecutar() {
        Consola.titulo("CASO DE USO 3 - ABSTRACT FACTORY: Herramientas por sistema operativo");

        Consola.paso("Laboratorio 1 con equipos WINDOWS");
        TecnicoSoporte tecnicoWindows =
                new TecnicoSoporte("Carlos", elegirFabrica(SistemaOperativo.WINDOWS));
        for (String renglon : tecnicoWindows.atenderEquipo("PC-014")) {
            Consola.linea(renglon);
        }

        Consola.paso("Laboratorio 4 con equipos LINUX (mismo código, otra fábrica)");
        TecnicoSoporte tecnicoLinux =
                new TecnicoSoporte("Carlos", elegirFabrica(SistemaOperativo.LINUX));
        for (String renglon : tecnicoLinux.atenderEquipo("LNX-007")) {
            Consola.linea(renglon);
        }
    }
}
