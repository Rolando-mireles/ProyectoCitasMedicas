package com.mycompany.proyectocitasmedicas.util;

import java.util.regex.Pattern;

/**
 * Reglas de validacion de los formularios. Se mantienen aqui para que login,
 * registro, edicion de perfil y confirmacion de cita usen exactamente los
 * mismos criterios.
 */
public final class Validaciones {

    private static final Pattern CORREO = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@(gmail\\.com|outlook\\.com|hotmail\\.com|yahoo\\.com|upv\\.edu\\.mx|.*\\.edu\\.mx)$");

    private static final Pattern TELEFONO = Pattern.compile("^\\d{10}$");

    /** Letras (con acentos y ñ), espacios, apostrofos y guiones. */
    private static final Pattern NOMBRE = Pattern.compile("^[\\p{L}][\\p{L} '\\-]{0,49}$");

    private static final Pattern TIENE_LETRA = Pattern.compile(".*\\p{L}.*");
    private static final Pattern TIENE_DIGITO = Pattern.compile(".*\\d.*");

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

    public static boolean esNombreValido(String nombre) {
        return nombre != null && NOMBRE.matcher(nombre.trim()).matches();
    }

    /** Minimo de caracteres y al menos una letra y un numero. */
    public static boolean esContrasenaValida(String contrasena) {
        return contrasena != null
                && contrasena.length() >= LARGO_MINIMO_CONTRASENA
                && TIENE_LETRA.matcher(contrasena).matches()
                && TIENE_DIGITO.matcher(contrasena).matches();
    }

    /**
     * Que tan fuerte es la contrasena, de 0 a 4, para pintar el medidor del
     * formulario de registro.
     */
    public static int fuerzaContrasena(String contrasena) {
        if (contrasena == null || contrasena.isEmpty()) {
            return 0;
        }
        int puntos = 0;
        if (contrasena.length() >= LARGO_MINIMO_CONTRASENA) {
            puntos++;
        }
        if (contrasena.length() >= 10) {
            puntos++;
        }
        if (TIENE_LETRA.matcher(contrasena).matches() && TIENE_DIGITO.matcher(contrasena).matches()) {
            puntos++;
        }
        if (contrasena.matches(".*[^\\p{L}\\d].*")) {
            puntos++;
        }
        return puntos;
    }
}
