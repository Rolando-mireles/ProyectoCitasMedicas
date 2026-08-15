package com.mycompany.proyectocitasmedicas.datos;

import com.mycompany.proyectocitasmedicas.modelo.Notificacion;
import com.mycompany.proyectocitasmedicas.modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Centro de notificaciones del paciente.
 *
 * <p>Cada aviso lleva una {@code clave_unica} que lo identifica de forma
 * estable (por ejemplo "RECORDATORIO:CITA-0007"). Como la columna es UNIQUE,
 * insertar con {@code INSERT OR IGNORE} basta para que un mismo aviso no se
 * repita cada vez que el paciente entra.</p>
 */
public class RepositorioNotificaciones {

    private final ConexionBD bd;

    public RepositorioNotificaciones(ConexionBD bd) {
        this.bd = bd;
    }

    /**
     * Registra el aviso si no existia ya uno con la misma clave.
     *
     * @return true si realmente se inserto
     */
    public boolean crearSiEsNueva(Usuario paciente, Notificacion.Tipo tipo, String titulo,
                                  String mensaje, String folioCita, String claveUnica) {
        String sql = """
                INSERT OR IGNORE INTO notificaciones
                    (correo_paciente, tipo, titulo, mensaje, momento, folio_cita, leida, clave_unica)
                VALUES (?, ?, ?, ?, ?, ?, 0, ?)""";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, clave(paciente));
            ps.setString(2, tipo.name());
            ps.setString(3, titulo);
            ps.setString(4, mensaje);
            ps.setString(5, LocalDateTime.now().toString());
            ps.setString(6, folioCita);
            ps.setString(7, claveUnica);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo crear la notificacion", e);
        }
    }

    /** Avisos del paciente, del mas reciente al mas antiguo. */
    public List<Notificacion> listar(Usuario paciente) {
        String sql = """
                SELECT id, tipo, titulo, mensaje, momento, folio_cita, leida
                FROM notificaciones WHERE correo_paciente = ?
                ORDER BY leida ASC, momento DESC, id DESC""";
        List<Notificacion> avisos = new ArrayList<>();

        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, clave(paciente));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    avisos.add(new Notificacion(
                            rs.getLong("id"),
                            Notificacion.Tipo.valueOf(rs.getString("tipo")),
                            rs.getString("titulo"),
                            rs.getString("mensaje"),
                            LocalDateTime.parse(rs.getString("momento")),
                            rs.getString("folio_cita"),
                            rs.getInt("leida") == 1));
                }
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron consultar las notificaciones", e);
        }
        return avisos;
    }

    public int contarSinLeer(Usuario paciente) {
        String sql = "SELECT COUNT(*) FROM notificaciones WHERE correo_paciente = ? AND leida = 0";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, clave(paciente));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron contar las notificaciones", e);
        }
    }

    public void marcarLeida(long id) {
        ejecutar("UPDATE notificaciones SET leida = 1 WHERE id = ?", ps -> ps.setLong(1, id),
                "No se pudo marcar la notificacion como leida");
    }

    public void marcarTodasLeidas(Usuario paciente) {
        ejecutar("UPDATE notificaciones SET leida = 1 WHERE correo_paciente = ?",
                ps -> ps.setString(1, clave(paciente)),
                "No se pudieron marcar las notificaciones como leidas");
    }

    public void borrarTodas(Usuario paciente) {
        ejecutar("DELETE FROM notificaciones WHERE correo_paciente = ?",
                ps -> ps.setString(1, clave(paciente)),
                "No se pudieron borrar las notificaciones");
    }

    /**
     * Quita los avisos que dejaron de tener sentido, por ejemplo el recordatorio
     * de una cita que el paciente acabo de cancelar.
     */
    public void borrarPorClave(Usuario paciente, String claveUnica) {
        ejecutar("DELETE FROM notificaciones WHERE correo_paciente = ? AND clave_unica = ?",
                ps -> {
                    ps.setString(1, clave(paciente));
                    ps.setString(2, claveUnica);
                },
                "No se pudo borrar la notificacion");
    }

    private void ejecutar(String sql, ParametrosSql parametros, String mensajeError) {
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            parametros.aplicar(ps);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AccesoDatosException(mensajeError, e);
        }
    }

    private String clave(Usuario paciente) {
        return paciente.getCorreo().toLowerCase();
    }

    private Connection conexion() {
        return bd.getConexion();
    }

    @FunctionalInterface
    private interface ParametrosSql {
        void aplicar(PreparedStatement ps) throws SQLException;
    }
}
