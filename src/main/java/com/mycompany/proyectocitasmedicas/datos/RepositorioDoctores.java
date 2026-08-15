package com.mycompany.proyectocitasmedicas.datos;

import com.mycompany.proyectocitasmedicas.modelo.Doctor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Catalogo de medicos, su agenda semanal y su calificacion promedio.
 */
public class RepositorioDoctores {

    /**
     * Trae al medico con sus horarios y, de paso, el promedio y el numero de
     * resenas calculados desde las citas ya calificadas.
     */
    private static final String SELECT_BASE = """
            SELECT d.id, d.nombre, d.especialidad, d.consultorio, d.cedula,
                   d.anios_experiencia, d.costo_consulta, d.biografia,
                   h.dia_semana, h.hora,
                   (SELECT AVG(c.calificacion) FROM citas c
                     WHERE c.doctor_id = d.id AND c.calificacion IS NOT NULL) AS promedio,
                   (SELECT COUNT(c.calificacion) FROM citas c
                     WHERE c.doctor_id = d.id AND c.calificacion IS NOT NULL) AS resenas
            FROM doctores d
            LEFT JOIN horarios_doctor h ON h.doctor_id = d.id""";

    private static final String ORDEN = " ORDER BY d.especialidad, d.nombre, h.dia_semana, h.hora";

    private final ConexionBD bd;

    public RepositorioDoctores(ConexionBD bd) {
        this.bd = bd;
    }

    public List<Doctor> listarTodos() {
        return consultar(SELECT_BASE + ORDEN);
    }

    public Optional<Doctor> buscarPorId(String id) {
        List<Doctor> encontrados = consultar(SELECT_BASE + " WHERE d.id = ?" + ORDEN, id);
        return encontrados.isEmpty() ? Optional.empty() : Optional.of(encontrados.get(0));
    }

    /**
     * Filtra por texto libre y, opcionalmente, por especialidad exacta.
     *
     * @param texto        nombre, especialidad o consultorio; puede ir vacio
     * @param especialidad especialidad exacta, o null para no filtrar por ella
     */
    public List<Doctor> buscar(String texto, String especialidad) {
        List<String> parametros = new ArrayList<>();
        StringBuilder sql = new StringBuilder(SELECT_BASE);
        StringBuilder condiciones = new StringBuilder();

        if (texto != null && !texto.isBlank()) {
            condiciones.append(" lower(d.nombre || ' ' || d.especialidad || ' ' || d.consultorio) LIKE ?");
            parametros.add("%" + texto.trim().toLowerCase() + "%");
        }
        if (especialidad != null && !especialidad.isBlank()) {
            if (condiciones.length() > 0) {
                condiciones.append(" AND");
            }
            condiciones.append(" d.especialidad = ?");
            parametros.add(especialidad);
        }
        if (condiciones.length() > 0) {
            sql.append(" WHERE").append(condiciones);
        }
        sql.append(ORDEN);

        return consultar(sql.toString(), parametros.toArray(new String[0]));
    }

    /** Especialidades distintas del catalogo, en orden alfabetico. */
    public List<String> listarEspecialidades() {
        List<String> especialidades = new ArrayList<>();
        String sql = "SELECT DISTINCT especialidad FROM doctores ORDER BY especialidad";
        try (PreparedStatement ps = conexion().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                especialidades.add(rs.getString(1));
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron consultar las especialidades", e);
        }
        return especialidades;
    }

    /**
     * Ejecuta la consulta y agrupa las filas del JOIN: cada medico aparece
     * repetido una vez por cada hora de cada dia que atiende.
     */
    private List<Doctor> consultar(String sql, String... parametros) {
        Map<String, DoctorEnConstruccion> porId = new LinkedHashMap<>();

        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setString(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String id = rs.getString("id");
                    DoctorEnConstruccion parcial = porId.get(id);
                    if (parcial == null) {
                        parcial = new DoctorEnConstruccion(rs);
                        porId.put(id, parcial);
                    }
                    parcial.agregarHorario(rs);
                }
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo consultar el catalogo de medicos", e);
        }

        List<Doctor> doctores = new ArrayList<>();
        for (DoctorEnConstruccion parcial : porId.values()) {
            doctores.add(parcial.terminar());
        }
        return doctores;
    }

    private Connection conexion() {
        return bd.getConexion();
    }

    /** Acumulador temporal mientras se recorren las filas del JOIN. */
    private static final class DoctorEnConstruccion {

        private final String id;
        private final String nombre;
        private final String especialidad;
        private final String consultorio;
        private final String cedula;
        private final int aniosExperiencia;
        private final double costoConsulta;
        private final String biografia;
        private final double promedio;
        private final int resenas;
        private final Map<DayOfWeek, List<LocalTime>> agenda = new EnumMap<>(DayOfWeek.class);

        private DoctorEnConstruccion(ResultSet rs) throws SQLException {
            this.id = rs.getString("id");
            this.nombre = rs.getString("nombre");
            this.especialidad = rs.getString("especialidad");
            this.consultorio = rs.getString("consultorio");
            this.cedula = rs.getString("cedula");
            this.aniosExperiencia = rs.getInt("anios_experiencia");
            this.costoConsulta = rs.getDouble("costo_consulta");
            this.biografia = rs.getString("biografia");
            this.promedio = rs.getDouble("promedio");
            this.resenas = rs.getInt("resenas");
        }

        private void agregarHorario(ResultSet rs) throws SQLException {
            String hora = rs.getString("hora");
            int dia = rs.getInt("dia_semana");
            if (hora == null || dia < 1 || dia > 7) {
                return;
            }
            agenda.computeIfAbsent(DayOfWeek.of(dia), d -> new ArrayList<>()).add(LocalTime.parse(hora));
        }

        private Doctor terminar() {
            return new Doctor(id, nombre, especialidad, consultorio, cedula, aniosExperiencia,
                    costoConsulta, biografia, new Doctor.AgendaSemanal(agenda), promedio, resenas);
        }
    }
}
