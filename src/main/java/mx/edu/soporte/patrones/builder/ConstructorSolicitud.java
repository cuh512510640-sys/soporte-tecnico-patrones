package mx.edu.soporte.patrones.builder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import mx.edu.soporte.modelo.CanalContacto;
import mx.edu.soporte.modelo.Prioridad;
import mx.edu.soporte.modelo.SistemaOperativo;
import mx.edu.soporte.modelo.TipoIncidencia;
import mx.edu.soporte.patrones.singleton.BitacoraEventos;
import mx.edu.soporte.patrones.singleton.ConfiguracionSistema;

/**
 * CONSTRUCTOR (Builder) de {@link SolicitudSoporte}.
 *
 * Problema: una solicitud tiene más de 10 datos y muchos son opcionales. Un constructor con
 * tantos parámetros sería ilegible ("new SolicitudSoporte(a, b, null, null, true, ...)").
 *
 * Solución: se arma paso a paso con una interfaz fluida (cada método devuelve "this") y al
 * final {@link #construir()} valida las reglas de negocio y entrega el objeto terminado.
 */
public class ConstructorSolicitud {

    // Consecutivo para generar folios únicos (compartido por todos los constructores)
    private static final AtomicInteger consecutivo = new AtomicInteger(0);

    // Campos de acceso de paquete: los lee SolicitudSoporte al crearse
    String solicitante;
    String contacto;
    String laboratorio;
    String equipo;
    String descripcion;
    TipoIncidencia tipo;
    Prioridad prioridad = Prioridad.MEDIA;                   // valor por defecto
    SistemaOperativo sistemaOperativo = SistemaOperativo.WINDOWS; // valor por defecto
    CanalContacto canalContacto = CanalContacto.CORREO;      // valor por defecto
    boolean requiereVisita = false;                          // valor por defecto
    final List<String> etiquetas = new ArrayList<>();

    // ------------------------------------------------------------------
    // Pasos de construcción (interfaz fluida)
    // ------------------------------------------------------------------

    public ConstructorSolicitud solicitante(String solicitante) {
        this.solicitante = solicitante;
        return this;
    }

    public ConstructorSolicitud contacto(String contacto) {
        this.contacto = contacto;
        return this;
    }

    public ConstructorSolicitud laboratorio(String laboratorio) {
        this.laboratorio = laboratorio;
        return this;
    }

    public ConstructorSolicitud equipo(String equipo) {
        this.equipo = equipo;
        return this;
    }

    public ConstructorSolicitud tipo(TipoIncidencia tipo) {
        this.tipo = tipo;
        return this;
    }

    public ConstructorSolicitud descripcion(String descripcion) {
        this.descripcion = descripcion;
        return this;
    }

    public ConstructorSolicitud prioridad(Prioridad prioridad) {
        this.prioridad = prioridad;
        return this;
    }

    public ConstructorSolicitud sistemaOperativo(SistemaOperativo sistemaOperativo) {
        this.sistemaOperativo = sistemaOperativo;
        return this;
    }

    public ConstructorSolicitud canalContacto(CanalContacto canalContacto) {
        this.canalContacto = canalContacto;
        return this;
    }

    public ConstructorSolicitud requiereVisita(boolean requiereVisita) {
        this.requiereVisita = requiereVisita;
        return this;
    }

    public ConstructorSolicitud agregarEtiqueta(String etiqueta) {
        this.etiquetas.add(etiqueta);
        return this;
    }

    /**
     * Deja el constructor en su estado inicial para poder armar otra solicitud distinta.
     *
     * @return este mismo constructor, limpio.
     */
    public ConstructorSolicitud reiniciar() {
        solicitante = null;
        contacto = null;
        laboratorio = null;
        equipo = null;
        descripcion = null;
        tipo = null;
        prioridad = Prioridad.MEDIA;
        sistemaOperativo = SistemaOperativo.WINDOWS;
        canalContacto = CanalContacto.CORREO;
        requiereVisita = false;
        etiquetas.clear();
        return this;
    }

    // ------------------------------------------------------------------
    // Paso final: validar y construir
    // ------------------------------------------------------------------

    /**
     * Valida los datos acumulados y crea la solicitud.
     *
     * @return la solicitud terminada, con folio y estado ABIERTA.
     * @throws IllegalStateException si falta algún dato obligatorio o se rompe una regla de negocio.
     */
    public SolicitudSoporte construir() {
        List<String> errores = validar();
        if (!errores.isEmpty()) {
            throw new IllegalStateException(
                    "No se puede construir la solicitud: " + String.join("; ", errores));
        }
        SolicitudSoporte solicitud = new SolicitudSoporte(this, generarFolio());
        BitacoraEventos.obtenerInstancia().registrar("Constructor",
                "Solicitud creada: " + solicitud.getFolio());
        return solicitud;
    }

    /**
     * Revisa todas las reglas y devuelve la lista de problemas encontrados
     * (vacía si todo está correcto).
     */
    private List<String> validar() {
        List<String> errores = new ArrayList<>();

        // Campos obligatorios
        if (estaVacio(solicitante)) {
            errores.add("falta el nombre del solicitante");
        }
        if (estaVacio(laboratorio)) {
            errores.add("falta el laboratorio");
        }
        if (tipo == null) {
            errores.add("falta el tipo de incidencia");
        }
        if (estaVacio(descripcion) || descripcion.trim().length() < 10) {
            errores.add("la descripción debe tener al menos 10 caracteres");
        }

        // El dato de contacto debe ser coherente con el canal elegido
        if (estaVacio(contacto)) {
            errores.add("falta el dato de contacto");
        } else if (canalContacto == CanalContacto.CORREO
                && (!contacto.contains("@") || !contacto.contains("."))) {
            errores.add("el contacto no es un correo electrónico válido");
        } else if (canalContacto == CanalContacto.SMS && !contacto.matches("\\d{10}")) {
            errores.add("el contacto SMS debe ser un número de 10 dígitos");
        }

        // Regla de negocio: un mantenimiento preventivo nunca es una emergencia
        if (tipo == TipoIncidencia.MANTENIMIENTO_PREVENTIVO && prioridad == Prioridad.CRITICA) {
            errores.add("un mantenimiento preventivo no puede tener prioridad crítica");
        }
        return errores;
    }

    /** Genera un folio con el formato PREFIJO-AÑO-0001 usando la configuración global (Singleton). */
    private String generarFolio() {
        String prefijo = ConfiguracionSistema.obtenerInstancia().getPrefijoFolio();
        return String.format("%s-%d-%04d",
                prefijo, LocalDate.now().getYear(), consecutivo.incrementAndGet());
    }

    private boolean estaVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }
}
