package com.mycompany.proyectocitasmedicas.datos;

import com.mycompany.proyectocitasmedicas.modelo.FichaMedica;
import com.mycompany.proyectocitasmedicas.modelo.Preferencias;
import com.mycompany.proyectocitasmedicas.modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Ficha clinica y preferencias del paciente. Van juntas porque ambas son
 * "los ajustes de mi cuenta": una fila por usuario que se crea al vuelo la
 * primera vez que se consulta.
 */
public class RepositorioExpediente {

    private final ConexionBD bd;

    public RepositorioExpediente(ConexionBD bd) {
        this.bd = bd;
    }

    // --- Ficha medica ------------------------------------------------------

    /** Devuelve la ficha del paciente, o una vacia si aun no la ha llenado. */
    public FichaMedica obtenerFicha(Usuario paciente) {
        String sql = """
                SELECT tipo_sangre, alergias, padecimientos, medicamentos,
                       contacto_nombre, contacto_telefono
                FROM ficha_medica WHERE correo_paciente = ?""";
        FichaMedica ficha = new FichaMedica(clave(paciente));

        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, clave(paciente));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ficha.setTipoSangre(rs.getString("tipo_sangre"));
                    ficha.setAlergias(rs.getString("alergias"));
                    ficha.setPadecimientos(rs.getString("padecimientos"));
                    ficha.setMedicamentos(rs.getString("medicamentos"));
                    ficha.setContactoNombre(rs.getString("contacto_nombre"));
                    ficha.setContactoTelefono(rs.getString("contacto_telefono"));
                }
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo consultar la ficha medica", e);
        }
        return ficha;
    }

    public void guardarFicha(FichaMedica ficha) {
        String sql = """
                INSERT INTO ficha_medica (correo_paciente, tipo_sangre, alergias, padecimientos,
                                          medicamentos, contacto_nombre, contacto_telefono)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(correo_paciente) DO UPDATE SET
                    tipo_sangre = excluded.tipo_sangre,
                    alergias = excluded.alergias,
                    padecimientos = excluded.padecimientos,
                    medicamentos = excluded.medicamentos,
                    contacto_nombre = excluded.contacto_nombre,
                    contacto_telefono = excluded.contacto_telefono""";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, ficha.getCorreoPaciente());
            ps.setString(2, ficha.getTipoSangre());
            ps.setString(3, ficha.getAlergias());
            ps.setString(4, ficha.getPadecimientos());
            ps.setString(5, ficha.getMedicamentos());
            ps.setString(6, ficha.getContactoNombre());
            ps.setString(7, ficha.getContactoTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo guardar la ficha medica", e);
        }
    }

    // --- Preferencias ------------------------------------------------------

    /** Devuelve las preferencias del paciente, o las de fabrica si no tiene. */
    public Preferencias obtenerPreferencias(Usuario paciente) {
        String sql = """
                SELECT recordatorios, horas_anticipacion, avisar_por_confirmar, avisar_por_calificar
                FROM preferencias WHERE correo_paciente = ?""";
        Preferencias preferencias = new Preferencias(clave(paciente));

        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, clave(paciente));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    preferencias.setRecordatoriosActivos(rs.getInt("recordatorios") == 1);
                    preferencias.setHorasAnticipacion(rs.getInt("horas_anticipacion"));
                    preferencias.setAvisarPorConfirmar(rs.getInt("avisar_por_confirmar") == 1);
                    preferencias.setAvisarPorCalificar(rs.getInt("avisar_por_calificar") == 1);
                }
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron consultar las preferencias", e);
        }
        return preferencias;
    }

    public void guardarPreferencias(Preferencias preferencias) {
        String sql = """
                INSERT INTO preferencias (correo_paciente, recordatorios, horas_anticipacion,
                                          avisar_por_confirmar, avisar_por_calificar)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT(correo_paciente) DO UPDATE SET
                    recordatorios = excluded.recordatorios,
                    horas_anticipacion = excluded.horas_anticipacion,
                    avisar_por_confirmar = excluded.avisar_por_confirmar,
                    avisar_por_calificar = excluded.avisar_por_calificar""";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, preferencias.getCorreoPaciente());
            ps.setInt(2, preferencias.isRecordatoriosActivos() ? 1 : 0);
            ps.setInt(3, preferencias.getHorasAnticipacion());
            ps.setInt(4, preferencias.isAvisarPorConfirmar() ? 1 : 0);
            ps.setInt(5, preferencias.isAvisarPorCalificar() ? 1 : 0);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron guardar las preferencias", e);
        }
    }

    private String clave(Usuario paciente) {
        return paciente.getCorreo().toLowerCase();
    }

    private Connection conexion() {
        return bd.getConexion();
    }
}
