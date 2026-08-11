package com.mycompany.proyectocitasmedicas.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Cita agendada por un paciente con un medico en una fecha y hora concretas.
 */
public class Cita {

    private final String folio;
    private final Usuario paciente;
    private final Doctor doctor;
    private LocalDate fecha;
    private LocalTime hora;
    private String motivo;
    private String telefonoContacto;
    private EstadoCita estado;

    public Cita(String folio, Usuario paciente, Doctor doctor, LocalDate fecha, LocalTime hora,
                String motivo, String telefonoContacto, EstadoCita estado) {
        this.folio = folio;
        this.paciente = paciente;
        this.doctor = doctor;
        this.fecha = fecha;
        this.hora = hora;
        this.motivo = motivo;
        this.telefonoContacto = telefonoContacto;
        this.estado = estado;
    }

    public String getFolio() {
        return folio;
    }

    public Usuario getPaciente() {
        return paciente;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }

    public LocalDateTime getFechaHora() {
        return LocalDateTime.of(fecha, hora);
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getTelefonoContacto() {
        return telefonoContacto;
    }

    public void setTelefonoContacto(String telefonoContacto) {
        this.telefonoContacto = telefonoContacto;
    }

    public EstadoCita getEstado() {
        return estado;
    }

    public void setEstado(EstadoCita estado) {
        this.estado = estado;
    }

    public boolean esFutura() {
        return getFechaHora().isAfter(LocalDateTime.now());
    }

    /** Texto sobre el que se filtra en el buscador de "Mis citas". */
    public String getTextoBusqueda() {
        return (doctor.getNombre() + " " + doctor.getEspecialidad() + " " + doctor.getConsultorio()
                + " " + (motivo == null ? "" : motivo) + " " + estado.getEtiqueta()).toLowerCase();
    }
}
