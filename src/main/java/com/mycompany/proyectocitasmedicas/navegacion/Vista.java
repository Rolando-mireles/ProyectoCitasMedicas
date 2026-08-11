package com.mycompany.proyectocitasmedicas.navegacion;

/**
 * Catalogo de pantallas. Cada constante conoce su archivo FXML y el titulo de
 * la ventana, asi nadie escribe rutas a mano.
 */
public enum Vista {

    LOGIN("login", "Iniciar sesion"),
    REGISTRO("registro", "Crear cuenta"),
    INICIO("inicio", "Inicio"),
    BUSCAR_MEDICO("buscar_medico", "Buscar medico"),
    SELECCIONAR_FECHA("seleccionar_fecha", "Seleccionar fecha"),
    CONFIRMAR_CITA("confirmar_cita", "Confirmar cita"),
    MIS_CITAS("mis_citas", "Mis citas"),
    DETALLE_CITA("detalle_cita", "Detalles de la cita"),
    PERFIL("perfil", "Mi perfil");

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
