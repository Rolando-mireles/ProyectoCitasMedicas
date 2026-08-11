package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.modelo.Doctor;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import com.mycompany.proyectocitasmedicas.servicio.ValidacionException;
import com.mycompany.proyectocitasmedicas.util.Dialogos;
import com.mycompany.proyectocitasmedicas.util.Formatos;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/**
 * Ultimo paso del agendado: resume lo elegido, pide los datos de contacto y
 * crea la cita.
 */
public class ConfirmarCitaControlador extends ControladorBase {

    @FXML
    private Label lblAvatarDoctor;
    @FXML
    private Label lblNombreDoctor;
    @FXML
    private Label lblEspecialidadDoctor;
    @FXML
    private Label lblFecha;
    @FXML
    private Label lblHora;
    @FXML
    private Label lblLugar;
    @FXML
    private TextField txtNombrePaciente;
    @FXML
    private TextArea txtMotivo;
    @FXML
    private TextField txtTelefono;
    @FXML
    private Label lblMensaje;

    @FXML
    private void initialize() {
        txtTelefono.textProperty().addListener((obs, anterior, nuevo) -> {
            String limpio = nuevo.replaceAll("\\D", "");
            if (limpio.length() > 10) {
                limpio = limpio.substring(0, 10);
            }
            if (!limpio.equals(nuevo)) {
                txtTelefono.setText(limpio);
            }
        });
    }

    @Override
    public void alMostrar() {
        if (!exigirSesion()) {
            return;
        }
        Doctor doctor = sesion.getDoctorSeleccionado();
        if (doctor == null || sesion.getFechaSeleccionada() == null || sesion.getHoraSeleccionada() == null) {
            // Falta informacion del paso anterior: regresamos a completarla.
            navegador.irLimpiando(Vista.BUSCAR_MEDICO);
            return;
        }

        lblAvatarDoctor.setText(doctor.getIniciales());
        lblNombreDoctor.setText(doctor.getNombre());
        lblEspecialidadDoctor.setText(doctor.getEspecialidad());
        lblLugar.setText(doctor.getConsultorio());
        lblFecha.setText(Formatos.fechaLarga(sesion.getFechaSeleccionada()));
        lblHora.setText(Formatos.hora(sesion.getHoraSeleccionada()));

        // Los datos del paciente ya se conocen: se precargan y se pueden editar.
        txtNombrePaciente.setText(usuarioActual().getNombreCompleto());
        txtTelefono.setText(usuarioActual().getTelefono());
        ocultarMensaje(lblMensaje);
    }

    @FXML
    private void alEnviarSolicitud() {
        try {
            Cita cita = servicios.citas().agendar(
                    usuarioActual(),
                    sesion.getDoctorSeleccionado(),
                    sesion.getFechaSeleccionada(),
                    sesion.getHoraSeleccionada(),
                    txtNombrePaciente.getText(),
                    txtMotivo.getText(),
                    txtTelefono.getText());

            Dialogos.informacion("Solicitud enviada",
                    "Tu cita " + cita.getFolio() + " con " + cita.getDoctor().getNombre()
                            + " quedo registrada para el " + Formatos.fechaLarga(cita.getFecha())
                            + " a las " + Formatos.hora(cita.getHora())
                            + ".\nEstado: " + cita.getEstado().getEtiqueta());

            sesion.limpiarBorrador();
            sesion.setCitaSeleccionada(cita);
            navegador.irLimpiando(Vista.MIS_CITAS);
        } catch (ValidacionException e) {
            mostrarError(lblMensaje, e.getMessage());
        }
    }
}
