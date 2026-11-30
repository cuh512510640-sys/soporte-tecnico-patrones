package mx.edu.soporte.pruebas;

import static mx.edu.soporte.pruebas.Afirmaciones.afirmarIgual;
import static mx.edu.soporte.pruebas.Afirmaciones.afirmarObjetoDistinto;
import static mx.edu.soporte.pruebas.Afirmaciones.afirmarVerdadero;

import java.util.List;

import mx.edu.soporte.modelo.SistemaOperativo;
import mx.edu.soporte.patrones.abstractfactory.FabricaHerramientasSoporte;
import mx.edu.soporte.patrones.abstractfactory.FabricaLinux;
import mx.edu.soporte.patrones.abstractfactory.FabricaWindows;
import mx.edu.soporte.patrones.abstractfactory.TecnicoSoporte;

/** Pruebas del patrón Abstract Factory. */
public class PruebasAbstractFactory {

    /** Verifica que los tres productos de una fábrica pertenezcan a la misma familia. */
    private void verificarFamilia(FabricaHerramientasSoporte fabrica, SistemaOperativo esperado) {
        afirmarIgual(esperado, fabrica.crearDiagnostico().obtenerSistema(), "Diagnóstico de la familia");
        afirmarIgual(esperado, fabrica.crearAccesoRemoto().obtenerSistema(), "Acceso remoto de la familia");
        afirmarIgual(esperado, fabrica.crearMantenimiento().obtenerSistema(), "Mantenimiento de la familia");
    }

    @Prueba("La fábrica de Windows produce solo productos de la familia Windows")
    public void familiaWindowsEsCoherente() {
        verificarFamilia(new FabricaWindows(), SistemaOperativo.WINDOWS);
    }

    @Prueba("La fábrica de Linux produce solo productos de la familia Linux")
    public void familiaLinuxEsCoherente() {
        verificarFamilia(new FabricaLinux(), SistemaOperativo.LINUX);
    }

    @Prueba("Cada familia usa su propio protocolo remoto (RDP en Windows, SSH en Linux)")
    public void protocolosPorFamilia() {
        afirmarIgual("RDP", new FabricaWindows().crearAccesoRemoto().obtenerProtocolo(), "Protocolo Windows");
        afirmarIgual("SSH", new FabricaLinux().crearAccesoRemoto().obtenerProtocolo(), "Protocolo Linux");
    }

    @Prueba("Cada llamada a la fábrica entrega un producto nuevo")
    public void cadaLlamadaCreaProductoNuevo() {
        FabricaHerramientasSoporte fabrica = new FabricaLinux();
        afirmarObjetoDistinto(fabrica.crearDiagnostico(), fabrica.crearDiagnostico(),
                "Deben ser objetos diferentes");
    }

    @Prueba("El técnico usa las herramientas de la fábrica recibida sin conocer la clase concreta")
    public void tecnicoUsaLaFabricaRecibida() {
        List<String> reporteWindows = new TecnicoSoporte("Carlos", new FabricaWindows()).atenderEquipo("PC-001");
        List<String> reporteLinux = new TecnicoSoporte("Carlos", new FabricaLinux()).atenderEquipo("LNX-001");

        afirmarVerdadero(reporteWindows.get(1).contains("mstsc"), "Windows debe usar mstsc");
        afirmarVerdadero(reporteLinux.get(1).contains("ssh"), "Linux debe usar ssh");
        afirmarVerdadero(reporteWindows.size() > 3, "Debe incluir los pasos de mantenimiento");
    }

    @Prueba("Las rutinas de mantenimiento tienen pasos distintos en cada familia")
    public void mantenimientoDifiere() {
        List<String> pasosWindows = new FabricaWindows().crearMantenimiento().obtenerPasos();
        List<String> pasosLinux = new FabricaLinux().crearMantenimiento().obtenerPasos();
        afirmarVerdadero(!pasosWindows.equals(pasosLinux), "Las rutinas deben ser diferentes");
    }
}
