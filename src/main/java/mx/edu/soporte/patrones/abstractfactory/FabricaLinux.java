package mx.edu.soporte.patrones.abstractfactory;

/** FÁBRICA CONCRETA: produce la familia completa de herramientas para equipos Linux. */
public class FabricaLinux implements FabricaHerramientasSoporte {

    @Override
    public Diagnostico crearDiagnostico() {
        return new DiagnosticoLinux();
    }

    @Override
    public AccesoRemoto crearAccesoRemoto() {
        return new AccesoRemotoLinux();
    }

    @Override
    public Mantenimiento crearMantenimiento() {
        return new MantenimientoLinux();
    }
}
