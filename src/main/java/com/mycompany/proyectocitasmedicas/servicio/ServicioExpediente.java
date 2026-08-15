package com.mycompany.proyectocitasmedicas.servicio;

import com.mycompany.proyectocitasmedicas.datos.RepositorioExpediente;
import com.mycompany.proyectocitasmedicas.modelo.FichaMedica;
import com.mycompany.proyectocitasmedicas.modelo.Preferencias;
import com.mycompany.proyectocitasmedicas.modelo.Usuario;
import com.mycompany.proyectocitasmedicas.util.Validaciones;

/**
 * Ficha clinica y preferencias de aviso del paciente.
 */
public class ServicioExpediente {

    private static final int LARGO_MAXIMO_TEXTO = 300;

    private final RepositorioExpediente repositorio;

    public ServicioExpediente(RepositorioExpediente repositorio) {
        this.repositorio = repositorio;
    }

    public FichaMedica obtenerFicha(Usuario paciente) {
        return repositorio.obtenerFicha(paciente);
    }

    /**
     * Guarda la ficha clinica. Todos los campos son opcionales: el paciente
     * puede llenarla poco a poco.
     *
     * @throws ValidacionException si el telefono de emergencia no es valido o
     *                             algun texto se pasa de largo
     */
    public void guardarFicha(FichaMedica ficha) throws ValidacionException {
        String telefono = ficha.getContactoTelefono();
        if (!Validaciones.estaVacio(telefono) && !Validaciones.esTelefonoValido(telefono)) {
            throw new ValidacionException("El telefono de emergencia debe tener 10 digitos.");
        }
        if (!Validaciones.estaVacio(ficha.getContactoNombre())
                && Validaciones.estaVacio(ficha.getContactoTelefono())) {
            throw new ValidacionException("Falta el telefono de tu contacto de emergencia.");
        }
        if (Validaciones.estaVacio(ficha.getContactoNombre())
                && !Validaciones.estaVacio(ficha.getContactoTelefono())) {
            throw new ValidacionException("Falta el nombre de tu contacto de emergencia.");
        }
        validarLargo(ficha.getAlergias(), "las alergias");
        validarLargo(ficha.getPadecimientos(), "los padecimientos");
        validarLargo(ficha.getMedicamentos(), "los medicamentos");

        repositorio.guardarFicha(ficha);
    }

    private void validarLargo(String texto, String campo) throws ValidacionException {
        if (texto != null && texto.length() > LARGO_MAXIMO_TEXTO) {
            throw new ValidacionException("La descripcion de " + campo + " es demasiado larga (maximo "
                    + LARGO_MAXIMO_TEXTO + " caracteres).");
        }
    }

    public Preferencias obtenerPreferencias(Usuario paciente) {
        return repositorio.obtenerPreferencias(paciente);
    }

    public void guardarPreferencias(Preferencias preferencias) {
        repositorio.guardarPreferencias(preferencias);
    }
}
