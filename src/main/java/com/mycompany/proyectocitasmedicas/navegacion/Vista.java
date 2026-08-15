package com.mycompany.proyectocitasmedicas.navegacion;

/**
 * Catalogo de pantallas. Cada constante conoce su archivo FXML y el titulo de
 * la ventana, asi nadie escribe rutas a mano.
 */
public enum Vista {

    // Acceso
    LOGIN("login", "Iniciar sesion"),
    REGISTRO("registro", "Crear cuenta"),
    RECUPERAR("recuperar", "Recuperar contrasena"),

    // Principal
    INICIO("inicio", "Inicio"),
    NOTIFICACIONES("notificaciones", "Notificaciones"),

    // Agendado
    ESPECIALIDADES("especialidades", "Especialidades"),
    BUSCAR_MEDICO("buscar_medico", "Buscar medico"),
    PERFIL_DOCTOR("perfil_doctor", "Ficha del medico"),
    SELECCIONAR_FECHA("seleccionar_fecha", "Seleccionar fecha"),
    CONFIRMAR_CITA("confirmar_cita", "Confirmar cita"),

    // Citas
    MIS_CITAS("mis_citas", "Mis citas"),
    DETALLE_CITA("detalle_cita", "Detalles de la cita"),
    CALIFICAR("calificar", "Calificar consulta"),
    HISTORIAL("historial", "Historial medico"),

    // Cuenta
    PERFIL("perfil", "Mi perfil"),
    EDITAR_PERFIL("editar_perfil", "Editar perfil"),
    FICHA_MEDICA("ficha_medica", "Mi ficha medica"),
    CONFIGURACION("configuracion", "Configuracion"),
    AYUDA("ayuda", "Ayuda"),
    ACERCA_DE("acerca_de", "Acerca de MediCita");

    private final String archivo;
    private final String titulo;

    Vista(String archivo, String titulo) {
        this.archivo = archivo;
        this.titulo = titulo;
    }

    /** Ruta relativa al paquete de la aplicacion. */
    public String getRuta() {
        return "vistas/" + archivo + ".fxml";
    }

    public String getTitulo() {
        return titulo;
    }
}
