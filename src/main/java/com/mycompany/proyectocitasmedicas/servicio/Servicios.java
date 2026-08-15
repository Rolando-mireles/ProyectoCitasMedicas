package com.mycompany.proyectocitasmedicas.servicio;

import com.mycompany.proyectocitasmedicas.datos.ConexionBD;
import com.mycompany.proyectocitasmedicas.datos.RepositorioCitas;
import com.mycompany.proyectocitasmedicas.datos.RepositorioDoctores;
import com.mycompany.proyectocitasmedicas.datos.RepositorioExpediente;
import com.mycompany.proyectocitasmedicas.datos.RepositorioNotificaciones;
import com.mycompany.proyectocitasmedicas.datos.RepositorioUsuarios;

/**
 * Punto unico donde se abre la base de datos y se arman los repositorios y los
 * servicios. Los controladores piden aqui lo que necesitan en lugar de
 * construirlo ellos.
 */
public final class Servicios {

    private static Servicios instancia;

    private final ConexionBD bd;

    private final RepositorioUsuarios repositorioUsuarios;
    private final RepositorioDoctores repositorioDoctores;
    private final RepositorioCitas repositorioCitas;
    private final RepositorioExpediente repositorioExpediente;
    private final RepositorioNotificaciones repositorioNotificaciones;

    private final ServicioAutenticacion autenticacion;
    private final ServicioCitas citas;
    private final ServicioExpediente expediente;
    private final ServicioNotificaciones notificaciones;

    private Servicios() {
        this.bd = new ConexionBD();

        this.repositorioUsuarios = new RepositorioUsuarios(bd);
        this.repositorioDoctores = new RepositorioDoctores(bd);
        this.repositorioCitas = new RepositorioCitas(bd, repositorioDoctores);
        this.repositorioExpediente = new RepositorioExpediente(bd);
        this.repositorioNotificaciones = new RepositorioNotificaciones(bd);

        this.autenticacion = new ServicioAutenticacion(repositorioUsuarios);
        this.citas = new ServicioCitas(repositorioCitas);
        this.expediente = new ServicioExpediente(repositorioExpediente);
        this.notificaciones = new ServicioNotificaciones(repositorioNotificaciones);
    }

    public static synchronized Servicios getInstancia() {
        if (instancia == null) {
            instancia = new Servicios();
        }
        return instancia;
    }

    public ServicioAutenticacion autenticacion() {
        return autenticacion;
    }

    public ServicioCitas citas() {
        return citas;
    }

    public ServicioExpediente expediente() {
        return expediente;
    }

    public ServicioNotificaciones notificaciones() {
        return notificaciones;
    }

    public RepositorioDoctores doctores() {
        return repositorioDoctores;
    }

    public RepositorioUsuarios usuarios() {
        return repositorioUsuarios;
    }

    /** Cierra la base de datos. Se llama al salir de la aplicacion. */
    public void cerrar() {
        bd.cerrar();
    }
}
