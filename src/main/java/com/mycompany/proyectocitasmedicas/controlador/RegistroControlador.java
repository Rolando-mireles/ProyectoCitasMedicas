package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.componentes.Aviso;
import com.mycompany.proyectocitasmedicas.modelo.Usuario;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import com.mycompany.proyectocitasmedicas.servicio.ValidacionException;
import com.mycompany.proyectocitasmedicas.util.Validaciones;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;

import java.util.List;

/**
 * Alta de un paciente nuevo. Si el registro sale bien deja la sesion iniciada
 * para no obligar a escribir las credenciales otra vez.
 */
public class RegistroControlador extends ControladorBase {

    private static final String[] LEYENDAS_FUERZA = {
            "Usa al menos 6 caracteres con una letra y un numero",
            "Contrasena debil",
            "Contrasena aceptable",
            "Contrasena buena",
            "Contrasena muy segura"
    };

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
    private Label lblFuerza;
    @FXML
    private Region barra1;
    @FXML
    private Region barra2;
    @FXML
    private Region barra3;
    @FXML
    private Region barra4;

    private List<Region> barras;

    @FXML
    private void initialize() {
        barras = List.of(barra1, barra2, barra3, barra4);

        soloDigitos(txtTelefono, 10);
        txtContrasena.textProperty().addListener((obs, anterior, nuevo) -> pintarFuerza(nuevo));
        txtConfirmacion.setOnAction(evento -> alRegistrar());
        pintarFuerza("");
    }

    /** Deja escribir solo numeros y corta al llegar al maximo. */
    private void soloDigitos(TextField campo, int maximo) {
        campo.textProperty().addListener((obs, anterior, nuevo) -> {
            String limpio = nuevo.replaceAll("\\D", "");
            if (limpio.length() > maximo) {
                limpio = limpio.substring(0, maximo);
            }
            if (!limpio.equals(nuevo)) {
                campo.setText(limpio);
            }
        });
    }

    /** Pinta el medidor de seguridad conforme el usuario escribe. */
    private void pintarFuerza(String contrasena) {
        int fuerza = Validaciones.fuerzaContrasena(contrasena);

        for (int i = 0; i < barras.size(); i++) {
            Region barra = barras.get(i);
            barra.getStyleClass().removeIf(clase -> clase.startsWith("medidor-"));
            if (i < fuerza) {
                barra.getStyleClass().add("medidor-" + fuerza);
            }
        }
        lblFuerza.setText(LEYENDAS_FUERZA[fuerza]);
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
            servicios.notificaciones().darLaBienvenida(usuario);
            navegador.irLimpiando(Vista.INICIO);
            Aviso.exito("Cuenta creada. Bienvenido, " + usuario.getNombre());
        } catch (ValidacionException e) {
            mostrarError(lblMensaje, e.getMessage());
        }
    }
}
