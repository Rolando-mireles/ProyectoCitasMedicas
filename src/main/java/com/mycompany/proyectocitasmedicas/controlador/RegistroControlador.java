package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.modelo.Usuario;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import com.mycompany.proyectocitasmedicas.servicio.ValidacionException;
import com.mycompany.proyectocitasmedicas.util.Dialogos;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Alta de un paciente nuevo. Si el registro sale bien deja la sesion iniciada
 * para no obligar a escribir las credenciales otra vez.
 */
public class RegistroControlador extends ControladorBase {

    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtApellidos;
    @FXML
    private TextField txtCorreo;
    @FXML
    private TextField txtTelefono;
    @FXML
    private PasswordField txtContrasena;
    @FXML
    private PasswordField txtConfirmacion;
    @FXML
    private Label lblMensaje;

    @FXML
    private void initialize() {
        // El telefono solo admite digitos y como maximo 10.
        txtTelefono.textProperty().addListener((obs, anterior, nuevo) -> {
            String limpio = nuevo.replaceAll("\\D", "");
            if (limpio.length() > 10) {
                limpio = limpio.substring(0, 10);
            }
            if (!limpio.equals(nuevo)) {
                txtTelefono.setText(limpio);
            }
        });
        txtConfirmacion.setOnAction(evento -> alRegistrar());
    }

    @FXML
    private void alRegistrar() {
        try {
            Usuario usuario = servicios.autenticacion().registrar(
                    txtNombre.getText(),
                    txtApellidos.getText(),
                    txtCorreo.getText(),
                    txtTelefono.getText(),
                    txtContrasena.getText(),
                    txtConfirmacion.getText());

            sesion.iniciar(usuario);
            Dialogos.informacion("Cuenta creada",
                    "Bienvenido, " + usuario.getNombreCompleto() + ". Ya puedes agendar tus citas.");
            navegador.irLimpiando(Vista.INICIO);
        } catch (ValidacionException e) {
            mostrarError(lblMensaje, e.getMessage());
        }
    }
}
