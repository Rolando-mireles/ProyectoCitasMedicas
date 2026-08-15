package com.mycompany.proyectocitasmedicas.modelo;

import java.time.LocalDateTime;

/**
 * Una linea de la bitacora de una cita: quedo registrado que paso y cuando.
 * Sirve para que el paciente pueda ver por que su cita cambio de estado.
 */
public class MovimientoCita {

    private final String folioCita;
    private final LocalDateTime momento;
    private final String descripcion;

    public MovimientoCita(String folioCita, LocalDateTime momento, String descripcion) {
        this.folioCita = folioCita;
        this.momento = momento;
        this.descripcion = descripcion;
    }

    public String getFolioCita() {
        return folioCita;
    }

    public LocalDateTime getMomento() {
        return momento;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
