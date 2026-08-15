package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.componentes.Aviso;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.servicio.ValidacionException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Edicion de los datos del paciente y cambio de contrasena.
 *
 * <p>El correo no se puede modificar: es la llave primaria de la tabla de
 * usuarios y a la que apuntan todas sus citas.</p>
 */
public class EditarPerfilControlador extends ControladorBase {

    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtApellidos;
    @FXML
    private TextField txtTelefono;
    @FXML
    private TextField txtCorreo;
    @FXML
    private Label lblMensajeDatos;

    @FXML
    private PasswordField txtActual;
    @FXML
    private PasswordField txtNueva;
    @FXML
    private PasswordField txtConfirmacion;
    @FXML
    private Label lblMensajeClave;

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
        txtNombre.setText(usuarioActual().getNombre());
        txtApellidos.setText(usuarioActual().getApellidos());
        txtTelefono.setText(usuarioActual().getTelefono());
        txtCorreo.setText(usuarioActual().getCorreo());

        ocultarMensaje(lblMensajeDatos);
        ocultarMensaje(lblMensajeClave);
    }

    @FXML
    private void alGuardarDatos() {
        try {
            servicios.autenticacion().actualizarDatos(usuarioActual(),
                    txtNombre.getText(), txtApellidos.getText(), txtTelefono.getText());
            ocultarMensaje(lblMensajeDatos);
            navegador.volver();
            Aviso.exito("Tus datos quedaron actualizados");
        } catch (ValidacionException e) {
            mostrarError(lblMensajeDatos, e.getMessage());
        }
    }

    @FXML
    private void alCambiarContrasena() {
        try {
            servicios.autenticacion().cambiarContrasena(usuarioActual(),
                    txtActual.getText(), txtNueva.getText(), txtConfirmacion.getText());

            txtActual.clear();
            txtNueva.clear();
            txtConfirmacion.clear();
            ocultarMensaje(lblMensajeClave);
            Aviso.exito("Contrasena actualizada");
        } catch (ValidacionException e) {
            mostrarError(lblMensajeClave, e.getMessage());
        }
    }
}
