package com.mycompany.proyectocitasmedicas.pruebas;

import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.modelo.Doctor;
import com.mycompany.proyectocitasmedicas.modelo.EstadoCita;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Modulo 4 del plan de pruebas: gestion de citas ya creadas.
 * Casos CasoGes1 a CasoGes3.
 */
@DisplayName("Modulo 4 - Gestion de citas")
class Modulo4GestionCitasTest extends BaseDePruebas {

    @Test
    @DisplayName("CasoGes1 - Consultar mis citas muestra activas, pasadas y su estado")
    void casoGes1_consultarMisCitas() {
        List<Cita> todas = citas.listarPorPaciente(lidia);
        List<Cita> proximas = citas.listarProximas(lidia);
        List<Cita> historial = citas.listarHistorial(lidia);

        assertAll("la lista separa correctamente activas de pasadas",
                () -> assertEquals(4, todas.size(), "el paciente de prueba tiene 4 citas"),
                () -> assertEquals(2, proximas.size(), "2 citas por venir"),
                () -> assertEquals(2, historial.size(), "2 citas ya cerradas"),
                () -> assertTrue(proximas.stream().allMatch(c -> c.getEstado().esActiva()),
                        "las proximas deben estar activas"),
                () -> assertTrue(historial.stream().allMatch(c -> c.getEstado().esCerrada()),
                        "el historial solo trae citas cerradas"));

        // Cada cita expone su estado actual y su costo.
        for (Cita cita : todas) {
            assertAll("la cita " + cita.getFolio() + " esta completa",
                    () -> assertFalse(cita.getEstado().getEtiqueta().isBlank()),
                    () -> assertFalse(cita.getEstado().getDescripcion().isBlank()),
                    () -> assertTrue(cita.getCosto() > 0));
        }

        // Las proximas vienen ordenadas de la mas cercana a la mas lejana.
        assertTrue(proximas.get(0).getFechaHora().isBefore(proximas.get(1).getFechaHora()),
                "las citas proximas deben venir ordenadas");
    }

    @Test
    @DisplayName("CasoGes2 - Reagendar cambia fecha u hora y vuelve a dejarla Pendiente")
    void casoGes2_reagendarCita() throws Exception {
        Cita cita = citas.listarProximas(lidia).stream()
                .filter(c -> c.getEstado() == EstadoCita.CONFIRMADA)
                .findFirst().orElseThrow();

        LocalDate fechaOriginal = cita.getFecha();
        LocalTime horaOriginal = cita.getHora();
        Doctor doctor = cita.getDoctor();

        // Se busca otro hueco libre del mismo medico.
        LocalDate nuevaFecha = fechaOriginal.plusDays(7);
        while (citas.horariosDisponibles(doctor, lidia, nuevaFecha, cita.getFolio()).isEmpty()) {
            nuevaFecha = nuevaFecha.plusDays(1);
        }
        LocalTime nuevaHora = citas.horariosDisponibles(doctor, lidia, nuevaFecha, cita.getFolio()).get(0);

        citas.reagendar(cita, nuevaFecha, nuevaHora);

        LocalDate fechaFinal = nuevaFecha;
        assertAll("la cita se movio y quedo esperando confirmacion",
                () -> assertEquals(fechaFinal, cita.getFecha()),
                () -> assertEquals(nuevaHora, cita.getHora()),
                () -> assertNotEquals(fechaOriginal, cita.getFecha()),
                () -> assertEquals(EstadoCita.PENDIENTE, cita.getEstado(),
                        "reagendar devuelve la cita a Pendiente para que la confirmen"),
                () -> assertTrue(citas.historialDeCambios(cita).stream()
                                .anyMatch(m -> m.getDescripcion().toLowerCase().contains("reagend")),
                        "el cambio debe quedar en la bitacora"));

        // El horario anterior vuelve a quedar libre.
        assertTrue(citas.horariosDisponibles(doctor, said, fechaOriginal, null).contains(horaOriginal),
                "la hora que se dejo libre debe volver a ofrecerse");

        reiniciarAplicacion();
        Cita releida = repoCitas.buscarPorFolio(cita.getFolio()).orElseThrow();
        assertEquals(fechaFinal, releida.getFecha(), "el cambio debe persistir");
    }

    @Test
    @DisplayName("CasoGes3 - Cancelar cambia el estado y libera el horario")
    void casoGes3_cancelarCita() throws Exception {
        Cita cita = citas.listarProximas(lidia).get(0);
        LocalDate fecha = cita.getFecha();
        LocalTime hora = cita.getHora();
        Doctor doctor = cita.getDoctor();

        assertFalse(citas.horariosDisponibles(doctor, said, fecha, null).contains(hora),
                "antes de cancelar, el horario esta ocupado");

        citas.cancelar(cita, null);

        assertAll("la cita queda cancelada y el hueco se libera",
                () -> assertEquals(EstadoCita.CANCELADA, cita.getEstado()),
                () -> assertTrue(citas.horariosDisponibles(doctor, said, fecha, null).contains(hora),
                        "el horario debe volver a estar disponible"),
                () -> assertFalse(citas.listarProximas(lidia).contains(cita),
                        "ya no debe contar como cita proxima"),
                () -> assertTrue(citas.listarHistorial(lidia).stream()
                                .anyMatch(c -> c.getFolio().equals(cita.getFolio())),
                        "debe pasar al historial"));

        // Una cita cancelada ya no se puede volver a cancelar ni reagendar.
        assertAll("una cita cerrada ya no se modifica",
                () -> org.junit.jupiter.api.Assertions.assertThrows(
                        com.mycompany.proyectocitasmedicas.servicio.ValidacionException.class,
                        () -> citas.cancelar(cita, null)),
                () -> org.junit.jupiter.api.Assertions.assertThrows(
                        com.mycompany.proyectocitasmedicas.servicio.ValidacionException.class,
                        () -> citas.reagendar(cita, fecha.plusDays(3), hora)));

        reiniciarAplicacion();
        assertEquals(EstadoCita.CANCELADA,
                repoCitas.buscarPorFolio(cita.getFolio()).orElseThrow().getEstado(),
                "la cancelacion debe persistir");
    }
}
