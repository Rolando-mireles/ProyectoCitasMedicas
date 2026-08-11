package com.mycompany.proyectocitasmedicas.servicio;

import com.mycompany.proyectocitasmedicas.datos.RepositorioCitas;
import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.modelo.Doctor;
import com.mycompany.proyectocitasmedicas.modelo.EstadoCita;
import com.mycompany.proyectocitasmedicas.modelo.Usuario;
import com.mycompany.proyectocitasmedicas.util.Formatos;
import com.mycompany.proyectocitasmedicas.util.Validaciones;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Agenda, reagenda y cancela citas aplicando las reglas del negocio:
 * no se agenda en el pasado, no se duplica el horario de un medico y solo las
 * citas activas se pueden modificar.
 */
public class ServicioCitas {

    private final RepositorioCitas repositorio;

    public ServicioCitas(RepositorioCitas repositorio) {
        this.repositorio = repositorio;
    }

    public List<Cita> listarPorPaciente(Usuario paciente) {
        return repositorio.listarPorPaciente(paciente);
    }

    /** Citas activas del paciente que aun no han ocurrido. */
    public List<Cita> listarProximas(Usuario paciente) {
        List<Cita> proximas = new ArrayList<>();
        for (Cita cita : repositorio.listarPorPaciente(paciente)) {
            if (cita.getEstado().esActiva() && cita.esFutura()) {
                proximas.add(cita);
            }
        }
        return proximas;
    }

    /** La cita activa mas cercana, o vacio si el paciente no tiene ninguna. */
    public Optional<Cita> proximaCita(Usuario paciente) {
        return listarProximas(paciente).stream().findFirst();
    }

    /** Filtra las citas del paciente por medico, especialidad, motivo o estado. */
    public List<Cita> buscar(Usuario paciente, String texto) {
        List<Cita> todas = repositorio.listarPorPaciente(paciente);
        if (texto == null || texto.isBlank()) {
            return todas;
        }
        String filtro = texto.trim().toLowerCase();
        List<Cita> resultado = new ArrayList<>();
        for (Cita cita : todas) {
            if (cita.getTextoBusqueda().contains(filtro)) {
                resultado.add(cita);
            }
        }
        return resultado;
    }

    /**
     * Horarios del medico que siguen libres ese dia. Para el dia de hoy tambien
     * descarta las horas que ya pasaron.
     */
    public List<LocalTime> horariosDisponibles(Doctor doctor, LocalDate fecha, String folioIgnorado) {
        List<LocalTime> disponibles = new ArrayList<>();
        if (doctor == null || fecha == null) {
            return disponibles;
        }
        for (LocalTime hora : doctor.getHorarios()) {
            boolean yaPaso = LocalDateTime.of(fecha, hora).isBefore(LocalDateTime.now());
            if (!yaPaso && !repositorio.horarioOcupado(doctor, fecha, hora, folioIgnorado)) {
                disponibles.add(hora);
            }
        }
        return disponibles;
    }

    /**
     * Crea una cita nueva en estado pendiente.
     *
     * @throws ValidacionException si falta un dato o el horario ya no esta libre
     */
    public Cita agendar(Usuario paciente, Doctor doctor, LocalDate fecha, LocalTime hora,
                        String nombrePaciente, String motivo, String telefono) throws ValidacionException {
        validarSeleccion(doctor, fecha, hora);
        if (Validaciones.estaVacio(nombrePaciente) || Validaciones.estaVacio(motivo)
                || Validaciones.estaVacio(telefono)) {
            throw new ValidacionException("Completa el nombre, el motivo y el telefono de contacto.");
        }
        if (!Validaciones.esTelefonoValido(telefono)) {
            throw new ValidacionException("El telefono debe tener 10 digitos, sin espacios.");
        }
        if (repositorio.horarioOcupado(doctor, fecha, hora, null)) {
            throw new ValidacionException("Ese horario acaba de ocuparse. Elige otro.");
        }

        Cita cita = new Cita(repositorio.siguienteFolio(), paciente, doctor, fecha, hora,
                motivo.trim(), telefono.trim(), EstadoCita.PENDIENTE);
        repositorio.guardar(cita);
        return cita;
    }

    /**
     * Mueve una cita activa a otra fecha y hora. La deja pendiente de
     * confirmacion porque el cambio lo debe aprobar el consultorio.
     */
    public void reagendar(Cita cita, LocalDate fecha, LocalTime hora) throws ValidacionException {
        if (!cita.getEstado().esActiva()) {
            throw new ValidacionException("Solo se pueden reagendar las citas pendientes o confirmadas.");
        }
        validarSeleccion(cita.getDoctor(), fecha, hora);
        if (repositorio.horarioOcupado(cita.getDoctor(), fecha, hora, cita.getFolio())) {
            throw new ValidacionException("Ese horario acaba de ocuparse. Elige otro.");
        }
        cita.setFecha(fecha);
        cita.setHora(hora);
        cita.setEstado(EstadoCita.PENDIENTE);
    }

    public void cancelar(Cita cita) throws ValidacionException {
        if (!cita.getEstado().esActiva()) {
            throw new ValidacionException("Esta cita ya no se puede cancelar.");
        }
        cita.setEstado(EstadoCita.CANCELADA);
    }

    /** Confirma una cita pendiente. Simula la respuesta del consultorio. */
    public void confirmar(Cita cita) throws ValidacionException {
        if (cita.getEstado() != EstadoCita.PENDIENTE) {
            throw new ValidacionException("Solo se pueden confirmar las citas pendientes.");
        }
        cita.setEstado(EstadoCita.CONFIRMADA);
    }

    private void validarSeleccion(Doctor doctor, LocalDate fecha, LocalTime hora) throws ValidacionException {
        if (doctor == null) {
            throw new ValidacionException("Primero elige un medico.");
        }
        if (fecha == null || hora == null) {
            throw new ValidacionException("Elige la fecha y la hora de la cita.");
        }
        if (LocalDateTime.of(fecha, hora).isBefore(LocalDateTime.now())) {
            throw new ValidacionException("No puedes agendar una cita en el pasado ("
                    + Formatos.fechaYHora(fecha, hora) + ").");
        }
    }

    /**
     * Datos de ejemplo para que "Mis citas" no aparezca vacia la primera vez
     * que un paciente entra.
     */
    public void generarCitasDeEjemplo(Usuario paciente, List<Doctor> doctores) {
        if (doctores.size() < 3 || !repositorio.listarPorPaciente(paciente).isEmpty()) {
            return;
        }
        LocalDate hoy = LocalDate.now();
        repositorio.guardar(new Cita(repositorio.siguienteFolio(), paciente, doctores.get(0),
                hoy.plusDays(3), LocalTime.of(11, 0), "Revision general", paciente.getTelefono(),
                EstadoCita.CONFIRMADA));
        repositorio.guardar(new Cita(repositorio.siguienteFolio(), paciente, doctores.get(1),
                hoy.plusDays(9), LocalTime.of(9, 0), "Examen de la vista", paciente.getTelefono(),
                EstadoCita.PENDIENTE));
        repositorio.guardar(new Cita(repositorio.siguienteFolio(), paciente, doctores.get(2),
                hoy.plusDays(14), LocalTime.of(15, 0), "Chequeo cardiaco", paciente.getTelefono(),
                EstadoCita.CANCELADA));
    }
}
