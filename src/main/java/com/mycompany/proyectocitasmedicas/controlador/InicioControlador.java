package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import com.mycompany.proyectocitasmedicas.util.Formatos;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.Optional;

/**
 * Pantalla principal: saluda al paciente, muestra su proxima cita y da acceso
 * a las cuatro acciones del menu.
 */
public class InicioControlador extends ControladorBase {

    @FXML
    private Label lblNombreUsuario;
    @FXML
    private VBox tarjetaProximaCita;
    @FXML
    private Label lblAvatarDoctor;
    @FXML
    private Label lblDoctorProxima;
    @FXML
    private Label lblEspecialidadProxima;
    @FXML
    private Label lblCuandoProxima;
    @FXML
    private Label lblLugarProxima;
    @FXML
    private Label lblEstadoProxima;
    @FXML
    private Label lblSinCitas;

    private Cita proximaCita;

    @Override
    public void alMostrar() {
        if (!exigirSesion()) {
            return;
        }
        lblNombreUsuario.setText(usuarioActual().getNombre());

        Optional<Cita> proxima = servicios.citas().proximaCita(usuarioActual());
        proximaCita = proxima.orElse(null);
        mostrarTarjeta(proximaCita != null);

        if (proximaCita != null) {
            lblAvatarDoctor.setText(proximaCita.getDoctor().getIniciales());
            lblDoctorProxima.setText(proximaCita.getDoctor().getNombre());
            lblEspecialidadProxima.setText(proximaCita.getDoctor().getEspecialidad());
            lblCuandoProxima.setText(Formatos.fechaYHora(proximaCita.getFecha(), proximaCita.getHora()));
            lblLugarProxima.setText(proximaCita.getDoctor().getConsultorio());
            lblEstadoProxima.setText(proximaCita.getEstado().getEtiqueta());
            lblEstadoProxima.getStyleClass().setAll(proximaCita.getEstado().getClaseCss());
        }
    }

    private void mostrarTarjeta(boolean hayCita) {
        tarjetaProximaCita.setVisible(hayCita);
        tarjetaProximaCita.setManaged(hayCita);
        lblSinCitas.setVisible(!hayCita);
        lblSinCitas.setManaged(!hayCita);
    }

    @FXML
    private void alVerProximaCita() {
        if (proximaCita == null) {
            return;
        }
        sesion.setCitaSeleccionada(proximaCita);
        navegador.ir(Vista.DETALLE_CITA);
    }

    @FXML
    private void alBuscarMedico() {
        navegador.ir(Vista.BUSCAR_MEDICO);
    }

    /** Agendar arranca en el mismo catalogo de medicos que "Buscar medico". */
    @FXML
    private void alAgendarCita() {
        sesion.limpiarBorrador();
        navegador.ir(Vista.BUSCAR_MEDICO);
    }
}
