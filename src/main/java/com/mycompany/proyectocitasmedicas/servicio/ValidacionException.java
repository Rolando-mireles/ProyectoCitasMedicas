package com.mycompany.proyectocitasmedicas.servicio;

/**
 * Error de negocio que se puede mostrar tal cual al usuario. Los servicios la
 * lanzan y los controladores solo pintan el mensaje.
 */
public class ValidacionException extends Exception {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
