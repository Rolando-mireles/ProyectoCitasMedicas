package com.mycompany.proyectocitasmedicas.modelo;

/**
 * Estados por los que pasa una cita. Cada estado conoce su clase CSS para que
 * las vistas no tengan que traducirlo a mano.
 */
public enum EstadoCita {

    PENDIENTE("Pendiente", "Esperando confirmacion del consultorio", "estado-pendiente"),
    CONFIRMADA("Confirmada", "El consultorio te espera", "estado-confirmada"),
    CANCELADA("Cancelada", "La cita no se llevara a cabo", "estado-cancelada"),
    ATENDIDA("Atendida", "La consulta ya ocurrio", "estado-atendida");

    private final String etiqueta;
    private final String descripcion;
    private final String claseCss;

    EstadoCita(String etiqueta, String descripcion, String claseCss) {
        this.etiqueta = etiqueta;
        this.descripcion = descripcion;
        this.claseCss = claseCss;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getClaseCss() {
        return claseCss;
    }

    /** Solo las citas activas se pueden reagendar o cancelar. */
    public boolean esActiva() {
        return this == PENDIENTE || this == CONFIRMADA;
    }

    /** Las citas cerradas ya no cambian: viven en el historial. */
    public boolean esCerrada() {
        return !esActiva();
    }
}
