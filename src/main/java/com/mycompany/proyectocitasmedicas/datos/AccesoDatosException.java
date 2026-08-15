package com.mycompany.proyectocitasmedicas.datos;

/**
 * Falla al hablar con la base de datos. Es no verificada a proposito: un error
 * de SQL no es algo que el usuario pueda corregir llenando otro formulario, asi
 * que no ensucia la firma de los servicios.
 */
public class AccesoDatosException extends RuntimeException {

    public AccesoDatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
