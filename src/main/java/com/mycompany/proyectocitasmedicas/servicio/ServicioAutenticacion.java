package com.mycompany.proyectocitasmedicas.servicio;

import com.mycompany.proyectocitasmedicas.datos.RepositorioUsuarios;
import com.mycompany.proyectocitasmedicas.modelo.Usuario;
import com.mycompany.proyectocitasmedicas.util.Seguridad;
import com.mycompany.proyectocitasmedicas.util.Validaciones;

import java.util.Optional;

/**
 * Registro, inicio de sesion y mantenimiento de la cuenta del paciente.
 *
 * <p>Las contrasenas nunca se guardan tal cual: se derivan con PBKDF2. Ver
 * {@link Seguridad}.</p>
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
        if (encontrado.isEmpty() || !Seguridad.coincide(contrasena, encontrado.get().getContrasena())) {
            throw new ValidacionException("Correo o contrasena incorrectos.");
        }

        Usuario usuario = encontrado.get();
        // Cuentas creadas antes de que existiera el hasheo: se actualizan al
        // vuelo la primera vez que entran con la contrasena correcta.
        if (!Seguridad.estaHasheada(usuario.getContrasena())) {
            usuario.setContrasena(Seguridad.derivar(contrasena));
            repositorio.guardar(usuario);
        }
        return usuario;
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
        if (!Validaciones.esNombreValido(nombre) || !Validaciones.esNombreValido(apellidos)) {
            throw new ValidacionException("El nombre y los apellidos solo pueden llevar letras.");
        }
        if (!Validaciones.esCorreoValido(correo)) {
            throw new ValidacionException("Ingresa un correo valido (gmail, outlook, hotmail, yahoo o institucional).");
        }
        if (!Validaciones.esTelefonoValido(telefono)) {
            throw new ValidacionException("El telefono debe tener 10 digitos, sin espacios.");
        }
        validarContrasenaNueva(contrasena, confirmacion);
        if (repositorio.existe(correo)) {
            throw new ValidacionException("Ya existe una cuenta con ese correo.");
        }

        Usuario usuario = new Usuario(nombre.trim(), apellidos.trim(), correo.trim().toLowerCase(),
                telefono.trim(), Seguridad.derivar(contrasena));
        repositorio.guardar(usuario);
        return usuario;
    }

    /**
     * Actualiza los datos personales del paciente que inicio sesion.
     *
     * @throws ValidacionException si algun dato es invalido
     */
    public void actualizarDatos(Usuario usuario, String nombre, String apellidos, String telefono)
            throws ValidacionException {
        if (Validaciones.estaVacio(nombre) || Validaciones.estaVacio(apellidos)
                || Validaciones.estaVacio(telefono)) {
            throw new ValidacionException("El nombre, los apellidos y el telefono son obligatorios.");
        }
        if (!Validaciones.esNombreValido(nombre) || !Validaciones.esNombreValido(apellidos)) {
            throw new ValidacionException("El nombre y los apellidos solo pueden llevar letras.");
        }
        if (!Validaciones.esTelefonoValido(telefono)) {
            throw new ValidacionException("El telefono debe tener 10 digitos, sin espacios.");
        }

        usuario.setNombre(nombre.trim());
        usuario.setApellidos(apellidos.trim());
        usuario.setTelefono(telefono.trim());
        repositorio.guardar(usuario);
    }

    /**
     * Cambia la contrasena verificando primero la actual.
     *
     * @throws ValidacionException si la actual no coincide o la nueva no cumple
     */
    public void cambiarContrasena(Usuario usuario, String actual, String nueva, String confirmacion)
            throws ValidacionException {
        if (Validaciones.estaVacio(actual)) {
            throw new ValidacionException("Escribe tu contrasena actual.");
        }
        if (!Seguridad.coincide(actual, usuario.getContrasena())) {
            throw new ValidacionException("Tu contrasena actual no es correcta.");
        }
        validarContrasenaNueva(nueva, confirmacion);
        if (Seguridad.coincide(nueva, usuario.getContrasena())) {
            throw new ValidacionException("La contrasena nueva debe ser distinta de la actual.");
        }

        usuario.setContrasena(Seguridad.derivar(nueva));
        repositorio.guardar(usuario);
    }

    /**
     * Restablece la contrasena de quien no la recuerda, verificando su
     * identidad con el telefono que registro.
     *
     * <p>En un sistema real esto se haria con un enlace enviado al correo; como
     * el proyecto no tiene servidor de correo, se comprueba un dato que solo el
     * titular deberia conocer.</p>
     *
     * @throws ValidacionException si los datos no coinciden o la contrasena
     *                             nueva no cumple las reglas
     */
    public void restablecerContrasena(String correo, String telefono, String nueva,
                                      String confirmacion) throws ValidacionException {
        if (Validaciones.estaVacio(correo) || Validaciones.estaVacio(telefono)) {
            throw new ValidacionException("Escribe tu correo y el telefono con el que te registraste.");
        }
        if (!Validaciones.esCorreoValido(correo)) {
            throw new ValidacionException("Ingresa un correo valido.");
        }

        Optional<Usuario> encontrado = repositorio.buscarPorCorreo(correo);
        // El mismo mensaje para "no existe" y "no coincide": asi nadie puede
        // usar esta pantalla para averiguar que correos estan registrados.
        if (encontrado.isEmpty() || !encontrado.get().getTelefono().equals(telefono.trim())) {
            throw new ValidacionException("Los datos no coinciden con ninguna cuenta.");
        }

        validarContrasenaNueva(nueva, confirmacion);

        Usuario usuario = encontrado.get();
        usuario.setContrasena(Seguridad.derivar(nueva));
        repositorio.guardar(usuario);
    }

    private void validarContrasenaNueva(String contrasena, String confirmacion) throws ValidacionException {
        if (Validaciones.estaVacio(contrasena)) {
            throw new ValidacionException("Escribe una contrasena.");
        }
        if (!Validaciones.esContrasenaValida(contrasena)) {
            throw new ValidacionException(
                    "La contrasena debe tener al menos " + Validaciones.LARGO_MINIMO_CONTRASENA
                            + " caracteres e incluir una letra y un numero.");
        }
        if (!contrasena.equals(confirmacion)) {
            throw new ValidacionException("Las contrasenas no coinciden.");
        }
    }
}
