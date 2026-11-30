package mx.edu.soporte.patrones.abstractfactory;

import java.util.ArrayList;
import java.util.List;

/**
 * CLIENTE del patrón Abstract Factory.
 *
 * Trabaja ÚNICAMENTE con las interfaces (Diagnostico, AccesoRemoto, Mantenimiento) y con la
 * fábrica abstracta. No sabe si está usando herramientas de Windows o de Linux, por lo que
 * el mismo código atiende ambos tipos de laboratorio.
 */
public class TecnicoSoporte {

    private final String nombre;
    private final Diagnostico diagnostico;
    private final AccesoRemoto accesoRemoto;
    private final Mantenimiento mantenimiento;

    /**
     * @param nombre nombre del técnico.
     * @param fabrica fábrica que le entrega su juego de herramientas.
     */
    public TecnicoSoporte(String nombre, FabricaHerramientasSoporte fabrica) {
        this.nombre = nombre;
        // Se pide a la fábrica cada pieza; todas pertenecen a la misma familia
        this.diagnostico = fabrica.crearDiagnostico();
        this.accesoRemoto = fabrica.crearAccesoRemoto();
        this.mantenimiento = fabrica.crearMantenimiento();
    }

    /**
     * Atiende un equipo: se conecta, ejecuta el diagnóstico y propone el mantenimiento.
     *
     * @param equipo etiqueta de inventario del equipo.
     * @return renglones con el reporte de la atención.
     */
    public List<String> atenderEquipo(String equipo) {
        List<String> reporte = new ArrayList<>();
        reporte.add("Técnico " + nombre + " atiende el equipo " + equipo);
        reporte.add(accesoRemoto.conectar(equipo));
        reporte.add(diagnostico.ejecutar(equipo));
        int numero = 1;
        for (String paso : mantenimiento.obtenerPasos()) {
            reporte.add("Mantenimiento paso " + numero + ": " + paso);
            numero++;
        }
        return reporte;
    }

    public Diagnostico getDiagnostico() { return diagnostico; }

    public AccesoRemoto getAccesoRemoto() { return accesoRemoto; }

    public Mantenimiento getMantenimiento() { return mantenimiento; }
}
