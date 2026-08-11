package com.mycompany.proyectocitasmedicas.datos;

import com.mycompany.proyectocitasmedicas.modelo.Usuario;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Almacen de pacientes en memoria. Sustituible por una base de datos sin tocar
 * los servicios ni los controladores.
 */
public class RepositorioUsuarios {

    /** Clave: correo en minusculas. */
    private final Map<String, Usuario> usuarios = new LinkedHashMap<>();

    public RepositorioUsuarios() {
        cargarDatosDePrueba();
    }

    private void cargarDatosDePrueba() {
        guardar(new Usuario("Lidia", "Hernandez", "lidia@gmail.com", "9611234567", "123456"));
        guardar(new Usuario("Said", "Morales", "said@gmail.com", "9617654321", "123456"));
    }

    public void guardar(Usuario usuario) {
        usuarios.put(clave(usuario.getCorreo()), usuario);
    }

    public Optional<Usuario> buscarPorCorreo(String correo) {
        if (correo == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(usuarios.get(clave(correo)));
    }

    public boolean existe(String correo) {
        return buscarPorCorreo(correo).isPresent();
    }

    private String clave(String correo) {
        return correo.trim().toLowerCase();
    }
}
