package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.componentes.Aviso;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import com.mycompany.proyectocitasmedicas.servicio.ValidacionException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Restablecimiento de contrasena para quien no la recuerda.
 */
public class RecuperarControlador extends ControladorBase {

    @FXML
    private TextField txtCorreo;
    @FXML
    private TextField txtTelefono;
    @FXML
    private PasswordField txtNueva;
    @FXML
    private PasswordField txtConfirmacion;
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
        txtConfirmacion.setOnAction(evento -> alRestablecer());
    }

    @Override
    public void alMostrar() {
        ocultarMensaje(lblMensaje);
        txtCorreo.requestFocus();
    }

    @FXML
    private void alRestablecer() {
        try {
            servicios.autenticacion().restablecerContrasena(
                    txtCorreo.getText(), txtTelefono.getText(),
                    txtNueva.getText(), txtConfirmacion.getText());

            navegador.irLimpiando(Vista.LOGIN);
            Aviso.exito("Contrasena restablecida. Ya puedes iniciar sesion.");
        } catch (ValidacionException e) {
            mostrarError(lblMensaje, e.getMessage());
        }
    }
}
