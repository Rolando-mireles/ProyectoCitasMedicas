package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.componentes.Aviso;
import com.mycompany.proyectocitasmedicas.componentes.Icono;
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
    /** Gemelo visible del campo de contrasena, para el boton del ojo. */
    @FXML
    private TextField txtContrasenaVisible;
    @FXML
    private Icono iconoOjo;
    @FXML
    private Label lblMensaje;

    private boolean contrasenaVisible;

    @FXML
    private void initialize() {
        // Los dos campos de contrasena comparten el mismo texto: solo cambia
        // cual de ellos se ve.
        txtContrasenaVisible.textProperty().bindBidirectional(txtContrasena.textProperty());

        txtCorreo.setOnAction(evento -> alIniciarSesion());
        txtContrasena.setOnAction(evento -> alIniciarSesion());
        txtContrasenaVisible.setOnAction(evento -> alIniciarSesion());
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

            // Las citas cuya hora ya paso se cierran solas, para que el paciente
            // no vea como "confirmada" una consulta de la semana pasada.
            int cerradas = servicios.citas().cerrarCitasVencidas(usuario);

            // Y con el estado ya al dia se generan los avisos que correspondan.
            servicios.notificaciones().darLaBienvenida(usuario);
            servicios.notificaciones().generar(usuario,
                    servicios.citas().listarPorPaciente(usuario),
                    servicios.expediente().obtenerPreferencias(usuario));

            navegador.irLimpiando(Vista.INICIO);
            Aviso.exito("Bienvenido de vuelta, " + usuario.getNombre());
            if (cerradas > 0) {
                Aviso.informacion(cerradas == 1
                        ? "Una cita paso a tu historial"
                        : cerradas + " citas pasaron a tu historial");
            }
        } catch (ValidacionException e) {
            mostrarError(lblMensaje, e.getMessage());
        }
    }

    @FXML
    private void alAlternarContrasena() {
        contrasenaVisible = !contrasenaVisible;

        txtContrasena.setVisible(!contrasenaVisible);
        txtContrasena.setManaged(!contrasenaVisible);
        txtContrasenaVisible.setVisible(contrasenaVisible);
        txtContrasenaVisible.setManaged(contrasenaVisible);

        iconoOjo.setTipo(contrasenaVisible ? Icono.Tipo.OJO_TACHADO : Icono.Tipo.OJO);
    }

    @FXML
    private void alIrARegistro() {
        navegador.ir(Vista.REGISTRO);
    }

    @FXML
    private void alRecuperar() {
        navegador.ir(Vista.RECUPERAR);
    }
}
