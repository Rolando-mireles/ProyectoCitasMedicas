package com.mycompany.proyectocitasmedicas.servicio;

import com.mycompany.proyectocitasmedicas.datos.RepositorioCitas;
import com.mycompany.proyectocitasmedicas.datos.RepositorioDoctores;
import com.mycompany.proyectocitasmedicas.datos.RepositorioUsuarios;

/**
 * Punto unico donde se arman los repositorios y los servicios. Los
 * controladores piden aqui lo que necesitan en lugar de construirlo ellos.
 */
public final class Servicios {

    private static Servicios instancia;

    private final RepositorioUsuarios repositorioUsuarios;
    private final RepositorioDoctores repositorioDoctores;
    private final RepositorioCitas repositorioCitas;

    private final ServicioAutenticacion autenticacion;
    private final ServicioCitas citas;

    private Servicios() {
        this.repositorioUsuarios = new RepositorioUsuarios();
        this.repositorioDoctores = new RepositorioDoctores();
        this.repositorioCitas = new RepositorioCitas();

        this.autenticacion = new ServicioAutenticacion(repositorioUsuarios);
        this.citas = new ServicioCitas(repositorioCitas);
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

    public RepositorioDoctores doctores() {
        return repositorioDoctores;
    }

    public RepositorioUsuarios usuarios() {
        return repositorioUsuarios;
    }
}
