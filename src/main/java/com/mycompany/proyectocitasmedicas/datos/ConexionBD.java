package com.mycompany.proyectocitasmedicas.datos;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Dueña de la conexion a SQLite. Crea el archivo, lleva la version del esquema
 * y siembra el catalogo de medicos la primera vez.
 *
 * <p>La aplicacion es de un solo usuario, asi que basta una conexion abierta
 * durante toda la sesion.</p>
 */
public final class ConexionBD {

    /**
     * Version del esquema. Se guarda en {@code PRAGMA user_version}; al subirla
     * hay que agregar el paso correspondiente en {@link #migrar(int)}.
     */
    private static final int VERSION_ESQUEMA = 3;

    /** Permite apuntar a otro archivo con -Dmedicita.db=ruta (util para pruebas). */
    private static final String PROPIEDAD_RUTA = "medicita.db";
    private static final String ARCHIVO_POR_DEFECTO = "medicita.db";

    private final Connection conexion;

    public ConexionBD() {
        this(rutaPorDefecto());
    }

    public ConexionBD(Path archivo) {
        try {
            this.conexion = DriverManager.getConnection("jdbc:sqlite:" + archivo.toAbsolutePath());
            try (Statement st = conexion.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");
            }
            migrar(versionActual());
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo abrir la base de datos en " + archivo, e);
        }
    }

    private static Path rutaPorDefecto() {
        String personalizada = System.getProperty(PROPIEDAD_RUTA);
        if (personalizada != null && !personalizada.isBlank()) {
            return Paths.get(personalizada);
        }
        // Junto al pom.xml cuando se corre con mvn javafx:run, para poder abrir
        // el archivo con cualquier visor de SQLite.
        return Paths.get(System.getProperty("user.dir"), ARCHIVO_POR_DEFECTO);
    }

    public Connection getConexion() {
        return conexion;
    }

    public void cerrar() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo cerrar la base de datos", e);
        }
    }

    // --- Versionado --------------------------------------------------------

    private int versionActual() throws SQLException {
        try (Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA user_version")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private void fijarVersion(int version) throws SQLException {
        try (Statement st = conexion.createStatement()) {
            st.execute("PRAGMA user_version = " + version);
        }
    }

    /**
     * Lleva la base desde la version que tenga hasta la actual, aplicando cada
     * paso en orden. Nunca borra datos del paciente.
     */
    private void migrar(int desde) throws SQLException {
        if (desde >= VERSION_ESQUEMA) {
            return;
        }
        conexion.setAutoCommit(false);
        try {
            if (desde < 1) {
                crearEsquemaV1();
            }
            if (desde < 2) {
                subirAV2();
            }
            if (desde < 3) {
                subirAV3();
            }
            fijarVersion(VERSION_ESQUEMA);
            conexion.commit();
        } catch (SQLException e) {
            conexion.rollback();
            throw e;
        } finally {
            conexion.setAutoCommit(true);
        }

        // La siembra va fuera de la migracion: depende de que las tablas ya
        // existan y debe poder correr tambien sobre una base recien migrada.
        sembrar();
    }

    // --- Version 1 ---------------------------------------------------------

    private void crearEsquemaV1() throws SQLException {
        try (Statement st = conexion.createStatement()) {
            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS usuarios (
                        correo     TEXT PRIMARY KEY,
                        nombre     TEXT NOT NULL,
                        apellidos  TEXT NOT NULL,
                        telefono   TEXT NOT NULL,
                        contrasena TEXT NOT NULL
                    )""");

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS doctores (
                        id           TEXT PRIMARY KEY,
                        nombre       TEXT NOT NULL,
                        especialidad TEXT NOT NULL,
                        consultorio  TEXT NOT NULL
                    )""");

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS horarios_doctor (
                        doctor_id TEXT NOT NULL,
                        hora      TEXT NOT NULL,
                        PRIMARY KEY (doctor_id, hora),
                        FOREIGN KEY (doctor_id) REFERENCES doctores(id)
                    )""");

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS citas (
                        folio             TEXT PRIMARY KEY,
                        paciente_correo   TEXT NOT NULL,
                        doctor_id         TEXT NOT NULL,
                        fecha             TEXT NOT NULL,
                        hora              TEXT NOT NULL,
                        motivo            TEXT,
                        telefono_contacto TEXT,
                        estado            TEXT NOT NULL,
                        FOREIGN KEY (paciente_correo) REFERENCES usuarios(correo),
                        FOREIGN KEY (doctor_id) REFERENCES doctores(id)
                    )""");

            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_citas_paciente ON citas(paciente_correo)");
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_citas_agenda ON citas(doctor_id, fecha, hora)");
        }
    }

    // --- Version 2 ---------------------------------------------------------

    /**
     * Agrega la ficha profesional del medico, el dia de la semana en los
     * horarios, y los campos de tipo de consulta, notas y calificacion en las
     * citas. Tambien crea la bitacora de movimientos.
     */
    private void subirAV2() throws SQLException {
        agregarColumnaSiFalta("doctores", "cedula", "TEXT");
        agregarColumnaSiFalta("doctores", "anios_experiencia", "INTEGER NOT NULL DEFAULT 0");
        agregarColumnaSiFalta("doctores", "costo_consulta", "REAL NOT NULL DEFAULT 0");
        agregarColumnaSiFalta("doctores", "biografia", "TEXT");

        agregarColumnaSiFalta("citas", "creada_en", "TEXT");
        agregarColumnaSiFalta("citas", "tipo_consulta", "TEXT NOT NULL DEFAULT 'PRIMERA_VEZ'");
        agregarColumnaSiFalta("citas", "notas_medico", "TEXT");
        agregarColumnaSiFalta("citas", "calificacion", "INTEGER");
        agregarColumnaSiFalta("citas", "comentario", "TEXT");

        try (Statement st = conexion.createStatement()) {
            // horarios_doctor cambia de llave primaria para admitir el dia. Solo
            // contiene catalogo, asi que se rehace y se vuelve a sembrar.
            st.executeUpdate("DROP TABLE IF EXISTS horarios_doctor");
            st.executeUpdate("""
                    CREATE TABLE horarios_doctor (
                        doctor_id  TEXT NOT NULL,
                        dia_semana INTEGER NOT NULL,
                        hora       TEXT NOT NULL,
                        PRIMARY KEY (doctor_id, dia_semana, hora),
                        FOREIGN KEY (doctor_id) REFERENCES doctores(id)
                    )""");

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS movimientos_cita (
                        id          INTEGER PRIMARY KEY AUTOINCREMENT,
                        folio_cita  TEXT NOT NULL,
                        momento     TEXT NOT NULL,
                        descripcion TEXT NOT NULL,
                        FOREIGN KEY (folio_cita) REFERENCES citas(folio)
                    )""");
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_movimientos_cita ON movimientos_cita(folio_cita)");

            // Las citas que ya existian no traian fecha de creacion.
            st.executeUpdate("UPDATE citas SET creada_en = fecha || 'T00:00' WHERE creada_en IS NULL");
        }
        // Los medicos no se borran para no romper las citas que los referencian:
        // la siembra los actualiza en su lugar conservando el mismo id.
    }

    // --- Version 3 ---------------------------------------------------------

    /**
     * Agrega la ficha clinica del paciente, el centro de notificaciones y sus
     * preferencias de aviso. Solo crea tablas nuevas: no toca las que ya hay.
     */
    private void subirAV3() throws SQLException {
        try (Statement st = conexion.createStatement()) {
            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS ficha_medica (
                        correo_paciente   TEXT PRIMARY KEY,
                        tipo_sangre       TEXT,
                        alergias          TEXT,
                        padecimientos     TEXT,
                        medicamentos      TEXT,
                        contacto_nombre   TEXT,
                        contacto_telefono TEXT,
                        FOREIGN KEY (correo_paciente) REFERENCES usuarios(correo)
                    )""");

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS notificaciones (
                        id              INTEGER PRIMARY KEY AUTOINCREMENT,
                        correo_paciente TEXT NOT NULL,
                        tipo            TEXT NOT NULL,
                        titulo          TEXT NOT NULL,
                        mensaje         TEXT NOT NULL,
                        momento         TEXT NOT NULL,
                        folio_cita      TEXT,
                        leida           INTEGER NOT NULL DEFAULT 0,
                        clave_unica     TEXT NOT NULL UNIQUE,
                        FOREIGN KEY (correo_paciente) REFERENCES usuarios(correo)
                    )""");
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_notificaciones_paciente"
                    + " ON notificaciones(correo_paciente, leida)");

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS preferencias (
                        correo_paciente      TEXT PRIMARY KEY,
                        recordatorios        INTEGER NOT NULL DEFAULT 1,
                        horas_anticipacion   INTEGER NOT NULL DEFAULT 24,
                        avisar_por_confirmar INTEGER NOT NULL DEFAULT 1,
                        avisar_por_calificar INTEGER NOT NULL DEFAULT 1,
                        FOREIGN KEY (correo_paciente) REFERENCES usuarios(correo)
                    )""");
        }
    }

    private void agregarColumnaSiFalta(String tabla, String columna, String definicion) throws SQLException {
        if (existeColumna(tabla, columna)) {
            return;
        }
        try (Statement st = conexion.createStatement()) {
            st.executeUpdate("ALTER TABLE " + tabla + " ADD COLUMN " + columna + " " + definicion);
        }
    }

    private boolean existeColumna(String tabla, String columna) throws SQLException {
        try (Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA table_info(" + tabla + ")")) {
            while (rs.next()) {
                if (columna.equalsIgnoreCase(rs.getString("name"))) {
                    return true;
                }
            }
        }
        return false;
    }

    // --- Siembra -----------------------------------------------------------

    private void sembrar() throws SQLException {
        sembrarDoctores();
        // Las citas de ejemplo solo acompanan a las cuentas de prueba, y solo
        // cuando estas se acaban de crear: una cuenta real empieza sin citas.
        if (sembrarUsuariosDePrueba()) {
            sembrarCitasDeEjemplo();
        }
    }

    /**
     * Deja el catalogo en su estado oficial. Es idempotente: actualiza al medico
     * si ya existe, en lugar de borrarlo, para no romper las citas que lo
     * referencian.
     */
    private void sembrarDoctores() throws SQLException {
        DayOfWeek[] lunAVie = {DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY};
        DayOfWeek[] lunMieVie = {DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY};
        DayOfWeek[] marJue = {DayOfWeek.TUESDAY, DayOfWeek.THURSDAY};
        DayOfWeek[] lunAViePlusSab = {DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY};

        agregarDoctor("D01", "Dr. Alberto Perez", "Pediatria", "Consultorio A2, 15, piso 1",
                "1234567", 12, 650,
                "Pediatra con enfoque en desarrollo infantil y vacunacion. Atiende desde recien "
                        + "nacidos hasta adolescentes.",
                lunAVie, new int[]{9, 10, 11, 12, 16, 17});

        agregarDoctor("D02", "Dr. Juan Carlos Vega", "Oftalmologia", "Consultorio B1, 19, piso 1",
                "2345678", 8, 800,
                "Especialista en cirugia refractiva y deteccion temprana de glaucoma. Realiza "
                        + "estudios de campimetria en el mismo consultorio.",
                lunMieVie, new int[]{9, 10, 11, 13, 14});

        agregarDoctor("D03", "Dr. Miguel Ramirez", "Cardiologia", "Consultorio E1, 41, piso 2",
                "3456789", 20, 1200,
                "Cardiologo clinico con dos decadas de experiencia en hipertension y arritmias. "
                        + "Realiza electrocardiogramas y pruebas de esfuerzo.",
                marJue, new int[]{8, 9, 15, 16, 17});

        agregarDoctor("D04", "Dra. Sofia Nunez", "Dermatologia", "Consultorio C3, 22, piso 2",
                "4567890", 6, 750,
                "Dermatologa dedicada al acne, dermatitis y revision de lunares. Ofrece "
                        + "dermatoscopia digital.",
                lunAVie, new int[]{10, 11, 12, 16});

        agregarDoctor("D05", "Dr. Carlos Mendoza", "Medicina General", "Consultorio A1, 04, piso 1",
                "5678901", 15, 450,
                "Medico general y familiar. Primer contacto para chequeos, certificados medicos "
                        + "y control de enfermedades cronicas.",
                lunAViePlusSab, new int[]{8, 9, 10, 11, 12, 13, 16, 17, 18});

        agregarDoctor("D06", "Dra. Ana Lopez", "Ginecologia", "Consultorio D2, 31, piso 3",
                "6789012", 11, 900,
                "Ginecologa y obstetra. Control prenatal, planificacion familiar y estudios de "
                        + "papanicolaou.",
                lunMieVie, new int[]{9, 10, 11, 15, 16});

        agregarDoctor("D07", "Dr. Hector Solis", "Traumatologia", "Consultorio E2, 45, piso 2",
                "7890123", 17, 1000,
                "Traumatologo y ortopedista. Lesiones deportivas, fracturas y rehabilitacion "
                        + "de rodilla y hombro.",
                marJue, new int[]{8, 9, 10, 14, 15, 16});

        agregarDoctor("D08", "Dra. Paola Trejo", "Nutricion", "Consultorio B3, 27, piso 1",
                "8901234", 5, 500,
                "Nutriologa clinica. Planes de alimentacion para diabetes, control de peso y "
                        + "nutricion deportiva.",
                lunAViePlusSab, new int[]{9, 10, 11, 12, 17, 18});
    }

    private void agregarDoctor(String id, String nombre, String especialidad, String consultorio,
                               String cedula, int aniosExperiencia, double costo, String biografia,
                               DayOfWeek[] dias, int[] horas) throws SQLException {
        String sqlDoctor = """
                INSERT INTO doctores (id, nombre, especialidad, consultorio, cedula,
                                      anios_experiencia, costo_consulta, biografia)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(id) DO UPDATE SET
                    nombre = excluded.nombre,
                    especialidad = excluded.especialidad,
                    consultorio = excluded.consultorio,
                    cedula = excluded.cedula,
                    anios_experiencia = excluded.anios_experiencia,
                    costo_consulta = excluded.costo_consulta,
                    biografia = excluded.biografia""";
        try (PreparedStatement ps = conexion.prepareStatement(sqlDoctor)) {
            ps.setString(1, id);
            ps.setString(2, nombre);
            ps.setString(3, especialidad);
            ps.setString(4, consultorio);
            ps.setString(5, cedula);
            ps.setInt(6, aniosExperiencia);
            ps.setDouble(7, costo);
            ps.setString(8, biografia);
            ps.executeUpdate();
        }

        String sqlHorario = "INSERT OR IGNORE INTO horarios_doctor (doctor_id, dia_semana, hora) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sqlHorario)) {
            for (DayOfWeek dia : dias) {
                for (int hora : horas) {
                    ps.setString(1, id);
                    ps.setInt(2, dia.getValue());
                    ps.setString(3, String.format("%02d:00", hora));
                    ps.addBatch();
                }
            }
            ps.executeBatch();
        }
    }

    /** @return true si acaba de crear las cuentas de prueba */
    private boolean sembrarUsuariosDePrueba() throws SQLException {
        if (hayFilas("usuarios")) {
            return false;
        }
        String sql = "INSERT INTO usuarios (correo, nombre, apellidos, telefono, contrasena) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            agregarUsuario(ps, "lidia@gmail.com", "Lidia", "Hernandez", "9611234567");
            agregarUsuario(ps, "said@gmail.com", "Said", "Morales", "9617654321");
            ps.executeBatch();
        }
        return true;
    }

    private void agregarUsuario(PreparedStatement ps, String correo, String nombre, String apellidos,
                                String telefono) throws SQLException {
        ps.setString(1, correo);
        ps.setString(2, nombre);
        ps.setString(3, apellidos);
        ps.setString(4, telefono);
        // La contrasena de prueba cumple las mismas reglas que se le exigen a
        // cualquier cuenta nueva: 6+ caracteres con letra y numero.
        ps.setString(5, com.mycompany.proyectocitasmedicas.util.Seguridad.derivar("medicita1"));
        ps.addBatch();
    }

    /**
     * Citas de muestra para la cuenta de prueba: dos por venir y dos ya
     * atendidas, para que tanto "Mis citas" como el historial tengan contenido.
     */
    private void sembrarCitasDeEjemplo() throws SQLException {
        LocalDate hoy = LocalDate.now();
        agregarCita("CITA-0001", "D05", proximoDiaHabil(hoy.plusDays(2)), "10:00",
                "SEGUIMIENTO", "Revision de presion arterial", "CONFIRMADA", null, null, null);
        agregarCita("CITA-0002", "D04", proximoDiaHabil(hoy.plusDays(9)), "11:00",
                "PRIMERA_VEZ", "Revision de lunares en la espalda", "PENDIENTE", null, null, null);
        agregarCita("CITA-0003", "D01", hoy.minusDays(21), "09:00",
                "PRIMERA_VEZ", "Control de crecimiento", "ATENDIDA",
                "Paciente en percentil normal. Se indica refuerzo de vitamina D por tres meses.", 5,
                "Muy amable y explico todo con calma.");
        agregarCita("CITA-0004", "D02", hoy.minusDays(45), "13:00",
                "PRIMERA_VEZ", "Vision borrosa de lejos", "ATENDIDA",
                "Miopia leve en ojo izquierdo. Se receta correccion de -0.75 y revision en un ano.",
                null, null);
    }

    private void agregarCita(String folio, String doctorId, LocalDate fecha, String hora, String tipo,
                             String motivo, String estado, String notas, Integer calificacion,
                             String comentario) throws SQLException {
        String sql = """
                INSERT INTO citas (folio, paciente_correo, doctor_id, fecha, hora, tipo_consulta,
                                   motivo, telefono_contacto, estado, creada_en, notas_medico,
                                   calificacion, comentario)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, folio);
            ps.setString(2, "lidia@gmail.com");
            ps.setString(3, doctorId);
            ps.setString(4, fecha.toString());
            ps.setString(5, hora);
            ps.setString(6, tipo);
            ps.setString(7, motivo);
            ps.setString(8, "9611234567");
            ps.setString(9, estado);
            ps.setString(10, LocalDateTime.of(fecha.minusDays(7), java.time.LocalTime.of(12, 0)).toString());
            ps.setString(11, notas);
            if (calificacion == null) {
                ps.setNull(12, java.sql.Types.INTEGER);
            } else {
                ps.setInt(12, calificacion);
            }
            ps.setString(13, comentario);
            ps.executeUpdate();
        }

        String sqlMovimiento = "INSERT INTO movimientos_cita (folio_cita, momento, descripcion) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sqlMovimiento)) {
            ps.setString(1, folio);
            ps.setString(2, LocalDateTime.of(fecha.minusDays(7), java.time.LocalTime.of(12, 0)).toString());
            ps.setString(3, "Cita solicitada");
            ps.executeUpdate();
        }
    }

    /** Empuja la fecha al siguiente lunes si cae en fin de semana. */
    private LocalDate proximoDiaHabil(LocalDate fecha) {
        while (fecha.getDayOfWeek() == DayOfWeek.SATURDAY || fecha.getDayOfWeek() == DayOfWeek.SUNDAY) {
            fecha = fecha.plusDays(1);
        }
        return fecha;
    }

    private boolean hayFilas(String tabla) throws SQLException {
        try (Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tabla)) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }
}
