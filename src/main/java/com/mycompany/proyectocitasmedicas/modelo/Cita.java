package com.mycompany.proyectocitasmedicas.modelo;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/**
 * Cita agendada por un paciente con un medico en una fecha y hora concretas.
 */
public class Cita {

    private final String folio;
    private final Usuario paciente;
    private final Doctor doctor;
    private final LocalDateTime creadaEn;

    private LocalDate fecha;
    private LocalTime hora;
    private TipoConsulta tipo;
    private String motivo;
    private String telefonoContacto;
    private EstadoCita estado;

    /** Lo que el medico anoto despues de atender. */
    private String notasMedico;

    /** Calificacion de 1 a 5 que dejo el paciente, o null si aun no califica. */
    private Integer calificacion;
    private String comentario;

    public Cita(String folio, Usuario paciente, Doctor doctor, LocalDate fecha, LocalTime hora,
                TipoConsulta tipo, String motivo, String telefonoContacto, EstadoCita estado,
                LocalDateTime creadaEn) {
        this.folio = folio;
        this.paciente = paciente;
        this.doctor = doctor;
        this.fecha = fecha;
        this.hora = hora;
        this.tipo = tipo;
        this.motivo = motivo;
        this.telefonoContacto = telefonoContacto;
        this.estado = estado;
        this.creadaEn = creadaEn;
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

    public LocalDateTime getCreadaEn() {
        return creadaEn;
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

    public TipoConsulta getTipo() {
        return tipo;
    }

    public void setTipo(TipoConsulta tipo) {
        this.tipo = tipo;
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

    public String getNotasMedico() {
        return notasMedico;
    }

    public void setNotasMedico(String notasMedico) {
        this.notasMedico = notasMedico;
    }

    public Integer getCalificacion() {
        return calificacion;
    }

    public void setCalificacion(Integer calificacion) {
        this.calificacion = calificacion;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public boolean estaCalificada() {
        return calificacion != null;
    }

    public boolean esFutura() {
        return getFechaHora().isAfter(LocalDateTime.now());
    }

    /** Costo final segun el tipo de consulta y la tarifa del medico. */
    public double getCosto() {
        return tipo.calcularCosto(doctor.getCostoConsulta());
    }

    /**
     * Cuanto falta para la cita, en texto corto: "hoy", "manana", "en 5 dias".
     * Devuelve cadena vacia si ya paso.
     */
    public String getCuentaRegresiva() {
        if (!esFutura()) {
            return "";
        }
        long horas = Duration.between(LocalDateTime.now(), getFechaHora()).toHours();
        if (horas < 1) {
            return "en menos de 1 hora";
        }
        if (fecha.equals(LocalDate.now())) {
            return "hoy, en " + horas + (horas == 1 ? " hora" : " horas");
        }
        long dias = ChronoUnit.DAYS.between(LocalDate.now(), fecha);
        if (dias == 1) {
            return "manana";
        }
        return "en " + dias + " dias";
    }

    /** Texto sobre el que se filtra en el buscador de "Mis citas". */
    public String getTextoBusqueda() {
        return (doctor.getNombre() + " " + doctor.getEspecialidad() + " " + doctor.getConsultorio()
                + " " + (motivo == null ? "" : motivo) + " " + estado.getEtiqueta()
                + " " + folio + " " + tipo.getEtiqueta()).toLowerCase();
    }
}
