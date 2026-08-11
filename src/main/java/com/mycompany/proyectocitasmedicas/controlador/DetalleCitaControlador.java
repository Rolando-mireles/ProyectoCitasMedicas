package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import com.mycompany.proyectocitasmedicas.servicio.ValidacionException;
import com.mycompany.proyectocitasmedicas.util.Dialogos;
import com.mycompany.proyectocitasmedicas.util.Formatos;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import com.mycompany.proyectocitasmedicas.modelo.EstadoCita;

/**
 * Detalle de una cita con las acciones que le corresponden segun su estado:
 * confirmar asistencia, reagendar o cancelar.
 */
public class DetalleCitaControlador extends ControladorBase {

    @FXML
    private Label lblAvatarDoctor;
    @FXML
    private Label lblNombreDoctor;
    @FXML
    private Label lblEspecialidadDoctor;
    @FXML
    private Label lblFolio;
    @FXML
    private Label lblFecha;
    @FXML
    private Label lblHora;
    @FXML
    private Label lblLugar;
    @FXML
    private Label lblMotivo;
    @FXML
    private Label lblTelefono;
    @FXML
    private Label lblEstado;
    @FXML
    private Label lblAviso;
    @FXML
    private Button btnConfirmar;
    @FXML
    private Button btnReagendar;
    @FXML
    private Button btnCancelar;

    private Cita cita;

    @Override
    public void alMostrar() {
        if (!exigirSesion()) {
            return;
        }
        cita = sesion.getCitaSeleccionada();
        if (cita == null) {
            navegador.irLimpiando(Vista.MIS_CITAS);
            return;
        }

        lblAvatarDoctor.setText(cita.getDoctor().getIniciales());
        lblNombreDoctor.setText(cita.getDoctor().getNombre());
        lblEspecialidadDoctor.setText(cita.getDoctor().getEspecialidad());
        lblFolio.setText("Folio " + cita.getFolio());
        lblFecha.setText(Formatos.fechaLarga(cita.getFecha()));
        lblHora.setText(Formatos.hora(cita.getHora()));
        lblLugar.setText(cita.getDoctor().getConsultorio());
        lblMotivo.setText(cita.getMotivo());
        lblTelefono.setText(cita.getTelefonoContacto());
        lblEstado.setText(cita.getEstado().getEtiqueta());
        lblEstado.getStyleClass().setAll(cita.getEstado().getClaseCss());

        actualizarBotones();
    }

    /** Las acciones disponibles dependen del estado de la cita. */
    private void actualizarBotones() {
        boolean activa = cita.getEstado().esActiva();
        boolean pendiente = cita.getEstado() == EstadoCita.PENDIENTE;

        mostrarBoton(btnConfirmar, pendiente);
        mostrarBoton(btnReagendar, activa);
        mostrarBoton(btnCancelar, activa);

        if (!activa) {
            lblAviso.setText("Esta cita esta " + cita.getEstado().name().toLowerCase()
                    + " y ya no se puede modificar.");
            lblAviso.setVisible(true);
            lblAviso.setManaged(true);
        } else {
            lblAviso.setVisible(false);
            lblAviso.setManaged(false);
        }
    }

    private void mostrarBoton(Button boton, boolean visible) {
        boton.setVisible(visible);
        boton.setManaged(visible);
    }

    @FXML
    private void alConfirmar() {
        try {
            servicios.citas().confirmar(cita);
            Dialogos.informacion("Cita confirmada", "Tu asistencia quedo confirmada. ¡Te esperamos!");
            navegador.recargar();
        } catch (ValidacionException e) {
            Dialogos.error("No se pudo confirmar", e.getMessage());
        }
    }

    @FXML
    private void alReagendar() {
        sesion.iniciarReagendado(cita);
        navegador.ir(Vista.SELECCIONAR_FECHA);
    }

    @FXML
    private void alCancelar() {
        boolean acepta = Dialogos.confirmar("Cancelar cita",
                "¿Seguro que quieres cancelar tu cita con " + cita.getDoctor().getNombre()
                        + " del " + Formatos.fechaLarga(cita.getFecha()) + "?");
        if (!acepta) {
            return;
        }
        try {
            servicios.citas().cancelar(cita);
            Dialogos.informacion("Cita cancelada", "Tu cita " + cita.getFolio() + " fue cancelada.");
            navegador.irLimpiando(Vista.MIS_CITAS);
        } catch (ValidacionException e) {
            Dialogos.error("No se pudo cancelar", e.getMessage());
        }
    }
}
