package com.mycompany.proyectocitasmedicas.servicio;

import com.mycompany.proyectocitasmedicas.datos.RepositorioUsuarios;
import com.mycompany.proyectocitasmedicas.modelo.Usuario;
import com.mycompany.proyectocitasmedicas.util.Validaciones;

import java.util.Optional;

/**
 * Registro e inicio de sesion de pacientes.
 */
public class ServicioAutenticacion {

    private final RepositorioUsuarios repositorio;

    public ServicioAutenticacion(RepositorioUsuarios repositorio) {
        this.repositorio = repositorio;
    }

    /**
     * Valida credenciales y devuelve el paciente.
     *
     * @throws ValidacionException si falta un campo, el correo no tiene formato
     *                             valido o las credenciales no coinciden
     */
    public Usuario iniciarSesion(String correo, String contrasena) throws ValidacionException {
        if (Validaciones.estaVacio(correo) || Validaciones.estaVacio(contrasena)) {
            throw new ValidacionException("Completa todos los campos requeridos.");
        }
        if (!Validaciones.esCorreoValido(correo)) {
            throw new ValidacionException("Ingresa un correo valido (gmail, outlook, hotmail, yahoo o institucional).");
        }
        Optional<Usuario> encontrado = repositorio.buscarPorCorreo(correo);
        if (encontrado.isEmpty() || !encontrado.get().getContrasena().equals(contrasena)) {
            throw new ValidacionException("Correo o contrasena incorrectos.");
        }
        return encontrado.get();
    }

    /**
     * Crea un paciente nuevo.
     *
     * @throws ValidacionException si algun dato es invalido o el correo ya existe
     */
    public Usuario registrar(String nombre, String apellidos, String correo, String telefono,
                             String contrasena, String confirmacion) throws ValidacionException {
        if (Validaciones.estaVacio(nombre) || Validaciones.estaVacio(apellidos)
                || Validaciones.estaVacio(correo) || Validaciones.estaVacio(telefono)
                || Validaciones.estaVacio(contrasena)) {
            throw new ValidacionException("Todos los campos son obligatorios.");
        }
        if (!Validaciones.esCorreoValido(correo)) {
            throw new ValidacionException("Ingresa un correo valido (gmail, outlook, hotmail, yahoo o institucional).");
        }
        if (!Validaciones.esTelefonoValido(telefono)) {
            throw new ValidacionException("El telefono debe tener 10 digitos, sin espacios.");
        }
        if (!Validaciones.esContrasenaValida(contrasena)) {
            throw new ValidacionException(
                    "La contrasena debe tener al menos " + Validaciones.LARGO_MINIMO_CONTRASENA + " caracteres.");
        }
        if (!contrasena.equals(confirmacion)) {
            throw new ValidacionException("Las contrasenas no coinciden.");
        }
        if (repositorio.existe(correo)) {
            throw new ValidacionException("Ya existe una cuenta con ese correo.");
        }

        Usuario usuario = new Usuario(nombre.trim(), apellidos.trim(), correo.trim().toLowerCase(),
                telefono.trim(), contrasena);
        repositorio.guardar(usuario);
        return usuario;
    }
}
