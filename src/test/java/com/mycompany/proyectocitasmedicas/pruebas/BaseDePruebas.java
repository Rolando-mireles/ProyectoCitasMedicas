package com.mycompany.proyectocitasmedicas.pruebas;

import com.mycompany.proyectocitasmedicas.datos.ConexionBD;
import com.mycompany.proyectocitasmedicas.datos.RepositorioCitas;
import com.mycompany.proyectocitasmedicas.datos.RepositorioDoctores;
import com.mycompany.proyectocitasmedicas.datos.RepositorioExpediente;
import com.mycompany.proyectocitasmedicas.datos.RepositorioNotificaciones;
import com.mycompany.proyectocitasmedicas.datos.RepositorioUsuarios;
import com.mycompany.proyectocitasmedicas.modelo.Usuario;
import com.mycompany.proyectocitasmedicas.servicio.ServicioAutenticacion;
import com.mycompany.proyectocitasmedicas.servicio.ServicioCitas;
import com.mycompany.proyectocitasmedicas.servicio.ServicioExpediente;
import com.mycompany.proyectocitasmedicas.servicio.ServicioNotificaciones;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

/**
 * Cimiento comun de la matriz de pruebas.
 *
 * <p>Cada prueba arranca con su propio archivo SQLite en una carpeta temporal,
 * asi que ninguna depende del orden ni ensucia a las demas. No se usa el
 * localizador {@code Servicios} a proposito: al ser un singleton, compartiria
 * la misma base entre todas las pruebas.</p>
 */
public abstract class BaseDePruebas {

    /** Contrasena con la que quedan sembradas las cuentas de prueba. */
    protected static final String CLAVE_DEMO = "medicita1";
    protected static final String CORREO_LIDIA = "lidia@gmail.com";
    protected static final String CORREO_SAID = "said@gmail.com";

    @TempDir
    Path carpetaTemporal;

    private Path archivo;

    protected ConexionBD bd;
    protected RepositorioUsuarios repoUsuarios;
    protected RepositorioDoctores repoDoctores;
    protected RepositorioCitas repoCitas;

    protected ServicioAutenticacion autenticacion;
    protected ServicioCitas citas;
    protected ServicioExpediente expediente;
    protected ServicioNotificaciones notificaciones;

    /** Paciente de prueba con citas ya sembradas. */
    protected Usuario lidia;
    /** Segundo paciente, para los casos donde compiten por un mismo horario. */
    protected Usuario said;

    @BeforeEach
    void prepararBaseDeDatos() {
        archivo = carpetaTemporal.resolve("pruebas.db");
        abrir();
        lidia = repoUsuarios.buscarPorCorreo(CORREO_LIDIA).orElseThrow();
        said = repoUsuarios.buscarPorCorreo(CORREO_SAID).orElseThrow();
    }

    @AfterEach
    void cerrarBaseDeDatos() {
        if (bd != null) {
            bd.cerrar();
        }
    }

    private void abrir() {
        bd = new ConexionBD(archivo);
        repoUsuarios = new RepositorioUsuarios(bd);
        repoDoctores = new RepositorioDoctores(bd);
        repoCitas = new RepositorioCitas(bd, repoDoctores);

        autenticacion = new ServicioAutenticacion(repoUsuarios);
        this.citas = new ServicioCitas(repoCitas);
        expediente = new ServicioExpediente(new RepositorioExpediente(bd));
        notificaciones = new ServicioNotificaciones(new RepositorioNotificaciones(bd));
    }

    /**
     * Cierra y vuelve a abrir el mismo archivo, simulando que el usuario cerro
     * la aplicacion y la abrio de nuevo. Sirve para comprobar persistencia.
     */
    protected void reiniciarAplicacion() {
        bd.cerrar();
        abrir();
        lidia = repoUsuarios.buscarPorCorreo(CORREO_LIDIA).orElseThrow();
        said = repoUsuarios.buscarPorCorreo(CORREO_SAID).orElseThrow();
    }
}
