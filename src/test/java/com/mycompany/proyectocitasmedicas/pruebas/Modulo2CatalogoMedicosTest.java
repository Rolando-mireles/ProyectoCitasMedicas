package com.mycompany.proyectocitasmedicas.pruebas;

import com.mycompany.proyectocitasmedicas.modelo.Doctor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.PreparedStatement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Modulo 2 del plan de pruebas: busqueda y catalogo de medicos.
 * Casos CasoBus1 a CasoBus4.
 */
@DisplayName("Modulo 2 - Busqueda y catalogo de medicos")
class Modulo2CatalogoMedicosTest extends BaseDePruebas {

    @Test
    @DisplayName("CasoBus1 - Despliega el listado completo de medicos")
    void casoBus1_busquedaGeneral() {
        List<Doctor> todos = repoDoctores.listarTodos();

        assertAll("el catalogo completo esta disponible",
                () -> assertEquals(8, todos.size(), "el cuadro basico tiene 8 medicos"),
                () -> assertTrue(todos.stream().allMatch(d -> d.getNombre() != null
                                && d.getEspecialidad() != null && d.getConsultorio() != null),
                        "cada medico debe traer nombre, especialidad y consultorio"),
                () -> assertTrue(todos.stream().allMatch(d -> d.getCostoConsulta() > 0),
                        "cada medico debe traer su tarifa"));
    }

    @Test
    @DisplayName("CasoBus2 - Filtra el listado por especialidad")
    void casoBus2_filtroPorEspecialidad() {
        List<Doctor> cardiologos = repoDoctores.buscar(null, "Cardiologia");
        List<Doctor> pediatras = repoDoctores.buscar(null, "Pediatria");

        assertAll("solo aparecen los medicos de la especialidad elegida",
                () -> assertFalse(cardiologos.isEmpty(), "debe haber cardiologos"),
                () -> assertTrue(cardiologos.stream()
                                .allMatch(d -> d.getEspecialidad().equals("Cardiologia")),
                        "no debe colarse otra especialidad"),
                () -> assertFalse(pediatras.isEmpty(), "debe haber pediatras"),
                () -> assertTrue(pediatras.stream()
                                .allMatch(d -> d.getEspecialidad().equals("Pediatria"))),
                () -> assertTrue(cardiologos.size() + pediatras.size() < repoDoctores.listarTodos().size(),
                        "el filtro debe reducir el listado"));

        // El buscador por texto tambien acota el resultado.
        List<Doctor> porNombre = repoDoctores.buscar("ramirez", null);
        assertEquals(1, porNombre.size(), "buscar por apellido debe dar un solo medico");
    }

    @Test
    @DisplayName("CasoBus3 - El perfil del medico trae su informacion profesional y horarios")
    void casoBus3_perfilDelMedico() {
        Doctor cardiologo = repoDoctores.buscarPorId("D03").orElseThrow();

        assertAll("la ficha esta completa",
                () -> assertNotNull(cardiologo.getCedula(), "debe traer cedula profesional"),
                () -> assertTrue(cardiologo.getAniosExperiencia() > 0, "debe traer experiencia"),
                () -> assertNotNull(cardiologo.getBiografia(), "debe traer semblanza"),
                () -> assertTrue(cardiologo.getCostoConsulta() > 0, "debe traer tarifa"),
                () -> assertFalse(cardiologo.getDiasQueAtiende().isEmpty(),
                        "debe indicar que dias atiende"),
                () -> assertFalse(cardiologo.getAgenda().resumenDias().isBlank(),
                        "debe poder resumir sus dias"));

        // Los horarios corresponden a los dias que efectivamente atiende.
        for (java.time.DayOfWeek dia : cardiologo.getDiasQueAtiende()) {
            assertFalse(cardiologo.horariosDe(dia).isEmpty(),
                    "el dia " + dia + " debe traer horarios");
        }
        assertTrue(cardiologo.horariosDe(java.time.DayOfWeek.SUNDAY).isEmpty(),
                "no debe haber horarios en un dia que no atiende");
    }

    @Test
    @DisplayName("CasoBus4 - Una actualizacion del catalogo se refleja en las busquedas")
    void casoBus4_actualizacionDelCatalogo() throws Exception {
        Doctor antes = repoDoctores.buscarPorId("D04").orElseThrow();
        double tarifaAnterior = antes.getCostoConsulta();

        // Se actualiza el catalogo (en la aplicacion esto lo hace la siembra de
        // ConexionBD; aqui se simula el alta o cambio hecho por administracion).
        String sql = "UPDATE doctores SET consultorio = ?, costo_consulta = ? WHERE id = ?";
        try (PreparedStatement ps = bd.getConexion().prepareStatement(sql)) {
            ps.setString(1, "Consultorio C4, 30, piso 3");
            ps.setDouble(2, tarifaAnterior + 100);
            ps.setString(3, "D04");
            ps.executeUpdate();
        }

        Doctor despues = repoDoctores.buscarPorId("D04").orElseThrow();
        assertAll("el cambio se ve en la ficha y en las busquedas del paciente",
                () -> assertEquals("Consultorio C4, 30, piso 3", despues.getConsultorio()),
                () -> assertEquals(tarifaAnterior + 100, despues.getCostoConsulta(), 0.001),
                () -> assertFalse(repoDoctores.buscar("C4, 30", null).isEmpty(),
                        "buscar por el consultorio nuevo debe encontrarlo"));

        // Y sobrevive al reinicio de la aplicacion.
        reiniciarAplicacion();
        assertEquals("Consultorio C4, 30, piso 3",
                repoDoctores.buscarPorId("D04").orElseThrow().getConsultorio());
    }
}
