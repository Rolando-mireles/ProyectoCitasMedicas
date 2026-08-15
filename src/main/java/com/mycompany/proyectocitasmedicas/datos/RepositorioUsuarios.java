package com.mycompany.proyectocitasmedicas.datos;

import com.mycompany.proyectocitasmedicas.modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Pacientes guardados en la tabla {@code usuarios}.
 */
public class RepositorioUsuarios {

    private final ConexionBD bd;

    public RepositorioUsuarios(ConexionBD bd) {
        this.bd = bd;
    }

    /** Inserta el paciente o actualiza sus datos si el correo ya existe. */
    public void guardar(Usuario usuario) {
        String sql = """
                INSERT INTO usuarios (correo, nombre, apellidos, telefono, contrasena)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT(correo) DO UPDATE SET
                    nombre = excluded.nombre,
                    apellidos = excluded.apellidos,
                    telefono = excluded.telefono,
                    contrasena = excluded.contrasena""";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, clave(usuario.getCorreo()));
            ps.setString(2, usuario.getNombre());
            ps.setString(3, usuario.getApellidos());
            ps.setString(4, usuario.getTelefono());
            ps.setString(5, usuario.getContrasena());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo guardar el usuario " + usuario.getCorreo(), e);
        }
    }

    public Optional<Usuario> buscarPorCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT correo, nombre, apellidos, telefono, contrasena FROM usuarios WHERE correo = ?";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, clave(correo));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(construir(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo buscar el usuario " + correo, e);
        }
    }

    public boolean existe(String correo) {
        return buscarPorCorreo(correo).isPresent();
    }

    private Usuario construir(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getString("nombre"),
                rs.getString("apellidos"),
                rs.getString("correo"),
                rs.getString("telefono"),
                rs.getString("contrasena"));
    }

    private String clave(String correo) {
        return correo.trim().toLowerCase();
    }

    private Connection conexion() {
        return bd.getConexion();
    }
}
