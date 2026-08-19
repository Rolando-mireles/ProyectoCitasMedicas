package com.mycompany.proyectocitasmedicas.pruebas;

import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.modelo.EstadoCita;
import com.mycompany.proyectocitasmedicas.modelo.FichaMedica;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Modulo 5 del plan de pruebas: perfil del paciente e historial clinico.
 * Casos CasoHist1 a CasoHist3.
 */
@DisplayName("Modulo 5 - Perfil e historial clinico")
class Modulo5PerfilHistorialTest extends BaseDePruebas {

    @Test
    @DisplayName("CasoHist1 - El perfil despliega datos del paciente y resumen de citas")
    void casoHist1_consultarPerfil() throws Exception {
        List<Cita> todas = citas.listarPorPaciente(lidia);
        long atendidas = todas.stream().filter(c -> c.getEstado() == EstadoCita.ATENDIDA).count();

        assertAll("los datos personales estan completos",
                () -> assertEquals("Lidia Hernandez", lidia.getNombreCompleto()),
                () -> assertEquals(CORREO_LIDIA, lidia.getCorreo()),
                () -> assertEquals("9611234567", lidia.getTelefono()),
                () -> assertEquals("LH", lidia.getIniciales(), "las iniciales alimentan el avatar"));

        assertAll("el resumen de actividad cuadra",
                () -> assertEquals(4, todas.size(), "total de citas"),
                () -> assertEquals(2, atendidas, "citas atendidas"),
                () -> assertEquals(2, citas.listarProximas(lidia).size(), "citas proximas"));

        // La ficha medica forma parte del perfil y se puede completar.
        FichaMedica ficha = expediente.obtenerFicha(lidia);
        assertEquals(0, ficha.camposLlenos(), "arranca vacia");

        ficha.setTipoSangre("O+");
        ficha.setAlergias("Penicilina");
        ficha.setContactoNombre("Rosa Diaz");
        ficha.setContactoTelefono("9611110000");
        expediente.guardarFicha(ficha);

        assertEquals(4, expediente.obtenerFicha(lidia).camposLlenos(),
                "debe reflejar los apartados capturados");
    }

    @Test
    @DisplayName("CasoHist2 - El diagnostico queda vinculado a la cita y al historial")
    void casoHist2_registrarDiagnostico() {
        Cita consulta = citas.listarHistorial(lidia).stream()
                .filter(c -> c.getEstado() == EstadoCita.ATENDIDA)
                .findFirst().orElseThrow();

        String diagnostico = "Faringitis viral. Se indica reposo por 48 horas y liquidos abundantes.";
        consulta.setNotasMedico(diagnostico);
        repoCitas.actualizar(consulta);
        repoCitas.registrarMovimiento(consulta.getFolio(), "El medico registro el diagnostico");

        // El vinculo es permanente: sobrevive al cierre de la aplicacion.
        reiniciarAplicacion();
        Cita releida = repoCitas.buscarPorFolio(consulta.getFolio()).orElseThrow();

        assertAll("el diagnostico queda ligado a esa cita",
                () -> assertEquals(diagnostico, releida.getNotasMedico()),
                () -> assertEquals(consulta.getFolio(), releida.getFolio()),
                () -> assertEquals(consulta.getDoctor().getId(), releida.getDoctor().getId()),
                () -> assertTrue(citas.historialDeCambios(releida).stream()
                                .anyMatch(m -> m.getDescripcion().contains("diagnostico")),
                        "el registro debe quedar en la bitacora de la cita"));

        // Y aparece dentro del historial del paciente, no suelto.
        assertTrue(citas.listarHistorial(lidia).stream()
                        .anyMatch(c -> c.getFolio().equals(consulta.getFolio())
                                && diagnostico.equals(c.getNotasMedico())),
                "el historial debe traer la cita con su diagnostico");
    }

    @Test
    @DisplayName("CasoHist3 - El historial completo lista las atenciones con sus diagnosticos")
    void casoHist3_consultarHistorialCompleto() throws Exception {
        List<Cita> historial = citas.listarHistorial(lidia);

        assertAll("el historial trae el detalle de cada atencion",
                () -> assertFalse(historial.isEmpty(), "debe haber consultas pasadas"),
                () -> assertTrue(historial.stream().allMatch(c -> c.getEstado().esCerrada())),
                () -> assertTrue(historial.stream().anyMatch(c -> c.getNotasMedico() != null),
                        "al menos una consulta debe traer diagnostico"),
                () -> assertTrue(historial.stream().allMatch(c -> c.getDoctor() != null
                                && c.getFecha() != null && c.getMotivo() != null),
                        "cada entrada trae medico, fecha y motivo"));

        // Viene de la mas reciente a la mas antigua.
        for (int i = 1; i < historial.size(); i++) {
            assertTrue(historial.get(i - 1).getFechaHora().isAfter(historial.get(i).getFechaHora()),
                    "el historial debe ir de lo mas reciente a lo mas antiguo");
        }

        // Una consulta atendida se puede calificar, y eso queda en el historial.
        Cita sinCalificar = historial.stream().filter(c -> !c.estaCalificada()).findFirst().orElseThrow();
        citas.calificar(sinCalificar, 5, "Excelente atencion");

        assertAll("la calificacion queda ligada a la consulta",
                () -> assertEquals(5, sinCalificar.getCalificacion()),
                () -> assertNotNull(sinCalificar.getComentario()),
                () -> assertTrue(citas.opinionesDe(sinCalificar.getDoctor(), 5).stream()
                                .anyMatch(c -> c.getFolio().equals(sinCalificar.getFolio())),
                        "la opinion debe aparecer en la ficha del medico"));

        // El buscador del historial encuentra por medico o por motivo.
        String apellido = sinCalificar.getDoctor().getNombre();
        assertFalse(citas.buscar(lidia, apellido).isEmpty(),
                "buscar por el nombre del medico debe encontrar su consulta");
    }
}
