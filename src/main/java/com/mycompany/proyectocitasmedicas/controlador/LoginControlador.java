package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.modelo.Usuario;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import com.mycompany.proyectocitasmedicas.servicio.ValidacionException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Inicio de sesion del paciente.
 */
public class LoginControlador extends ControladorBase {

    @FXML
    private TextField txtCorreo;
    @FXML
    private PasswordField txtContrasena;
    @FXML
    private Label lblMensaje;

    @FXML
    private void initialize() {
        // Enter en cualquiera de los dos campos envia el formulario.
        txtCorreo.setOnAction(evento -> alIniciarSesion());
        txtContrasena.setOnAction(evento -> alIniciarSesion());
    }

    @Override
    public void alMostrar() {
        // Si se llego aqui por cerrar sesion, el estado anterior ya no sirve.
        sesion.cerrar();
        ocultarMensaje(lblMensaje);
        txtCorreo.requestFocus();
    }

    @FXML
    private void alIniciarSesion() {
        try {
            Usuario usuario = servicios.autenticacion()
                    .iniciarSesion(txtCorreo.getText(), txtContrasena.getText());
            sesion.iniciar(usuario);
            servicios.citas().generarCitasDeEjemplo(usuario, servicios.doctores().listarTodos());
            navegador.irLimpiando(Vista.INICIO);
        } catch (ValidacionException e) {
            mostrarError(lblMensaje, e.getMessage());
        }
    }

    @FXML
    private void alIrARegistro() {
        navegador.ir(Vista.REGISTRO);
    }
}
