package mx.edu.soporte.patrones.abstractfactory;

/** FÁBRICA CONCRETA: produce la familia completa de herramientas para equipos Windows. */
public class FabricaWindows implements FabricaHerramientasSoporte {

    @Override
    public Diagnostico crearDiagnostico() {
        return new DiagnosticoWindows();
    }

    @Override
    public AccesoRemoto crearAccesoRemoto() {
        return new AccesoRemotoWindows();
    }

    @Override
    public Mantenimiento crearMantenimiento() {
        return new MantenimientoWindows();
    }
}
