package mx.edu.soporte.pruebas;

import static mx.edu.soporte.pruebas.Afirmaciones.afirmarIgual;
import static mx.edu.soporte.pruebas.Afirmaciones.afirmarLanza;
import static mx.edu.soporte.pruebas.Afirmaciones.afirmarObjetoDistinto;
import static mx.edu.soporte.pruebas.Afirmaciones.afirmarVerdadero;

import mx.edu.soporte.patrones.prototype.ChecklistMantenimiento;
import mx.edu.soporte.patrones.prototype.RegistroPlantillas;
import mx.edu.soporte.patrones.prototype.TareaMantenimiento;

/** Pruebas del patrón Prototype. */
public class PruebasPrototype {

    @Prueba("El clon es un objeto distinto pero con los mismos datos")
    public void clonEsDistintoPeroIgual() {
        ChecklistMantenimiento original = new RegistroPlantillas().crear("preventivo-mensual");
        ChecklistMantenimiento copia = original.clonar();
        afirmarObjetoDistinto(original, copia, "La copia debe ser otro objeto");
        afirmarIgual(original.getNombre(), copia.getNombre(), "Mismo nombre");
        afirmarIgual(original.obtenerTareas().size(), copia.obtenerTareas().size(), "Mismas tareas");
        afirmarIgual(original.totalMinutosEstimados(), copia.totalMinutosEstimados(), "Mismo tiempo estimado");
    }

    @Prueba("El clonado profundo no comparte tareas con el original")
    public void clonadoProfundoEsIndependiente() {
        ChecklistMantenimiento original = new RegistroPlantillas().crear("preventivo-mensual");
        ChecklistMantenimiento copia = original.clonar();
        copia.obtenerTareas().get(0).marcarCompletada();
        afirmarVerdadero(copia.obtenerTareas().get(0).isCompletada(), "La copia sí se modificó");
        afirmarVerdadero(!original.obtenerTareas().get(0).isCompletada(), "El original NO debe cambiar");
        afirmarObjetoDistinto(original.obtenerTareas().get(0), copia.obtenerTareas().get(0),
                "Las tareas deben ser objetos distintos");
    }

    @Prueba("El clonado superficial SÍ comparte tareas (demuestra el problema)")
    public void clonadoSuperficialComparteTareas() {
        ChecklistMantenimiento original = new RegistroPlantillas().crear("preventivo-mensual");
        ChecklistMantenimiento copia = original.clonarSuperficial();
        copia.obtenerTareas().get(0).marcarCompletada();
        afirmarVerdadero(original.obtenerTareas().get(0).isCompletada(),
                "Con clonado superficial el original se contamina");
    }

    @Prueba("Personalizar una copia (laboratorio y responsable) no afecta a la plantilla")
    public void personalizarCopiaNoAfectaPlantilla() {
        RegistroPlantillas registro = new RegistroPlantillas();
        ChecklistMantenimiento copia = registro.crear("preventivo-mensual");
        copia.setLaboratorio("Laboratorio 9");
        copia.setResponsable("Sofía");
        ChecklistMantenimiento otra = registro.crear("preventivo-mensual");
        afirmarIgual("Sin asignar", otra.getLaboratorio(), "La plantilla conserva su laboratorio");
        afirmarIgual("Sin asignar", otra.getResponsable(), "La plantilla conserva su responsable");
    }

    @Prueba("El registro entrega una copia nueva en cada petición")
    public void registroEntregaCopiasNuevas() {
        RegistroPlantillas registro = new RegistroPlantillas();
        afirmarObjetoDistinto(registro.crear("revision-semestral"), registro.crear("revision-semestral"),
                "Cada petición debe producir un objeto distinto");
    }

    @Prueba("El registro guarda copias de lo que se registra")
    public void registroGuardaCopias() {
        RegistroPlantillas registro = new RegistroPlantillas();
        ChecklistMantenimiento propia = new ChecklistMantenimiento("Propia", "Sin asignar", "Sin asignar");
        propia.agregarTarea(new TareaMantenimiento("Tarea A", 10));
        registro.registrar("propia", propia);
        propia.agregarTarea(new TareaMantenimiento("Tarea B", 10)); // cambio posterior al registro
        afirmarIgual(1, registro.crear("propia").obtenerTareas().size(),
                "La plantilla registrada no debe verse afectada por cambios posteriores");
    }

    @Prueba("Pedir una plantilla inexistente lanza un error claro")
    public void plantillaInexistente() {
        afirmarLanza(IllegalArgumentException.class,
                () -> new RegistroPlantillas().crear("no-existe"), "Clave desconocida");
    }

    @Prueba("El avance y el tiempo total se calculan correctamente")
    public void avanceYTiempo() {
        ChecklistMantenimiento lista = new ChecklistMantenimiento("Prueba", "Lab", "Técnico");
        lista.agregarTarea(new TareaMantenimiento("Uno", 10));
        lista.agregarTarea(new TareaMantenimiento("Dos", 20));
        afirmarIgual(30, lista.totalMinutosEstimados(), "Suma de minutos");
        afirmarIgual(0, lista.porcentajeAvance(), "Sin avance al inicio");
        lista.obtenerTareas().get(0).marcarCompletada();
        afirmarIgual(50, lista.porcentajeAvance(), "Una de dos tareas = 50%");
    }

    @Prueba("Una tarea no acepta minutos estimados menores o iguales a cero")
    public void tareaRechazaMinutosInvalidos() {
        afirmarLanza(IllegalArgumentException.class,
                () -> new TareaMantenimiento("Tarea", 0), "Minutos = 0 debe rechazarse");
    }
}
