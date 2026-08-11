package com.mycompany.proyectocitasmedicas.modelo;

/**
 * Paciente registrado en el sistema.
 */
public class Usuario {

    private final String correo;
    private String nombre;
    private String apellidos;
    private String telefono;
    private String contrasena;

    public Usuario(String nombre, String apellidos, String correo, String telefono, String contrasena) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.correo = correo;
        this.telefono = telefono;
        this.contrasena = contrasena;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getCorreo() {
        return correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getNombreCompleto() {
        return (nombre + " " + apellidos).trim();
    }

    /** Iniciales para el avatar circular, por ejemplo "ML". */
    public String getIniciales() {
        StringBuilder sb = new StringBuilder();
        if (nombre != null && !nombre.isBlank()) {
            sb.append(Character.toUpperCase(nombre.charAt(0)));
        }
        if (apellidos != null && !apellidos.isBlank()) {
            sb.append(Character.toUpperCase(apellidos.charAt(0)));
        }
        return sb.length() == 0 ? "?" : sb.toString();
    }

    @Override
    public String toString() {
        return getNombreCompleto();
    }
}
