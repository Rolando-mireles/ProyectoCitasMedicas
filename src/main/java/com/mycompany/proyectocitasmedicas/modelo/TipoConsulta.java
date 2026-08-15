package com.mycompany.proyectocitasmedicas.modelo;

/**
 * Motivo general de la visita. Afecta el costo porque un seguimiento cuesta
 * menos que una primera vez y una urgencia lleva recargo.
 */
public enum TipoConsulta {

    PRIMERA_VEZ("Primera vez", "Es tu primera consulta con este medico", 1.0),
    SEGUIMIENTO("Seguimiento", "Continuacion de un tratamiento en curso", 0.7),
    URGENCIA("Urgencia", "Requiere atencion prioritaria", 1.5);

    private final String etiqueta;
    private final String descripcion;
    private final double factorCosto;

    TipoConsulta(String etiqueta, String descripcion, double factorCosto) {
        this.etiqueta = etiqueta;
        this.descripcion = descripcion;
        this.factorCosto = factorCosto;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getFactorCosto() {
        return factorCosto;
    }

    /** Costo final de la consulta con este medico, redondeado al peso. */
    public double calcularCosto(double costoBase) {
        return Math.round(costoBase * factorCosto);
    }
}
