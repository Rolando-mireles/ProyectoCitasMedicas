package com.mycompany.proyectocitasmedicas.navegacion;

import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.modelo.Doctor;
import com.mycompany.proyectocitasmedicas.modelo.Usuario;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Estado compartido entre pantallas: quien inicio sesion, que cita se esta
 * viendo y la cita que se esta armando durante el flujo de agendado.
 */
public final class Sesion {

    /** Para que "Seleccionar fecha" sepa si crea una cita o mueve una existente. */
    public enum Modo {
        AGENDAR, REAGENDAR
    }

    private static Sesion instancia;

    private Usuario usuario;

    // Borrador del flujo agendar / reagendar.
    private Modo modo = Modo.AGENDAR;
    private Doctor doctorSeleccionado;
    private LocalDate fechaSeleccionada;
    private LocalTime horaSeleccionada;
    private Cita citaSeleccionada;

    /** Medico cuya ficha se esta viendo, sin que implique agendar con el. */
    private Doctor doctorConsultado;

    /** Especialidad elegida en el catalogo, para prefiltrar el buscador. */
    private String especialidadElegida;

    private Sesion() {
    }

    public static synchronized Sesion getInstancia() {
        if (instancia == null) {
            instancia = new Sesion();
        }
        return instancia;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void iniciar(Usuario usuario) {
        this.usuario = usuario;
        limpiarBorrador();
    }

    /** Cierra sesion y borra todo el estado para no filtrar datos al siguiente usuario. */
    public void cerrar() {
        this.usuario = null;
        this.citaSeleccionada = null;
        limpiarBorrador();
    }

    public boolean haySesion() {
        return usuario != null;
    }

    // --- Flujo de agendado -------------------------------------------------

    public Modo getModo() {
        return modo;
    }

    /** Arranca el flujo para crear una cita nueva con el medico elegido. */
    public void iniciarAgendado(Doctor doctor) {
        this.modo = Modo.AGENDAR;
        this.doctorSeleccionado = doctor;
        this.fechaSeleccionada = null;
        this.horaSeleccionada = null;
        this.citaSeleccionada = null;
    }

    /** Arranca el flujo para mover una cita que ya existe. */
    public void iniciarReagendado(Cita cita) {
        this.modo = Modo.REAGENDAR;
        this.citaSeleccionada = cita;
        this.doctorSeleccionado = cita.getDoctor();
        this.fechaSeleccionada = cita.getFecha();
        this.horaSeleccionada = null;
    }

    public void limpiarBorrador() {
        this.modo = Modo.AGENDAR;
        this.doctorSeleccionado = null;
        this.fechaSeleccionada = null;
        this.horaSeleccionada = null;
    }

    public Doctor getDoctorSeleccionado() {
        return doctorSeleccionado;
    }

    public LocalDate getFechaSeleccionada() {
        return fechaSeleccionada;
    }

    public void setFechaSeleccionada(LocalDate fecha) {
        this.fechaSeleccionada = fecha;
    }

    public LocalTime getHoraSeleccionada() {
        return horaSeleccionada;
    }

    public void setHoraSeleccionada(LocalTime hora) {
        this.horaSeleccionada = hora;
    }

    public Cita getCitaSeleccionada() {
        return citaSeleccionada;
    }

    public void setCitaSeleccionada(Cita cita) {
        this.citaSeleccionada = cita;
    }

    public Doctor getDoctorConsultado() {
        return doctorConsultado;
    }

    public void setDoctorConsultado(Doctor doctor) {
        this.doctorConsultado = doctor;
    }

    public String getEspecialidadElegida() {
        return especialidadElegida;
    }

    public void setEspecialidadElegida(String especialidad) {
        this.especialidadElegida = especialidad;
    }
}
