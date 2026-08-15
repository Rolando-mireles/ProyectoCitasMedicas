package com.mycompany.proyectocitasmedicas.navegacion;

import com.mycompany.proyectocitasmedicas.modelo.Usuario;
import com.mycompany.proyectocitasmedicas.servicio.Servicios;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Base de todos los controladores de pantalla. Resuelve lo que todas comparten:
 * acceso a los servicios y a la sesion, la flecha de regresar y la barra
 * inferior de navegacion.
 */
public abstract class ControladorBase {

    protected final Navegador navegador = Navegador.getInstancia();
    protected final Sesion sesion = Sesion.getInstancia();
    protected final Servicios servicios = Servicios.getInstancia();

    /**
     * Se ejecuta cada vez que el navegador muestra la pantalla, despues de que
     * FXML inyecta los nodos. Aqui se llenan los datos.
     */
    public void alMostrar() {
        // Las pantallas que necesiten cargar datos lo sobrescriben.
    }

    protected Usuario usuarioActual() {
        return sesion.getUsuario();
    }

    /**
     * Manda al login si la pantalla necesita sesion y no hay ninguna abierta.
     *
     * @return true si se puede seguir pintando la pantalla
     */
    protected boolean exigirSesion() {
        if (sesion.haySesion()) {
            return true;
        }
        navegador.irLimpiando(Vista.LOGIN);
        return false;
    }

    // --- Mensajes en linea dentro de los formularios -----------------------

    protected void mostrarError(Label etiqueta, String mensaje) {
        pintarMensaje(etiqueta, mensaje, "mensaje-error");
    }

    protected void mostrarExito(Label etiqueta, String mensaje) {
        pintarMensaje(etiqueta, mensaje, "mensaje-exito");
    }

    protected void ocultarMensaje(Label etiqueta) {
        etiqueta.setText("");
        etiqueta.setVisible(false);
        etiqueta.setManaged(false);
    }

    private void pintarMensaje(Label etiqueta, String mensaje, String clase) {
        etiqueta.setText(mensaje);
        etiqueta.getStyleClass().setAll(clase);
        etiqueta.setVisible(true);
        etiqueta.setManaged(true);
    }

    // --- Navegacion compartida por las plantillas FXML ---------------------

    @FXML
    public void alVolver() {
        navegador.volver();
    }

    @FXML
    public void alIrInicio() {
        navegador.irLimpiando(Vista.INICIO);
    }

    @FXML
    public void alIrMisCitas() {
        navegador.irLimpiando(Vista.MIS_CITAS);
    }

    @FXML
    public void alIrHistorial() {
        navegador.irLimpiando(Vista.HISTORIAL);
    }

    @FXML
    public void alIrPerfil() {
        navegador.irLimpiando(Vista.PERFIL);
    }

    /** Arranca el flujo de agendado desde cero. */
    @FXML
    public void alAgendarNueva() {
        sesion.limpiarBorrador();
        navegador.ir(Vista.ESPECIALIDADES);
    }

    @FXML
    public void alIrNotificaciones() {
        navegador.ir(Vista.NOTIFICACIONES);
    }

    @FXML
    public void alIrFichaMedica() {
        navegador.ir(Vista.FICHA_MEDICA);
    }

    @FXML
    public void alIrConfiguracion() {
        navegador.ir(Vista.CONFIGURACION);
    }

    @FXML
    public void alIrAyuda() {
        navegador.ir(Vista.AYUDA);
    }

    @FXML
    public void alIrAcercaDe() {
        navegador.ir(Vista.ACERCA_DE);
    }
}
