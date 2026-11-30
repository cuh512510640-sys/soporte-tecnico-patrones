package mx.edu.soporte.patrones.builder;

import java.time.LocalDateTime;
import java.util.List;

import mx.edu.soporte.modelo.CanalContacto;
import mx.edu.soporte.modelo.EstadoSolicitud;
import mx.edu.soporte.modelo.Prioridad;
import mx.edu.soporte.modelo.SistemaOperativo;
import mx.edu.soporte.modelo.TipoIncidencia;

/**
 * PRODUCTO del patrón Builder: una solicitud de soporte técnico.
 *
 * Es un objeto con muchos datos (algunos obligatorios y otros opcionales). Su constructor
 * es de acceso de paquete: solo {@link ConstructorSolicitud} puede crearlo, así que es
 * imposible obtener una solicitud incompleta o inválida.
 * Todos los datos son inmutables, excepto el estado, que cambia durante la atención.
 */
public final class SolicitudSoporte {

    // ---- Datos obligatorios ----
    private final String folio;
    private final String solicitante;
    private final String contacto;
    private final String laboratorio;
    private final TipoIncidencia tipo;
    private final String descripcion;

    // ---- Datos opcionales (con valores por defecto) ----
    private final String equipo;
    private final Prioridad prioridad;
    private final SistemaOperativo sistemaOperativo;
    private final CanalContacto canalContacto;
    private final boolean requiereVisita;
    private final List<String> etiquetas;

    // ---- Datos generados ----
    private final LocalDateTime fechaCreacion;
    private EstadoSolicitud estado;

    /**
     * Constructor de acceso de paquete: lo invoca únicamente el constructor (Builder).
     *
     * @param constructor constructor con los datos ya validados.
     * @param folio       folio único generado para la solicitud.
     */
    SolicitudSoporte(ConstructorSolicitud constructor, String folio) {
        this.folio = folio;
        this.solicitante = constructor.solicitante;
        this.contacto = constructor.contacto;
        this.laboratorio = constructor.laboratorio;
        this.tipo = constructor.tipo;
        this.descripcion = constructor.descripcion;
        this.equipo = constructor.equipo;
        this.prioridad = constructor.prioridad;
        this.sistemaOperativo = constructor.sistemaOperativo;
        this.canalContacto = constructor.canalContacto;
        this.requiereVisita = constructor.requiereVisita;
        this.etiquetas = List.copyOf(constructor.etiquetas); // copia inmutable
        this.fechaCreacion = LocalDateTime.now();
        this.estado = EstadoSolicitud.ABIERTA;
    }

    public String getFolio() { return folio; }

    public String getSolicitante() { return solicitante; }

    public String getContacto() { return contacto; }

    public String getLaboratorio() { return laboratorio; }

    public TipoIncidencia getTipo() { return tipo; }

    public String getDescripcion() { return descripcion; }

    /** @return etiqueta de inventario del equipo, o {@code null} si el problema es general. */
    public String getEquipo() { return equipo; }

    public Prioridad getPrioridad() { return prioridad; }

    public SistemaOperativo getSistemaOperativo() { return sistemaOperativo; }

    public CanalContacto getCanalContacto() { return canalContacto; }

    public boolean isRequiereVisita() { return requiereVisita; }

    public List<String> getEtiquetas() { return etiquetas; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }

    public EstadoSolicitud getEstado() { return estado; }

    /**
     * Cambia el estado de la solicitud.
     *
     * @param nuevoEstado estado al que pasa la solicitud.
     * @throws IllegalStateException si la solicitud ya estaba cerrada.
     */
    public void cambiarEstado(EstadoSolicitud nuevoEstado) {
        if (this.estado == EstadoSolicitud.CERRADA) {
            throw new IllegalStateException("La solicitud " + folio + " ya está cerrada.");
        }
        this.estado = nuevoEstado;
    }

    @Override
    public String toString() {
        return String.format(
                "%s | %s | %s | prioridad %s | lab %s%s | estado %s",
                folio, tipo.getEtiqueta(), solicitante, prioridad.getEtiqueta(), laboratorio,
                equipo == null ? "" : " (equipo " + equipo + ")",
                estado.getEtiqueta());
    }
}
