package com.mycompany.proyectocitasmedicas;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        
        Label lblTitulo = new Label("Inicio de Sesión - Pacientes");
        lblTitulo.setStyle("-fx-font-size: 30pt; -fx-font-weight: bold;");

        
        Label lblUsuario = new Label("Correo electrónico:");
        TextField txtUsuario = new TextField();
        txtUsuario.setPromptText("ejemplo@correo.com");
        txtUsuario.setMaxWidth(350);

        
        Label lblPassword = new Label("Contraseña:");
        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("*********");
        txtPassword.setMaxWidth(350);

        
        Button btnIngresar = new Button("Iniciar Sesión");
        btnIngresar.setStyle("-fx-background-color: #003366; -fx-text-fill: white; -fx-padding: 10px 20px; -fx-font-size: 14pt;");

        
        Label lblMensaje = new Label("");

        
        btnIngresar.setOnAction(e -> {
            if (txtUsuario.getText().isEmpty() || txtPassword.getText().isEmpty()) {
                lblMensaje.setText("⚠️ Error: Por favor complete todos los campos requeridos.");
                lblMensaje.setStyle("-fx-text-fill: #D32F2F; -fx-font-weight: bold; -fx-font-size: 14pt;");
            } else {
                lblMensaje.setText("✓ Inicio de sesión exitoso");
                lblMensaje.setStyle("-fx-text-fill: #2E7D32; -fx-font-weight: bold; -fx-font-size: 14pt;");
            }
        });

        
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.getChildren().addAll(lblTitulo, lblUsuario, txtUsuario, lblPassword, txtPassword, btnIngresar, lblMensaje);

        
        Scene scene = new Scene(root, 600, 500);
        
        try {
            String cssPath = getClass().getResource("styles.css").toExternalForm();
            scene.getStylesheets().add(cssPath);
        } catch (Exception e) {
            System.out.println("No se encontró styles.css, ejecutando con estilos por defecto.");
        }

        stage.setTitle("Sistema de Citas Médicas");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}