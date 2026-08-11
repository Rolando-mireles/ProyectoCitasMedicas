package com.mycompany.proyectocitasmedicas.util;

import java.util.regex.Pattern;

/**
 * Reglas de validacion de los formularios. Se mantienen aqui para que login,
 * registro y confirmacion de cita usen exactamente los mismos criterios.
 */
public final class Validaciones {

    private static final Pattern CORREO = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@(gmail\\.com|outlook\\.com|hotmail\\.com|yahoo\\.com|upv\\.edu\\.mx|.*\\.edu\\.mx)$");

    private static final Pattern TELEFONO = Pattern.compile("^\\d{10}$");

    public static final int LARGO_MINIMO_CONTRASENA = 6;

    private Validaciones() {
    }

    public static boolean estaVacio(String texto) {
        return texto == null || texto.isBlank();
    }

    public static boolean esCorreoValido(String correo) {
        return correo != null && CORREO.matcher(correo.trim()).matches();
    }

    public static boolean esTelefonoValido(String telefono) {
        return telefono != null && TELEFONO.matcher(telefono.trim()).matches();
    }

    public static boolean esContrasenaValida(String contrasena) {
        return contrasena != null && contrasena.length() >= LARGO_MINIMO_CONTRASENA;
    }
}
