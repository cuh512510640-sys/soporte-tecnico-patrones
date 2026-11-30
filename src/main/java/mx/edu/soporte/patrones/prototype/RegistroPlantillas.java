package mx.edu.soporte.patrones.prototype;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * REGISTRO DE PROTOTIPOS (Prototype Manager).
 *
 * Guarda plantillas con un nombre y entrega SIEMPRE una copia nueva al pedirla, de modo que
 * la plantilla original nunca se modifica por accidente.
 */
public class RegistroPlantillas {

    // Plantillas disponibles, en el orden en que se registraron
    private final Map<String, ChecklistMantenimiento> plantillas = new LinkedHashMap<>();

    /**
     * Crea el registro con las plantillas base del área de soporte.
     */
    public RegistroPlantillas() {
        cargarPlantillasBase();
    }

    /**
     * Registra una plantilla. Se guarda una COPIA para que cambios posteriores del objeto
     * original no alteren lo registrado.
     *
     * @param clave     nombre con el que se pedirá la plantilla.
     * @param plantilla lista que servirá como modelo.
     */
    public void registrar(String clave, ChecklistMantenimiento plantilla) {
        plantillas.put(clave, plantilla.clonar());
    }

    /**
     * Entrega una copia nueva de la plantilla solicitada.
     *
     * @param clave nombre de la plantilla.
     * @return copia profunda lista para personalizar.
     * @throws IllegalArgumentException si no existe una plantilla con esa clave.
     */
    public ChecklistMantenimiento crear(String clave) {
        ChecklistMantenimiento plantilla = plantillas.get(clave);
        if (plantilla == null) {
            throw new IllegalArgumentException("No existe la plantilla: " + clave);
        }
        return plantilla.clonar();
    }

    /** @return claves de las plantillas registradas. */
    public List<String> obtenerClaves() {
        return new ArrayList<>(plantillas.keySet());
    }

    /** Registra las dos plantillas que usa normalmente el área de soporte. */
    private void cargarPlantillasBase() {
        ChecklistMantenimiento mensual =
                new ChecklistMantenimiento("Preventivo mensual", "Sin asignar", "Sin asignar");
        mensual.agregarTarea(new TareaMantenimiento("Limpieza física de equipos y teclados", 40));
        mensual.agregarTarea(new TareaMantenimiento("Actualizar sistema operativo y antivirus", 30));
        mensual.agregarTarea(new TareaMantenimiento("Revisar cableado y puntos de red", 20));
        mensual.agregarTarea(new TareaMantenimiento("Probar proyector y periféricos", 15));
        registrar("preventivo-mensual", mensual);

        ChecklistMantenimiento semestral =
                new ChecklistMantenimiento("Revisión semestral", "Sin asignar", "Sin asignar");
        semestral.agregarTarea(new TareaMantenimiento("Respaldar imágenes de los equipos", 60));
        semestral.agregarTarea(new TareaMantenimiento("Cambiar pasta térmica en equipos con sobrecalentamiento", 90));
        semestral.agregarTarea(new TareaMantenimiento("Inventario físico de equipos y licencias", 45));
        registrar("revision-semestral", semestral);
    }
}
