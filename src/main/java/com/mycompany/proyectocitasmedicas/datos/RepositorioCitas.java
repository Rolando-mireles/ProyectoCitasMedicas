package com.mycompany.proyectocitasmedicas.datos;

import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.modelo.Doctor;
import com.mycompany.proyectocitasmedicas.modelo.EstadoCita;
import com.mycompany.proyectocitasmedicas.modelo.MovimientoCita;
import com.mycompany.proyectocitasmedicas.modelo.TipoConsulta;
import com.mycompany.proyectocitasmedicas.modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;

/**
 * Citas y su bitacora. Las fechas se almacenan como texto ISO
 * ({@code yyyy-MM-dd} y {@code HH:mm}) porque SQLite no tiene tipo fecha y asi
 * el orden alfabetico coincide con el cronologico.
 */
public class RepositorioCitas {

    private static final String SELECT_BASE = """
            SELECT c.folio, c.doctor_id, c.fecha, c.hora, c.tipo_consulta, c.motivo,
                   c.telefono_contacto, c.estado, c.creada_en, c.notas_medico,
                   c.calificacion, c.comentario,
                   u.correo, u.nombre, u.apellidos, u.telefono, u.contrasena
            FROM citas c
            JOIN usuarios u ON u.correo = c.paciente_correo""";

    private final ConexionBD bd;
    private final RepositorioDoctores repositorioDoctores;

    public RepositorioCitas(ConexionBD bd, RepositorioDoctores repositorioDoctores) {
        this.bd = bd;
        this.repositorioDoctores = repositorioDoctores;
    }

    /**
     * Folios con formato CITA-0001. El relleno con ceros hace que el orden
     * alfabetico sea tambien el numerico, asi que basta con leer el ultimo.
     */
    public String siguienteFolio() {
        String sql = "SELECT folio FROM citas ORDER BY folio DESC LIMIT 1";
        try (PreparedStatement ps = conexion().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int ultimo = 0;
            if (rs.next()) {
                String folio = rs.getString(1);
                int guion = folio.lastIndexOf('-');
                if (guion >= 0) {
                    ultimo = Integer.parseInt(folio.substring(guion + 1));
                }
            }
            return String.format("CITA-%04d", ultimo + 1);
        } catch (SQLException | NumberFormatException e) {
            throw new AccesoDatosException("No se pudo generar el folio de la cita", e);
        }
    }

    public void guardar(Cita cita) {
        String sql = """
                INSERT INTO citas (folio, paciente_correo, doctor_id, fecha, hora, tipo_consulta,
                                   motivo, telefono_contacto, estado, creada_en, notas_medico,
                                   calificacion, comentario)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, cita.getFolio());
            ps.setString(2, cita.getPaciente().getCorreo().toLowerCase());
            ps.setString(3, cita.getDoctor().getId());
            ps.setString(4, cita.getFecha().toString());
            ps.setString(5, cita.getHora().toString());
            ps.setString(6, cita.getTipo().name());
            ps.setString(7, cita.getMotivo());
            ps.setString(8, cita.getTelefonoContacto());
            ps.setString(9, cita.getEstado().name());
            ps.setString(10, cita.getCreadaEn().toString());
            ps.setString(11, cita.getNotasMedico());
            ponerCalificacion(ps, 12, cita.getCalificacion());
            ps.setString(13, cita.getComentario());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo guardar la cita " + cita.getFolio(), e);
        }
    }

    /** Vuelca a la base los campos que pueden cambiar despues de crear la cita. */
    public void actualizar(Cita cita) {
        String sql = """
                UPDATE citas
                SET fecha = ?, hora = ?, tipo_consulta = ?, motivo = ?, telefono_contacto = ?,
                    estado = ?, notas_medico = ?, calificacion = ?, comentario = ?
                WHERE folio = ?""";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, cita.getFecha().toString());
            ps.setString(2, cita.getHora().toString());
            ps.setString(3, cita.getTipo().name());
            ps.setString(4, cita.getMotivo());
            ps.setString(5, cita.getTelefonoContacto());
            ps.setString(6, cita.getEstado().name());
            ps.setString(7, cita.getNotasMedico());
            ponerCalificacion(ps, 8, cita.getCalificacion());
            ps.setString(9, cita.getComentario());
            ps.setString(10, cita.getFolio());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo actualizar la cita " + cita.getFolio(), e);
        }
    }

    private void ponerCalificacion(PreparedStatement ps, int indice, Integer calificacion) throws SQLException {
        if (calificacion == null) {
            ps.setNull(indice, Types.INTEGER);
        } else {
            ps.setInt(indice, calificacion);
        }
    }

    public Optional<Cita> buscarPorFolio(String folio) {
        List<Cita> encontradas = consultar(SELECT_BASE + " WHERE c.folio = ?", folio);
        return encontradas.isEmpty() ? Optional.empty() : Optional.of(encontradas.get(0));
    }

    /** Citas de un paciente, de la mas proxima a la mas lejana. */
    public List<Cita> listarPorPaciente(Usuario paciente) {
        return consultar(SELECT_BASE + " WHERE c.paciente_correo = ? ORDER BY c.fecha, c.hora",
                paciente.getCorreo().toLowerCase());
    }

    /**
     * Consultas ya calificadas de un medico, de la mas reciente hacia atras.
     * Son las opiniones que se muestran en su ficha.
     *
     * @param maximo cuantas devolver como mucho
     */
    public List<Cita> listarCalificadasDe(Doctor doctor, int maximo) {
        String sql = SELECT_BASE
                + " WHERE c.doctor_id = ? AND c.calificacion IS NOT NULL"
                + " ORDER BY c.fecha DESC, c.hora DESC"
                + " LIMIT " + Math.max(0, maximo);
        return consultar(sql, doctor.getId());
    }

    /**
     * Indica si el medico ya tiene una cita activa en ese horario.
     *
     * @param folioIgnorado folio que no cuenta como conflicto, para poder
     *                      reagendar una cita sobre si misma
     */
    public boolean horarioOcupado(Doctor doctor, LocalDate fecha, LocalTime hora, String folioIgnorado) {
        String sql = """
                SELECT COUNT(*) FROM citas
                WHERE doctor_id = ? AND fecha = ? AND hora = ?
                  AND estado IN (%s)
                  AND folio <> COALESCE(?, '')""".formatted(marcadoresDeEstadosActivos());
        return contar(sql, ps -> {
            int indice = 1;
            ps.setString(indice++, doctor.getId());
            ps.setString(indice++, fecha.toString());
            ps.setString(indice++, hora.toString());
            indice = ponerEstadosActivos(ps, indice);
            ps.setString(indice, folioIgnorado);
        }) > 0;
    }

    /**
     * Indica si el paciente ya tiene otra cita activa a esa misma hora, sin
     * importar con que medico. Evita que se comprometa dos veces.
     */
    public boolean pacienteOcupado(Usuario paciente, LocalDate fecha, LocalTime hora, String folioIgnorado) {
        String sql = """
                SELECT COUNT(*) FROM citas
                WHERE paciente_correo = ? AND fecha = ? AND hora = ?
                  AND estado IN (%s)
                  AND folio <> COALESCE(?, '')""".formatted(marcadoresDeEstadosActivos());
        return contar(sql, ps -> {
            int indice = 1;
            ps.setString(indice++, paciente.getCorreo().toLowerCase());
            ps.setString(indice++, fecha.toString());
            ps.setString(indice++, hora.toString());
            indice = ponerEstadosActivos(ps, indice);
            ps.setString(indice, folioIgnorado);
        }) > 0;
    }

    /**
     * Pasa a ATENDIDA las citas activas cuya fecha y hora ya quedaron atras.
     *
     * @return cuantas citas cambiaron de estado
     */
    public int cerrarCitasVencidas(Usuario paciente) {
        LocalDateTime ahora = LocalDateTime.now();
        String sql = """
                UPDATE citas
                SET estado = 'ATENDIDA'
                WHERE paciente_correo = ?
                  AND estado IN (%s)
                  AND (fecha < ? OR (fecha = ? AND hora <= ?))""".formatted(marcadoresDeEstadosActivos());

        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            int indice = 1;
            ps.setString(indice++, paciente.getCorreo().toLowerCase());
            indice = ponerEstadosActivos(ps, indice);
            ps.setString(indice++, ahora.toLocalDate().toString());
            ps.setString(indice++, ahora.toLocalDate().toString());
            ps.setString(indice, ahora.toLocalTime().toString());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron cerrar las citas vencidas", e);
        }
    }

    // --- Bitacora ----------------------------------------------------------

    public void registrarMovimiento(String folio, String descripcion) {
        String sql = "INSERT INTO movimientos_cita (folio_cita, momento, descripcion) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, folio);
            ps.setString(2, LocalDateTime.now().toString());
            ps.setString(3, descripcion);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo registrar el movimiento de " + folio, e);
        }
    }

    /** Bitacora de una cita, del movimiento mas reciente al mas antiguo. */
    public List<MovimientoCita> listarMovimientos(String folio) {
        String sql = """
                SELECT folio_cita, momento, descripcion FROM movimientos_cita
                WHERE folio_cita = ? ORDER BY momento DESC, id DESC""";
        List<MovimientoCita> movimientos = new ArrayList<>();
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, folio);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    movimientos.add(new MovimientoCita(
                            rs.getString("folio_cita"),
                            LocalDateTime.parse(rs.getString("momento")),
                            rs.getString("descripcion")));
                }
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo consultar la bitacora de " + folio, e);
        }
        return movimientos;
    }

    // --- Apoyo -------------------------------------------------------------

    /** Genera tantos "?" como estados activos tenga el enum, sin repetirlos a mano. */
    private String marcadoresDeEstadosActivos() {
        StringJoiner marcadores = new StringJoiner(", ");
        for (EstadoCita estado : EstadoCita.values()) {
            if (estado.esActiva()) {
                marcadores.add("?");
            }
        }
        return marcadores.toString();
    }

    private int ponerEstadosActivos(PreparedStatement ps, int desde) throws SQLException {
        int indice = desde;
        for (EstadoCita estado : EstadoCita.values()) {
            if (estado.esActiva()) {
                ps.setString(indice++, estado.name());
            }
        }
        return indice;
    }

    private int contar(String sql, ParametrosSql parametros) {
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            parametros.aplicar(ps);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo revisar la agenda", e);
        }
    }

    private List<Cita> consultar(String sql, String parametro) {
        // El catalogo de medicos es chico: se carga una vez y se reusa para
        // todas las filas en lugar de consultar por cada cita.
        Map<String, Doctor> doctores = indiceDeDoctores();
        List<Cita> citas = new ArrayList<>();

        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    citas.add(construir(rs, doctores));
                }
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron consultar las citas", e);
        }
        return citas;
    }

    private Cita construir(ResultSet rs, Map<String, Doctor> doctores) throws SQLException {
        Usuario paciente = new Usuario(
                rs.getString("nombre"),
                rs.getString("apellidos"),
                rs.getString("correo"),
                rs.getString("telefono"),
                rs.getString("contrasena"));

        String doctorId = rs.getString("doctor_id");
        Doctor doctor = doctores.get(doctorId);
        if (doctor == null) {
            throw new AccesoDatosException("La cita " + rs.getString("folio")
                    + " apunta al medico inexistente " + doctorId, null);
        }

        Cita cita = new Cita(
                rs.getString("folio"),
                paciente,
                doctor,
                LocalDate.parse(rs.getString("fecha")),
                LocalTime.parse(rs.getString("hora")),
                TipoConsulta.valueOf(rs.getString("tipo_consulta")),
                rs.getString("motivo"),
                rs.getString("telefono_contacto"),
                EstadoCita.valueOf(rs.getString("estado")),
                LocalDateTime.parse(rs.getString("creada_en")));

        cita.setNotasMedico(rs.getString("notas_medico"));
        int calificacion = rs.getInt("calificacion");
        cita.setCalificacion(rs.wasNull() ? null : calificacion);
        cita.setComentario(rs.getString("comentario"));
        return cita;
    }

    private Map<String, Doctor> indiceDeDoctores() {
        Map<String, Doctor> indice = new HashMap<>();
        for (Doctor doctor : repositorioDoctores.listarTodos()) {
            indice.put(doctor.getId(), doctor);
        }
        return indice;
    }

    private Connection conexion() {
        return bd.getConexion();
    }

    /** Permite pasar el llenado de parametros como lambda a {@link #contar}. */
    @FunctionalInterface
    private interface ParametrosSql {
        void aplicar(PreparedStatement ps) throws SQLException;
    }
}
