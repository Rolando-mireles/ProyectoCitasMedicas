package com.mycompany.proyectocitasmedicas.pruebas;

import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.modelo.Doctor;
import com.mycompany.proyectocitasmedicas.modelo.EstadoCita;
import com.mycompany.proyectocitasmedicas.modelo.Notificacion;
import com.mycompany.proyectocitasmedicas.modelo.TipoConsulta;
import com.mycompany.proyectocitasmedicas.servicio.ValidacionException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Modulo 3 del plan de pruebas: agendamiento de citas y notificaciones.
 * Casos CasoAge1 a CasoAge3.
 */
@DisplayName("Modulo 3 - Agendamiento de citas")
class Modulo3AgendamientoTest extends BaseDePruebas {

    /** Medico de medicina general: atiende de lunes a sabado, con agenda amplia. */
    private Doctor medicoConAgendaAmplia() {
        return repoDoctores.buscarPorId("D05").orElseThrow();
    }

    @Test
    @DisplayName("CasoAge1 - Agendar en horario disponible genera cita Pendiente y notifica")
    void casoAge1_agendarEnHorarioDisponible() throws Exception {
        Doctor doctor = medicoConAgendaAmplia();
        LocalDate dia = citas.primerDiaConCupo(doctor, lidia).orElseThrow();
        LocalTime hora = citas.horariosDisponibles(doctor, lidia, dia, null).get(0);

        Cita cita = citas.agendar(lidia, doctor, dia, hora, TipoConsulta.PRIMERA_VEZ,
                "Lidia Hernandez", "Dolor de garganta desde hace tres dias", "9611234567");

        assertAll("la solicitud queda registrada correctamente",
                () -> assertEquals(EstadoCita.PENDIENTE, cita.getEstado(),
                        "el estado inicial debe ser Pendiente"),
                () -> assertTrue(cita.getFolio().startsWith("CITA-"), "debe generar folio"),
                () -> assertEquals(dia, cita.getFecha()),
                () -> assertEquals(hora, cita.getHora()),
                () -> assertEquals(doctor.getId(), cita.getDoctor().getId()));

        // Se emite la notificacion correspondiente al paciente.
        int nuevos = notificaciones.generar(lidia, citas.listarPorPaciente(lidia),
                expediente.obtenerPreferencias(lidia));
        assertTrue(nuevos > 0, "agendar debe producir al menos un aviso");
        assertTrue(notificaciones.listar(lidia).stream()
                        .anyMatch(n -> n.getTipo() == Notificacion.Tipo.POR_CONFIRMAR
                                && cita.getFolio().equals(n.getFolioCita())),
                "debe avisar que la cita esta pendiente de confirmar");

        // Y la cita sobrevive al cierre de la aplicacion.
        reiniciarAplicacion();
        assertTrue(repoCitas.buscarPorFolio(cita.getFolio()).isPresent(),
                "la cita debe quedar guardada");
    }

    @Test
    @DisplayName("CasoAge2 - Un horario ya reservado se bloquea y se ofrecen alternativas")
    void casoAge2_horarioNoDisponible() throws Exception {
        Doctor doctor = medicoConAgendaAmplia();
        LocalDate dia = citas.primerDiaConCupo(doctor, lidia).orElseThrow();
        List<LocalTime> antes = citas.horariosDisponibles(doctor, lidia, dia, null);
        LocalTime horaTomada = antes.get(0);

        citas.agendar(lidia, doctor, dia, horaTomada, TipoConsulta.PRIMERA_VEZ,
                "Lidia Hernandez", "Consulta de control general", "9611234567");

        // Para otro paciente ese horario ya no aparece disponible.
        List<LocalTime> paraSaid = citas.horariosDisponibles(doctor, said, dia, null);
        assertAll("el horario queda bloqueado pero quedan alternativas",
                () -> assertFalse(paraSaid.contains(horaTomada),
                        "la hora reservada no debe ofrecerse"),
                () -> assertFalse(paraSaid.isEmpty(),
                        "deben mostrarse horarios alternativos del mismo dia"),
                () -> assertEquals(antes.size() - 1, paraSaid.size(),
                        "solo debe desaparecer la hora reservada"));

        // Y si aun asi se intenta agendar en esa hora, el sistema lo impide.
        ValidacionException error = assertThrows(ValidacionException.class,
                () -> citas.agendar(said, doctor, dia, horaTomada, TipoConsulta.PRIMERA_VEZ,
                        "Said Morales", "Revision general de rutina", "9617654321"));
        assertTrue(error.getMessage().toLowerCase().contains("ocup"),
                "mensaje inesperado: " + error.getMessage());
    }

    @Test
    @DisplayName("CasoAge3 - Aprobar o rechazar la solicitud actualiza el estado y notifica")
    void casoAge3_aprobarORechazarSolicitud() throws Exception {
        Doctor doctor = medicoConAgendaAmplia();
        LocalDate dia = citas.primerDiaConCupo(doctor, lidia).orElseThrow();
        List<LocalTime> horas = citas.horariosDisponibles(doctor, lidia, dia, null);

        Cita aprobada = citas.agendar(lidia, doctor, dia, horas.get(0), TipoConsulta.PRIMERA_VEZ,
                "Lidia Hernandez", "Chequeo anual de rutina", "9611234567");
        Cita rechazada = citas.agendar(said, doctor, dia, horas.get(1), TipoConsulta.SEGUIMIENTO,
                "Said Morales", "Seguimiento de tratamiento", "9617654321");

        // Aprobar la solicitud.
        citas.confirmar(aprobada);
        assertEquals(EstadoCita.CONFIRMADA, aprobada.getEstado(), "aprobar debe confirmar la cita");

        // Rechazar la solicitud.
        citas.cancelar(rechazada, "Sin disponibilidad del medico");
        notificaciones.avisarCancelacion(said, rechazada);
        assertEquals(EstadoCita.CANCELADA, rechazada.getEstado(), "rechazar debe cancelar la cita");

        assertAll("ambos cambios quedan registrados y se avisa al paciente",
                () -> assertTrue(notificaciones.listar(said).stream()
                                .anyMatch(n -> n.getTipo() == Notificacion.Tipo.CANCELACION),
                        "el paciente debe recibir el aviso de cancelacion"),
                () -> assertFalse(citas.historialDeCambios(aprobada).isEmpty(),
                        "la aprobacion debe quedar en la bitacora"),
                () -> assertFalse(citas.historialDeCambios(rechazada).isEmpty(),
                        "el rechazo debe quedar en la bitacora"));

        // Los estados persisten tras reiniciar.
        reiniciarAplicacion();
        assertAll("los estados quedaron guardados",
                () -> assertEquals(EstadoCita.CONFIRMADA,
                        repoCitas.buscarPorFolio(aprobada.getFolio()).orElseThrow().getEstado()),
                () -> assertEquals(EstadoCita.CANCELADA,
                        repoCitas.buscarPorFolio(rechazada.getFolio()).orElseThrow().getEstado()));
    }
}
