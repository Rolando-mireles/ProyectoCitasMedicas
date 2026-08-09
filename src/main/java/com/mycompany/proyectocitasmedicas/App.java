package com.mycompany.proyectocitasmedicas;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class App extends Application {

    private Stage primaryStage;
    private Scene loginScene;
    private Scene registroScene;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        
        this.loginScene = crearPantallaLogin();
        this.registroScene = crearPantallaRegistro();

        
        aplicarEstilo(loginScene);
        aplicarEstilo(registroScene);

        stage.setTitle("Sistema de Citas Médicas");
        stage.setScene(loginScene);
        stage.show();
    }

    //primer pantalla
    private Scene crearPantallaLogin() {
        Label lblTitulo = new Label("Inicio de Sesión - Pacientes");
        lblTitulo.setStyle("-fx-font-size: 20pt; -fx-font-weight: bold;");

        Label lblUsuario = new Label("Correo electrónico:");
        TextField txtUsuario = new TextField();
        txtUsuario.setPromptText("ejemplo@gmail.com");
        txtUsuario.setMaxWidth(350);

        Label lblPassword = new Label("Contraseña:");
        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Ej. ******** ");
        txtPassword.setMaxWidth(350);

        Button btnIngresar = new Button("Iniciar Sesión");
        btnIngresar.setStyle("-fx-background-color: #003366; -fx-text-fill: white; -fx-padding: 10px 20px; -fx-font-size: 14pt; -fx-font-weight: bold;");

        Label lblMensaje = new Label("");

        // Enlace
        Label lblSinCuenta = new Label("¿No tienes una cuenta?");
        Hyperlink linkRegistro = new Hyperlink("Regístrate aquí");
        linkRegistro.setStyle("-fx-font-size: 14pt; -fx-text-fill: #003366; -fx-font-weight: bold;");

        // "Regístrate aquí"
        linkRegistro.setOnAction(e -> {
            lblMensaje.setText("");
            primaryStage.setScene(registroScene);
        });

        // validaciones
        btnIngresar.setOnAction(e -> {
            String correo = txtUsuario.getText().trim();
            String password = txtPassword.getText().trim();

            if (correo.isEmpty() || password.isEmpty()) {
                lblMensaje.setText("⚠️ Error: Por favor complete todos los campos requeridos.");
                lblMensaje.setStyle("-fx-text-fill: #D32F2F; -fx-font-weight: bold; -fx-font-size: 14pt;");
            } else if (!validarCorreo(correo)) {
                
                lblMensaje.setText("⚠️ Error: Ingrese un correo válido que termine en @gmail.com");
                lblMensaje.setStyle("-fx-text-fill: #D32F2F; -fx-font-weight: bold; -fx-font-size: 14pt;");
            } else {
                lblMensaje.setText("✓ Inicio de sesión exitoso");
                lblMensaje.setStyle("-fx-text-fill: #2E7D32; -fx-font-weight: bold; -fx-font-size: 14pt;");
            }
        });

        VBox layout = new VBox(12);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));
        layout.getChildren().addAll(
                lblTitulo,
                lblUsuario, txtUsuario,
                lblPassword, txtPassword,
                btnIngresar,
                lblMensaje,
                lblSinCuenta, linkRegistro
        );

        return new Scene(layout, 600, 550);
    }

    //REGISTRO
   
    private Scene crearPantallaRegistro() {
        Label lblTitulo = new Label("Registro de Nuevo Paciente");
        lblTitulo.setStyle("-fx-font-size: 20pt; -fx-font-weight: bold;");

        Label lblNombre = new Label("Nombre(s):");
        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Ej. Maria");
        txtNombre.setMaxWidth(350);
        
        Label lblApellido = new Label("Apellidos:");
        TextField txtApellido = new TextField();
        txtApellido.setPromptText("Ej. López Pérez");
        txtApellido.setMaxWidth(350);

        Label lblCorreo = new Label("Correo electrónico:");
        TextField txtCorreo = new TextField();
        txtCorreo.setPromptText("Ej. usuario@gmail.com");
        txtCorreo.setMaxWidth(350);

        Label lblPassword = new Label("Contraseña:");
        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Ej. *******");
        txtPassword.setMaxWidth(350);

        Button btnRegistrar = new Button("Crear Cuenta");
        btnRegistrar.setStyle("-fx-background-color: #2E7D32; -fx-text-fill: white; -fx-padding: 10px 20px; -fx-font-size: 14pt; -fx-font-weight: bold;");

        Label lblMensaje = new Label("");

        // Enlace para volver a la primera
        Hyperlink linkVolver = new Hyperlink("← Volver al Inicio de Sesión");
        linkVolver.setStyle("-fx-font-size: 14pt; -fx-text-fill: #003366;");

        linkVolver.setOnAction(e -> {
            lblMensaje.setText("");
            primaryStage.setScene(loginScene);
        });

        btnRegistrar.setOnAction(e -> {
    String nombre = txtNombre.getText().trim();
    String apellido = txtApellido.getText().trim(); // Cambio a minúscula por convención
    String correo = txtCorreo.getText().trim();
    String password = txtPassword.getText().trim();

    // 1. Se agrega 'apellido.isEmpty()' a la validación de campos obligatorios
    if (nombre.isEmpty() || apellido.isEmpty() || correo.isEmpty() || password.isEmpty()) {
        lblMensaje.setText("⚠️ Error: Todos los campos son obligatorios.");
        lblMensaje.setStyle("-fx-text-fill: #D32F2F; -fx-font-weight: bold; -fx-font-size: 14pt;");
    } else if (!validarCorreo(correo)) {
        // 2. Mensaje actualizado para reflejar los diferentes dominios soportados
        lblMensaje.setText("⚠️ Error: Ingrese un correo con un dominio válido (Gmail, Outlook, UPV, etc.)");
        lblMensaje.setStyle("-fx-text-fill: #D32F2F; -fx-font-weight: bold; -fx-font-size: 14pt;");
    } else {
        lblMensaje.setText("✓ Registro exitoso. Ya puedes iniciar sesión.");
        lblMensaje.setStyle("-fx-text-fill: #2E7D32; -fx-font-weight: bold; -fx-font-size: 14pt;");
    }
});

        VBox layout = new VBox(10);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));
        layout.getChildren().addAll(
                lblTitulo,
                lblNombre, txtNombre,
                lblApellido, txtApellido,
                lblCorreo, txtCorreo,
                lblPassword, txtPassword,
                btnRegistrar,
                lblMensaje,
                linkVolver
        );

        return new Scene(layout, 600, 600);
    }

    private boolean validarCorreo(String correo) {
    // Acepta gmail, outlook, hotmail, yahoo, upv y dominios institucionales/educativos
    String regex = "^[A-Za-z0-9._%+-]+@(gmail\\.com|outlook\\.com|hotmail\\.com|yahoo\\.com|upv\\.edu\\.mx|.*\\.edu\\.mx)$";
    return correo != null && correo.matches(regex);
}

    private void aplicarEstilo(Scene scene) {
        try {
            String cssPath = getClass().getResource("styles.css").toExternalForm();
            scene.getStylesheets().add(cssPath);
        } catch (Exception e) {
            // Manejo silencioso si no encuentra styles.css
        }
    }

    public static void main(String[] args) {
        launch();
    }
}