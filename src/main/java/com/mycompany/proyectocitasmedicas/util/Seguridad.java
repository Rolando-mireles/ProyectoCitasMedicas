package com.mycompany.proyectocitasmedicas.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

/**
 * Derivacion y verificacion de contrasenas con PBKDF2.
 *
 * <p>Nunca se guarda la contrasena; se guarda el resultado de derivarla junto
 * con la sal y el numero de iteraciones, en el formato
 * {@code pbkdf2$iteraciones$sal$hash}. Incluir los parametros permite subir las
 * iteraciones mas adelante sin invalidar las cuentas existentes.</p>
 */
public final class Seguridad {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final String PREFIJO = "pbkdf2";
    private static final String SEPARADOR = "$";
    private static final int ITERACIONES = 120_000;
    private static final int BYTES_SAL = 16;
    private static final int BITS_CLAVE = 256;

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private Seguridad() {
    }

    /** Deriva la contrasena y devuelve la cadena lista para guardar. */
    public static String derivar(String contrasena) {
        byte[] sal = new byte[BYTES_SAL];
        ALEATORIO.nextBytes(sal);
        byte[] hash = calcular(contrasena, sal, ITERACIONES);

        return PREFIJO + SEPARADOR + ITERACIONES
                + SEPARADOR + Base64.getEncoder().encodeToString(sal)
                + SEPARADOR + Base64.getEncoder().encodeToString(hash);
    }

    /**
     * Compara una contrasena escrita contra lo guardado.
     *
     * <p>Acepta tambien valores en texto plano para no dejar fuera a las
     * cuentas creadas antes de que existiera el hasheo; esas se vuelven a
     * guardar hasheadas al primer inicio de sesion correcto.</p>
     */
    public static boolean coincide(String contrasena, String guardado) {
        if (contrasena == null || guardado == null) {
            return false;
        }
        if (!estaHasheada(guardado)) {
            return guardado.equals(contrasena);
        }

        String[] partes = guardado.split("\\" + SEPARADOR);
        if (partes.length != 4) {
            return false;
        }
        try {
            int iteraciones = Integer.parseInt(partes[1]);
            byte[] sal = Base64.getDecoder().decode(partes[2]);
            byte[] esperado = Base64.getDecoder().decode(partes[3]);
            return sonIguales(calcular(contrasena, sal, iteraciones), esperado);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static boolean estaHasheada(String guardado) {
        return guardado != null && guardado.startsWith(PREFIJO + SEPARADOR);
    }

    private static byte[] calcular(String contrasena, byte[] sal, int iteraciones) {
        PBEKeySpec spec = new PBEKeySpec(contrasena.toCharArray(), sal, iteraciones, BITS_CLAVE);
        try {
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("No se pudo derivar la contrasena", e);
        } finally {
            spec.clearPassword();
        }
    }

    /** Comparacion de tiempo constante: no se corta en el primer byte distinto. */
    private static boolean sonIguales(byte[] a, byte[] b) {
        if (a.length != b.length) {
            return false;
        }
        int diferencia = 0;
        for (int i = 0; i < a.length; i++) {
            diferencia |= a[i] ^ b[i];
        }
        return diferencia == 0;
    }
}
