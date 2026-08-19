package com.mycompany.proyectocitasmedicas.pruebas;

import com.mycompany.proyectocitasmedicas.modelo.Usuario;
import com.mycompany.proyectocitasmedicas.servicio.ValidacionException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Modulo 1 del plan de pruebas: autenticacion y registro de pacientes.
 * Casos CasoAut1 a CasoAut5.
 */
@DisplayName("Modulo 1 - Autenticacion y registro de pacientes")
class Modulo1AutenticacionTest extends BaseDePruebas {

    @Test
    @DisplayName("CasoAut1 - Inicio de sesion exitoso con credenciales validas")
    void casoAut1_inicioDeSesionExitoso() throws Exception {
        Usuario autenticado = autenticacion.iniciarSesion(CORREO_LIDIA, CLAVE_DEMO);

        assertAll("el paciente queda identificado y puede pasar a la vista principal",
                () -> assertNotNull(autenticado, "debe devolver el paciente"),
                () -> assertEquals(CORREO_LIDIA, autenticado.getCorreo()),
                () -> assertEquals("Lidia Hernandez", autenticado.getNombreCompleto()));
    }

    @Test
    @DisplayName("CasoAut2 - Rechaza correos con formato o dominio invalido")
    void casoAut2_correoConFormatoInvalido() {
        String[] correosInvalidos = {
                "ejemplo@com",          // dominio incompleto
                "sinarroba.com",        // sin @
                "usuario@dominio.xyz",  // dominio no permitido
                "@gmail.com"            // sin parte local
        };

        for (String correo : correosInvalidos) {
            ValidacionException error = assertThrows(ValidacionException.class,
                    () -> autenticacion.iniciarSesion(correo, CLAVE_DEMO),
                    "debio rechazar el correo: " + correo);
            assertTrue(error.getMessage().toLowerCase().contains("correo"),
                    "el mensaje debe hablar del correo, pero fue: " + error.getMessage());
        }
    }

    @Test
    @DisplayName("CasoAut3 - Rechaza campos obligatorios vacios")
    void casoAut3_camposObligatoriosVacios() {
        ValidacionException sinNada = assertThrows(ValidacionException.class,
                () -> autenticacion.iniciarSesion("", ""));
        ValidacionException sinClave = assertThrows(ValidacionException.class,
                () -> autenticacion.iniciarSesion(CORREO_LIDIA, "   "));

        assertAll("ambos casos piden completar los datos",
                () -> assertTrue(sinNada.getMessage().toLowerCase().contains("completa"),
                        "mensaje inesperado: " + sinNada.getMessage()),
                () -> assertTrue(sinClave.getMessage().toLowerCase().contains("completa"),
                        "mensaje inesperado: " + sinClave.getMessage()));
    }

    @Test
    @DisplayName("CasoAut4 - Registro de paciente nuevo exitoso")
    void casoAut4_registroDePacienteNuevo() throws Exception {
        Usuario nuevo = autenticacion.registrar("Ana", "Ruiz", "ana.ruiz@gmail.com",
                "9611112222", "clave123", "clave123");

        assertAll("la cuenta queda creada y permite iniciar sesion",
                () -> assertEquals("Ana Ruiz", nuevo.getNombreCompleto()),
                () -> assertTrue(repoUsuarios.existe("ana.ruiz@gmail.com"),
                        "el paciente debe quedar guardado"),
                () -> assertNotNull(autenticacion.iniciarSesion("ana.ruiz@gmail.com", "clave123")));

        // La contrasena nunca se guarda tal cual.
        Usuario guardado = repoUsuarios.buscarPorCorreo("ana.ruiz@gmail.com").orElseThrow();
        assertFalse(guardado.getContrasena().contains("clave123"),
                "la contrasena debe quedar derivada, no en texto plano");
    }

    @Test
    @DisplayName("CasoAut5 - Impide registrar un correo duplicado")
    void casoAut5_correoDuplicado() throws Exception {
        autenticacion.registrar("Ana", "Ruiz", "ana.ruiz@gmail.com",
                "9611112222", "clave123", "clave123");

        ValidacionException error = assertThrows(ValidacionException.class,
                () -> autenticacion.registrar("Otra", "Persona", "ana.ruiz@gmail.com",
                        "9613334444", "otra123", "otra123"));

        assertTrue(error.getMessage().toLowerCase().contains("ya existe"),
                "mensaje inesperado: " + error.getMessage());
    }
}
