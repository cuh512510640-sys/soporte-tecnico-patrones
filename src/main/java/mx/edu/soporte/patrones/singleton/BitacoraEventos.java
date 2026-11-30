package mx.edu.soporte.patrones.singleton;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * PATRÓN SINGLETON (variante "inicialización bajo demanda" o Holder).
 *
 * Problema: todos los módulos (notificaciones, construcción de solicitudes, etc.) deben
 * escribir en UNA sola bitácora para poder auditar lo ocurrido.
 *
 * Solución: la instancia vive dentro de una clase interna estática. La JVM garantiza que
 * esa clase se carga una sola vez y de forma segura entre hilos, sin necesidad de
 * "synchronized" en el acceso. Además es "perezosa": se crea hasta que se usa por primera vez.
 */
public final class BitacoraEventos {

    // Formato de fecha y hora para cada renglón de la bitácora
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Renglones registrados hasta el momento
    private final List<String> registros = new ArrayList<>();

    /** Constructor privado: impide crear más instancias desde fuera. */
    private BitacoraEventos() {
    }

    /**
     * Clase interna que guarda la instancia. Se carga hasta la primera llamada a
     * {@link BitacoraEventos#obtenerInstancia()}.
     */
    private static final class Contenedor {
        private static final BitacoraEventos INSTANCIA = new BitacoraEventos();
    }

    /** @return la única bitácora del sistema. */
    public static BitacoraEventos obtenerInstancia() {
        return Contenedor.INSTANCIA;
    }

    /**
     * Agrega un renglón a la bitácora con la fecha y hora actuales.
     *
     * @param modulo  nombre del módulo que registra el evento.
     * @param mensaje descripción del evento.
     */
    public synchronized void registrar(String modulo, String mensaje) {
        String renglon = String.format("[%s] [%s] %s",
                LocalDateTime.now().format(FORMATO_FECHA), modulo, mensaje);
        registros.add(renglon);
    }

    /** @return copia de solo lectura de todos los renglones registrados. */
    public synchronized List<String> obtenerRegistros() {
        return List.copyOf(registros);
    }

    /** @return cantidad de renglones registrados. */
    public synchronized int contarRegistros() {
        return registros.size();
    }

    /** Borra todos los renglones (útil al iniciar una demostración limpia). */
    public synchronized void limpiar() {
        registros.clear();
    }
}
