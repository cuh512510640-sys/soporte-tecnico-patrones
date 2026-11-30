package mx.edu.soporte.patrones.singleton;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import mx.edu.soporte.modelo.Prioridad;

/**
 * PATRÓN SINGLETON (variante "double-checked locking").
 *
 * Problema: los parámetros institucionales (nombre del centro, correo de soporte,
 * prefijo de folios y tiempo máximo de atención por prioridad) deben ser los MISMOS
 * para todo el sistema. Si cada módulo creara su propia configuración, podrían
 * existir valores contradictorios.
 *
 * Solución: la clase controla su propia creación. El constructor es privado y el único
 * acceso es {@link #obtenerInstancia()}, que siempre devuelve el mismo objeto.
 */
public final class ConfiguracionSistema {

    // Única instancia. "volatile" evita que un hilo vea el objeto a medio construir.
    private static volatile ConfiguracionSistema instancia;

    // Cuenta cuántas veces se ejecutó el constructor (sirve para comprobar que fue solo 1).
    private static final AtomicInteger vecesCreada = new AtomicInteger(0);

    // Datos institucionales (solo lectura una vez creados)
    private final String nombreCentro;
    private final String correoSoporte;
    private final String prefijoFolio;

    // Horas máximas de atención según la prioridad (SLA interno del laboratorio)
    private final Map<Prioridad, Integer> horasLimite = new EnumMap<>(Prioridad.class);

    /**
     * Constructor PRIVADO: nadie fuera de esta clase puede hacer "new ConfiguracionSistema()".
     */
    private ConfiguracionSistema() {
        vecesCreada.incrementAndGet();
        this.nombreCentro = "Centro Universitario - Laboratorios de Informática";
        this.correoSoporte = "soporte.laboratorios@centro.edu.mx";
        this.prefijoFolio = "SOP";
        horasLimite.put(Prioridad.BAJA, 72);
        horasLimite.put(Prioridad.MEDIA, 48);
        horasLimite.put(Prioridad.ALTA, 24);
        horasLimite.put(Prioridad.CRITICA, 4);
    }

    /**
     * Punto de acceso global a la única instancia.
     * Usa doble verificación: la primera sin bloqueo (rápida) y la segunda dentro de un
     * bloque sincronizado, para que dos hilos no creen dos objetos a la vez.
     *
     * @return la instancia única de la configuración.
     */
    public static ConfiguracionSistema obtenerInstancia() {
        ConfiguracionSistema resultado = instancia;      // primera lectura (sin bloqueo)
        if (resultado == null) {
            synchronized (ConfiguracionSistema.class) {
                resultado = instancia;                    // segunda verificación (con bloqueo)
                if (resultado == null) {
                    resultado = new ConfiguracionSistema();
                    instancia = resultado;
                }
            }
        }
        return resultado;
    }

    /** @return cuántas veces se construyó realmente la clase (debe ser siempre 1 o 0). */
    public static int obtenerVecesCreada() {
        return vecesCreada.get();
    }

    /** @return nombre del centro educativo. */
    public String getNombreCentro() {
        return nombreCentro;
    }

    /** @return correo oficial del área de soporte. */
    public String getCorreoSoporte() {
        return correoSoporte;
    }

    /** @return prefijo con el que inician los folios de las solicitudes (por ejemplo "SOP"). */
    public String getPrefijoFolio() {
        return prefijoFolio;
    }

    /**
     * Consulta el tiempo máximo de atención de una prioridad.
     *
     * @param prioridad prioridad a consultar.
     * @return horas máximas para atender la solicitud.
     */
    public synchronized int obtenerHorasLimite(Prioridad prioridad) {
        return horasLimite.get(prioridad);
    }

    /**
     * Cambia el tiempo máximo de atención de una prioridad.
     * Como la instancia es compartida, el cambio lo ven TODOS los módulos del sistema.
     *
     * @param prioridad prioridad a modificar.
     * @param horas     nuevo límite en horas (debe ser mayor que cero).
     * @throws IllegalArgumentException si las horas no son positivas.
     */
    public synchronized void establecerHorasLimite(Prioridad prioridad, int horas) {
        if (horas <= 0) {
            throw new IllegalArgumentException("Las horas límite deben ser mayores que cero.");
        }
        horasLimite.put(prioridad, horas);
    }
}
