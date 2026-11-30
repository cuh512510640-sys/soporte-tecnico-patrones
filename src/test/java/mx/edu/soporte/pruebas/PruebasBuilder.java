package mx.edu.soporte.pruebas;

import static mx.edu.soporte.pruebas.Afirmaciones.afirmarIgual;
import static mx.edu.soporte.pruebas.Afirmaciones.afirmarLanza;
import static mx.edu.soporte.pruebas.Afirmaciones.afirmarObjetoDistinto;
import static mx.edu.soporte.pruebas.Afirmaciones.afirmarVerdadero;

import mx.edu.soporte.modelo.CanalContacto;
import mx.edu.soporte.modelo.EstadoSolicitud;
import mx.edu.soporte.modelo.Prioridad;
import mx.edu.soporte.modelo.SistemaOperativo;
import mx.edu.soporte.modelo.TipoIncidencia;
import mx.edu.soporte.patrones.builder.ConstructorSolicitud;
import mx.edu.soporte.patrones.builder.DirectorSolicitudes;
import mx.edu.soporte.patrones.builder.SolicitudSoporte;

/** Pruebas del patrón Builder. */
public class PruebasBuilder {

    /** Devuelve un constructor con los datos mínimos válidos ya cargados. */
    private ConstructorSolicitud constructorMinimo() {
        return new ConstructorSolicitud()
                .solicitante("Ana Torres")
                .contacto("ana@centro.edu.mx")
                .laboratorio("Laboratorio 1")
                .tipo(TipoIncidencia.SOFTWARE)
                .descripcion("El programa se cierra solo al abrirlo.");
    }

    @Prueba("Una solicitud con los datos mínimos usa los valores por defecto")
    public void valoresPorDefecto() {
        SolicitudSoporte solicitud = constructorMinimo().construir();
        afirmarIgual(Prioridad.MEDIA, solicitud.getPrioridad(), "Prioridad por defecto");
        afirmarIgual(CanalContacto.CORREO, solicitud.getCanalContacto(), "Canal por defecto");
        afirmarIgual(SistemaOperativo.WINDOWS, solicitud.getSistemaOperativo(), "Sistema por defecto");
        afirmarIgual(EstadoSolicitud.ABIERTA, solicitud.getEstado(), "Estado inicial");
        afirmarVerdadero(!solicitud.isRequiereVisita(), "Sin visita por defecto");
    }

    @Prueba("Los datos opcionales se conservan en la solicitud construida")
    public void datosOpcionales() {
        SolicitudSoporte solicitud = constructorMinimo()
                .equipo("PC-007").prioridad(Prioridad.ALTA).requiereVisita(true)
                .agregarEtiqueta("urgente").construir();
        afirmarIgual("PC-007", solicitud.getEquipo(), "Equipo");
        afirmarIgual(Prioridad.ALTA, solicitud.getPrioridad(), "Prioridad");
        afirmarVerdadero(solicitud.isRequiereVisita(), "Requiere visita");
        afirmarIgual(1, solicitud.getEtiquetas().size(), "Etiquetas");
    }

    @Prueba("El folio sigue el formato SOP-AÑO-0000 y es distinto en cada solicitud")
    public void foliosUnicosYConFormato() {
        SolicitudSoporte primera = constructorMinimo().construir();
        SolicitudSoporte segunda = constructorMinimo().construir();
        afirmarVerdadero(primera.getFolio().matches("SOP-\\d{4}-\\d{4}"), "Formato del folio: " + primera.getFolio());
        afirmarVerdadero(!primera.getFolio().equals(segunda.getFolio()), "Los folios no deben repetirse");
    }

    @Prueba("El constructor rechaza solicitudes sin datos obligatorios y lista todos los errores")
    public void rechazaDatosFaltantes() {
        Exception error = afirmarLanza(IllegalStateException.class,
                () -> new ConstructorSolicitud().construir(), "Un constructor vacío no debe construir");
        afirmarVerdadero(error.getMessage().contains("solicitante"), "Debe avisar del solicitante");
        afirmarVerdadero(error.getMessage().contains("laboratorio"), "Debe avisar del laboratorio");
        afirmarVerdadero(error.getMessage().contains("tipo"), "Debe avisar del tipo");
        afirmarVerdadero(error.getMessage().contains("descripción"), "Debe avisar de la descripción");
        afirmarVerdadero(error.getMessage().contains("contacto"), "Debe avisar del contacto");
    }

    @Prueba("El contacto debe ser coherente con el canal elegido")
    public void validaContactoSegunCanal() {
        afirmarLanza(IllegalStateException.class,
                () -> constructorMinimo().contacto("sin-arroba").construir(), "Correo inválido");
        afirmarLanza(IllegalStateException.class,
                () -> constructorMinimo().canalContacto(CanalContacto.SMS).contacto("123").construir(),
                "SMS necesita 10 dígitos");
        SolicitudSoporte valida = constructorMinimo()
                .canalContacto(CanalContacto.SMS).contacto("7711234567").construir();
        afirmarIgual(CanalContacto.SMS, valida.getCanalContacto(), "SMS con 10 dígitos es válido");
    }

    @Prueba("Regla de negocio: el mantenimiento preventivo no puede ser crítico")
    public void preventivoNoPuedeSerCritico() {
        afirmarLanza(IllegalStateException.class,
                () -> constructorMinimo().tipo(TipoIncidencia.MANTENIMIENTO_PREVENTIVO)
                        .prioridad(Prioridad.CRITICA).construir(),
                "Preventivo + crítica debe rechazarse");
    }

    @Prueba("La descripción debe tener al menos 10 caracteres")
    public void descripcionMinima() {
        afirmarLanza(IllegalStateException.class,
                () -> constructorMinimo().descripcion("corto").construir(), "Descripción muy corta");
    }

    @Prueba("Una solicitud cerrada ya no puede cambiar de estado")
    public void solicitudCerradaNoCambia() {
        SolicitudSoporte solicitud = constructorMinimo().construir();
        solicitud.cambiarEstado(EstadoSolicitud.CERRADA);
        afirmarLanza(IllegalStateException.class,
                () -> solicitud.cambiarEstado(EstadoSolicitud.ABIERTA), "Cerrada es un estado final");
    }

    @Prueba("Las etiquetas de la solicitud no se pueden modificar desde fuera")
    public void etiquetasInmutables() {
        SolicitudSoporte solicitud = constructorMinimo().agregarEtiqueta("a").construir();
        afirmarLanza(UnsupportedOperationException.class,
                () -> solicitud.getEtiquetas().add("b"), "La lista de etiquetas es de solo lectura");
    }

    @Prueba("El Director construye las recetas con los valores esperados")
    public void directorConstruyeRecetas() {
        DirectorSolicitudes director = new DirectorSolicitudes(new ConstructorSolicitud());

        SolicitudSoporte red = director.construirFallaDeRedUrgente("Ana", "ana@centro.edu.mx", "Laboratorio 3");
        afirmarIgual(Prioridad.CRITICA, red.getPrioridad(), "Falla de red es crítica");
        afirmarIgual(TipoIncidencia.RED, red.getTipo(), "Tipo red");
        afirmarVerdadero(red.isRequiereVisita(), "Falla de red requiere visita");

        SolicitudSoporte preventivo = director.construirMantenimientoPreventivo(
                "Jefatura", "jefatura@centro.edu.mx", "Laboratorio 4", SistemaOperativo.LINUX);
        afirmarIgual(Prioridad.BAJA, preventivo.getPrioridad(), "Preventivo es de prioridad baja");
        afirmarIgual(SistemaOperativo.LINUX, preventivo.getSistemaOperativo(), "Sistema recibido");

        SolicitudSoporte noEnciende = director.construirEquipoNoEnciende("Luis", "7711234567", "Laboratorio 1", "PC-014");
        afirmarIgual(CanalContacto.SMS, noEnciende.getCanalContacto(), "Receta por SMS");
        afirmarIgual("PC-014", noEnciende.getEquipo(), "Equipo de la receta");
    }

    @Prueba("Reiniciar el constructor evita arrastrar datos de la solicitud anterior")
    public void reiniciarLimpiaElConstructor() {
        ConstructorSolicitud constructor = constructorMinimo().equipo("PC-001").agregarEtiqueta("x");
        SolicitudSoporte primera = constructor.construir();
        constructor.reiniciar();
        afirmarLanza(IllegalStateException.class, constructor::construir, "Tras reiniciar faltan datos");
        afirmarObjetoDistinto(primera, constructorMinimo().construir(), "Son solicitudes distintas");
        afirmarIgual("PC-001", primera.getEquipo(), "La solicitud ya creada no cambia");
    }
}
