package com.mycompany.proyectocitasmedicas.modelo;

/**
 * Estados por los que pasa una cita. Cada estado conoce su clase CSS para que
 * las vistas no tengan que traducirlo a mano.
 */
public enum EstadoCita {

    PENDIENTE("¡Pendiente!", "estado-pendiente"),
    CONFIRMADA("¡Confirmada!", "estado-confirmada"),
    CANCELADA("¡Cancelada!", "estado-cancelada"),
    ATENDIDA("Atendida", "estado-atendida");

    private final String etiqueta;
    private final String claseCss;

    EstadoCita(String etiqueta, String claseCss) {
        this.etiqueta = etiqueta;
        this.claseCss = claseCss;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getClaseCss() {
        return claseCss;
    }

    /** Solo las citas activas se pueden reagendar o cancelar. */
    public boolean esActiva() {
        return this == PENDIENTE || this == CONFIRMADA;
    }
}
