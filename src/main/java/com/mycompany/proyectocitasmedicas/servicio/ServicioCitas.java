package com.mycompany.proyectocitasmedicas.servicio;

import com.mycompany.proyectocitasmedicas.datos.RepositorioCitas;
import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.modelo.Doctor;
import com.mycompany.proyectocitasmedicas.modelo.EstadoCita;
import com.mycompany.proyectocitasmedicas.modelo.MovimientoCita;
import com.mycompany.proyectocitasmedicas.modelo.TipoConsulta;
import com.mycompany.proyectocitasmedicas.modelo.Usuario;
import com.mycompany.proyectocitasmedicas.util.Formatos;
import com.mycompany.proyectocitasmedicas.util.Validaciones;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Agenda, reagenda, cancela y califica citas aplicando las reglas del negocio.
 *
 * <p>Cada cambio de estado queda anotado en la bitacora de la cita, para que el
 * paciente pueda ver su historia completa.</p>
 */
public class ServicioCitas {

    /** No se puede agendar con menos de esta anticipacion. */
    public static final Duration ANTICIPACION_MINIMA = Duration.ofHours(1);

    /** Tope de citas activas simultaneas por paciente. */
    public static final int MAXIMO_CITAS_ACTIVAS = 5;

    private final RepositorioCitas repositorio;

    public ServicioCitas(RepositorioCitas repositorio) {
        this.repositorio = repositorio;
    }

    // --- Consultas ---------------------------------------------------------

    public List<Cita> listarPorPaciente(Usuario paciente) {
        return repositorio.listarPorPaciente(paciente);
    }

    public Optional<Cita> buscarPorFolio(String folio) {
        return repositorio.buscarPorFolio(folio);
    }

    /** Citas activas del paciente que aun no han ocurrido, de la mas cercana en adelante. */
    public List<Cita> listarProximas(Usuario paciente) {
        List<Cita> proximas = new ArrayList<>();
        for (Cita cita : repositorio.listarPorPaciente(paciente)) {
            if (cita.getEstado().esActiva() && cita.esFutura()) {
                proximas.add(cita);
            }
        }
        return proximas;
    }

    /** Citas ya cerradas, de la mas reciente a la mas antigua. */
    public List<Cita> listarHistorial(Usuario paciente) {
        List<Cita> historial = new ArrayList<>();
        for (Cita cita : repositorio.listarPorPaciente(paciente)) {
            if (cita.getEstado().esCerrada()) {
                historial.add(cita);
            }
        }
        historial.sort(Comparator.comparing(Cita::getFechaHora).reversed());
        return historial;
    }

    /** La cita activa mas cercana, o vacio si el paciente no tiene ninguna. */
    public Optional<Cita> proximaCita(Usuario paciente) {
        return listarProximas(paciente).stream().findFirst();
    }

    /** Filtra las citas del paciente por medico, especialidad, motivo, folio o estado. */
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

    public List<MovimientoCita> historialDeCambios(Cita cita) {
        return repositorio.listarMovimientos(cita.getFolio());
    }

    /** Opiniones publicadas sobre un medico, de la mas reciente hacia atras. */
    public List<Cita> opinionesDe(Doctor doctor, int maximo) {
        return repositorio.listarCalificadasDe(doctor, maximo);
    }

    /**
     * Marca como atendidas las citas del paciente cuya hora ya paso. Se llama al
     * iniciar sesion para que el estado que ve el usuario sea el real.
     *
     * @return cuantas citas se cerraron
     */
    public int cerrarCitasVencidas(Usuario paciente) {
        return repositorio.cerrarCitasVencidas(paciente);
    }

    // --- Disponibilidad ----------------------------------------------------

    /**
     * Horarios del medico que siguen libres ese dia. Descarta los que ya
     * pasaron, los que no cumplen la anticipacion minima, los que otro paciente
     * ya aparto y aquellos en los que este paciente ya tiene otra cita.
     */
    public List<LocalTime> horariosDisponibles(Doctor doctor, Usuario paciente, LocalDate fecha,
                                               String folioIgnorado) {
        List<LocalTime> disponibles = new ArrayList<>();
        if (doctor == null || fecha == null || !doctor.atiende(fecha.getDayOfWeek())) {
            return disponibles;
        }
        LocalDateTime limite = LocalDateTime.now().plus(ANTICIPACION_MINIMA);

        for (LocalTime hora : doctor.horariosDe(fecha.getDayOfWeek())) {
            if (LocalDateTime.of(fecha, hora).isBefore(limite)) {
                continue;
            }
            if (repositorio.horarioOcupado(doctor, fecha, hora, folioIgnorado)) {
                continue;
            }
            if (paciente != null && repositorio.pacienteOcupado(paciente, fecha, hora, folioIgnorado)) {
                continue;
            }
            disponibles.add(hora);
        }
        return disponibles;
    }

    /** Primer dia, a partir de hoy, en el que el medico tiene algun hueco libre. */
    public Optional<LocalDate> primerDiaConCupo(Doctor doctor, Usuario paciente) {
        LocalDate dia = LocalDate.now();
        for (int i = 0; i < 60; i++) {
            if (!horariosDisponibles(doctor, paciente, dia, null).isEmpty()) {
                return Optional.of(dia);
            }
            dia = dia.plusDays(1);
        }
        return Optional.empty();
    }

    // --- Operaciones -------------------------------------------------------

    /**
     * Crea una cita nueva en estado pendiente.
     *
     * @throws ValidacionException si falta un dato o el horario ya no esta libre
     */
    public Cita agendar(Usuario paciente, Doctor doctor, LocalDate fecha, LocalTime hora,
                        TipoConsulta tipo, String nombrePaciente, String motivo, String telefono)
            throws ValidacionException {

        validarSeleccion(doctor, fecha, hora);
        if (tipo == null) {
            throw new ValidacionException("Elige el tipo de consulta.");
        }
        if (Validaciones.estaVacio(nombrePaciente) || Validaciones.estaVacio(motivo)
                || Validaciones.estaVacio(telefono)) {
            throw new ValidacionException("Completa el nombre, el motivo y el telefono de contacto.");
        }
        if (motivo.trim().length() < 5) {
            throw new ValidacionException("Describe el motivo con un poco mas de detalle.");
        }
        if (!Validaciones.esTelefonoValido(telefono)) {
            throw new ValidacionException("El telefono debe tener 10 digitos, sin espacios.");
        }
        if (listarProximas(paciente).size() >= MAXIMO_CITAS_ACTIVAS) {
            throw new ValidacionException("Ya tienes " + MAXIMO_CITAS_ACTIVAS
                    + " citas activas. Cancela o atiende alguna antes de agendar otra.");
        }
        validarCupo(paciente, doctor, fecha, hora, null);

        Cita cita = new Cita(repositorio.siguienteFolio(), paciente, doctor, fecha, hora, tipo,
                motivo.trim(), telefono.trim(), EstadoCita.PENDIENTE, LocalDateTime.now());
        repositorio.guardar(cita);
        anotar(cita, "Cita solicitada para el " + Formatos.fechaLarga(fecha)
                + " a las " + Formatos.hora(hora));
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
        validarCupo(cita.getPaciente(), cita.getDoctor(), fecha, hora, cita.getFolio());

        String antes = Formatos.fechaLarga(cita.getFecha()) + " a las " + Formatos.hora(cita.getHora());
        cita.setFecha(fecha);
        cita.setHora(hora);
        cita.setEstado(EstadoCita.PENDIENTE);
        repositorio.actualizar(cita);
        anotar(cita, "Reagendada del " + antes + " al " + Formatos.fechaLarga(fecha)
                + " a las " + Formatos.hora(hora));
    }

    public void cancelar(Cita cita, String motivo) throws ValidacionException {
        if (!cita.getEstado().esActiva()) {
            throw new ValidacionException("Esta cita ya no se puede cancelar.");
        }
        cita.setEstado(EstadoCita.CANCELADA);
        repositorio.actualizar(cita);
        anotar(cita, Validaciones.estaVacio(motivo)
                ? "Cita cancelada por el paciente"
                : "Cita cancelada por el paciente: " + motivo.trim());
    }

    /** Confirma una cita pendiente. Simula la respuesta del consultorio. */
    public void confirmar(Cita cita) throws ValidacionException {
        if (cita.getEstado() != EstadoCita.PENDIENTE) {
            throw new ValidacionException("Solo se pueden confirmar las citas pendientes.");
        }
        cita.setEstado(EstadoCita.CONFIRMADA);
        repositorio.actualizar(cita);
        anotar(cita, "Asistencia confirmada por el paciente");
    }

    /**
     * Guarda la calificacion que el paciente le da al medico despues de la
     * consulta. Solo se puede calificar una vez.
     */
    public void calificar(Cita cita, int estrellas, String comentario) throws ValidacionException {
        if (cita.getEstado() != EstadoCita.ATENDIDA) {
            throw new ValidacionException("Solo puedes calificar una cita que ya fue atendida.");
        }
        if (cita.estaCalificada()) {
            throw new ValidacionException("Ya calificaste esta cita.");
        }
        if (estrellas < 1 || estrellas > 5) {
            throw new ValidacionException("Selecciona de 1 a 5 estrellas.");
        }
        cita.setCalificacion(estrellas);
        cita.setComentario(Validaciones.estaVacio(comentario) ? null : comentario.trim());
        repositorio.actualizar(cita);
        anotar(cita, "El paciente califico la consulta con " + estrellas
                + (estrellas == 1 ? " estrella" : " estrellas"));
    }

    // --- Validaciones internas ---------------------------------------------

    private void validarSeleccion(Doctor doctor, LocalDate fecha, LocalTime hora) throws ValidacionException {
        if (doctor == null) {
            throw new ValidacionException("Primero elige un medico.");
        }
        if (fecha == null || hora == null) {
            throw new ValidacionException("Elige la fecha y la hora de la cita.");
        }
        if (!doctor.atiende(fecha.getDayOfWeek())) {
            throw new ValidacionException(doctor.getNombre() + " no atiende ese dia. Atiende: "
                    + doctor.getAgenda().resumenDias() + ".");
        }
        LocalDateTime cuando = LocalDateTime.of(fecha, hora);
        if (cuando.isBefore(LocalDateTime.now())) {
            throw new ValidacionException("No puedes agendar una cita en el pasado ("
                    + Formatos.fechaYHora(fecha, hora) + ").");
        }
        if (cuando.isBefore(LocalDateTime.now().plus(ANTICIPACION_MINIMA))) {
            throw new ValidacionException("Necesitas agendar con al menos "
                    + ANTICIPACION_MINIMA.toHours() + " hora de anticipacion.");
        }
    }

    private void validarCupo(Usuario paciente, Doctor doctor, LocalDate fecha, LocalTime hora,
                             String folioIgnorado) throws ValidacionException {
        if (repositorio.horarioOcupado(doctor, fecha, hora, folioIgnorado)) {
            throw new ValidacionException("Ese horario acaba de ocuparse. Elige otro.");
        }
        if (repositorio.pacienteOcupado(paciente, fecha, hora, folioIgnorado)) {
            throw new ValidacionException("Ya tienes otra cita a esa misma hora.");
        }
    }

    private void anotar(Cita cita, String descripcion) {
        repositorio.registrarMovimiento(cita.getFolio(), descripcion);
    }
}
