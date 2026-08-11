package com.mycompany.proyectocitasmedicas;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;  
import javafx.scene.layout.HBox;      
import javafx.scene.layout.Priority;   
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class App extends Application {

    private Stage primaryStage;
    private Scene loginScene;
    private Scene registroScene;
    private Scene dashboardScene;
    private String nombreUsuarioLogueado = "Paciente"; 
    private Label lblBienvenida;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        
        this.loginScene = crearPantallaLogin();
        this.registroScene = crearPantallaRegistro();
        this.dashboardScene = crearPantallaDashboard();

        
        aplicarEstilo(loginScene);
        aplicarEstilo(registroScene);
        aplicarEstilo(dashboardScene);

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
                primaryStage.setScene(dashboardScene);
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
        ScrollPane scrollPane = new ScrollPane(layout);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);

        return new Scene(layout, 700, 600);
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

        
        Hyperlink linkVolver = new Hyperlink("← Volver al Inicio de Sesión");
        linkVolver.setStyle("-fx-font-size: 14pt; -fx-text-fill: #003366;");

        linkVolver.setOnAction(e -> {
            lblMensaje.setText("");
            primaryStage.setScene(loginScene);
        });

        btnRegistrar.setOnAction(e -> {
    String nombre = txtNombre.getText().trim();
    String apellido = txtApellido.getText().trim(); 
    String correo = txtCorreo.getText().trim();
    String password = txtPassword.getText().trim();

    
    if (nombre.isEmpty() || apellido.isEmpty() || correo.isEmpty() || password.isEmpty()) {
        lblMensaje.setText("⚠️ Error: Todos los campos son obligatorios.");
        lblMensaje.setStyle("-fx-text-fill: #D32F2F; -fx-font-weight: bold; -fx-font-size: 14pt;");
    } else if (!validarCorreo(correo)) {
        
        lblMensaje.setText("⚠️ Error: Ingrese un correo con un dominio válido (Gmail, Outlook, UPV, etc.)");
        lblMensaje.setStyle("-fx-text-fill: #D32F2F; -fx-font-weight: bold; -fx-font-size: 14pt;");
    } else {
        nombreUsuarioLogueado = nombre + " " + apellido;
        lblBienvenida.setText("Bienvenido, " + nombreUsuarioLogueado);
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
        ScrollPane scrollPane = new ScrollPane(layout);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);

        return new Scene(layout, 700, 650);
    }
    
    // PANTALLA DASHBOARD
    private Scene crearPantallaDashboard() {
        // Cabecera
        lblBienvenida = new Label("Bienvenido, "+ nombreUsuarioLogueado);
        lblBienvenida.setStyle("-fx-font-size: 18pt; -fx-font-weight: bold; -fx-text-fill: #003366;");

        Button btnCerrarSesion = new Button("Cerrar Sesión");
        btnCerrarSesion.setStyle("-fx-background-color: #D32F2F; -fx-text-fill: white; -fx-font-size: 12pt; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-padding: 8 15;");
        btnCerrarSesion.setOnAction(e -> primaryStage.setScene(loginScene));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(10, lblBienvenida, spacer, btnCerrarSesion);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15, 25, 15, 25));
        header.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E0E0E0; -fx-border-width: 0 0 2 0;");

        // resumen de próxima cita
        Label lblTituloSeccion = new Label("Próxima Cita Médica");
        lblTituloSeccion.setStyle("-fx-font-size: 16pt; -fx-font-weight: bold; -fx-text-fill: #003366;");

        Label lblDetalleCita = new Label("🩺 Dr. Carlos Mendoza — Medicina General\n📅 Fecha: 15 de Octubre, 2026 | ⏰ 10:00 AM\n📍 Consultorio 204");
        lblDetalleCita.setStyle("-fx-font-size: 13pt; -fx-text-fill: #333333; -fx-line-spacing: 5px;");

        VBox tarjetaProximaCita = new VBox(10, lblTituloSeccion, lblDetalleCita);
        tarjetaProximaCita.setPadding(new Insets(20));
        tarjetaProximaCita.setStyle("-fx-background-color: #E8F0FE; -fx-background-radius: 12px; -fx-border-color: #B6D0E2; -fx-border-radius: 12px;");
        tarjetaProximaCita.setMaxWidth(650);

        // opciones del menú
        Button btnBuscarMedico = crearBotonMenu("🔍 Buscar Médico", "Consulta especialistas y disponibilidad");
        Button btnAgendarCita = crearBotonMenu("📅 Agendar Cita", "Reserva una nueva atención médica");
        Button btnMisCitas = crearBotonMenu("📋 Mis Citas", "Revisa, reagenda o cancela tus citas");
        Button btnHistorial = crearBotonMenu("👤 Mi Perfil e Historial", "Consulta tus datos y diagnósticos");

        GridPane gridOpciones = new GridPane();
        gridOpciones.setHgap(20);
        gridOpciones.setVgap(20);
        gridOpciones.setAlignment(Pos.CENTER);

        gridOpciones.add(btnBuscarMedico, 0, 0);
        gridOpciones.add(btnAgendarCita, 1, 0);
        gridOpciones.add(btnMisCitas, 0, 1);
        gridOpciones.add(btnHistorial, 1, 1);

        VBox contenidoCentral = new VBox(25, tarjetaProximaCita, gridOpciones);
        contenidoCentral.setAlignment(Pos.TOP_CENTER);
        contenidoCentral.setPadding(new Insets(30));

        ScrollPane scrollPane = new ScrollPane(contenidoCentral);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);

        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(scrollPane);

        return new Scene(root, 750, 650);
    }

    // crear botones grandes
    private Button crearBotonMenu(String titulo, String descripcion) {
        Label lblTitulo = new Label(titulo);
        lblTitulo.setStyle("-fx-font-size: 15pt; -fx-font-weight: bold; -fx-text-fill: #003366;");

        Label lblSubtitulo = new Label(descripcion);
        lblSubtitulo.setStyle("-fx-font-size: 11pt; -fx-text-fill: #555555;");
        lblSubtitulo.setWrapText(true);

        VBox boxTexto = new VBox(5, lblTitulo, lblSubtitulo);
        boxTexto.setAlignment(Pos.CENTER_LEFT);

        Button button = new Button();
        button.setGraphic(boxTexto);
        button.setPrefSize(290, 100);
        button.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #CCCCCC; -fx-border-radius: 10px; -fx-background-radius: 10px; -fx-cursor: hand;");

        button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: #F0F7FF; -fx-border-color: #003366; -fx-border-radius: 10px; -fx-background-radius: 10px; -fx-cursor: hand;"));
        button.setOnMouseExited(e -> button.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #CCCCCC; -fx-border-radius: 10px; -fx-background-radius: 10px; -fx-cursor: hand;"));

        return button;
    }

    private boolean validarCorreo(String correo) {
    String regex = "^[A-Za-z0-9._%+-]+@(gmail\\.com|outlook\\.com|hotmail\\.com|yahoo\\.com|upv\\.edu\\.mx|.*\\.edu\\.mx)$";
    return correo != null && correo.matches(regex);
}

    private void aplicarEstilo(Scene scene) {
        try {
            String cssPath = getClass().getResource("styles.css").toExternalForm();
            scene.getStylesheets().add(cssPath);
        } catch (Exception e) {
           
        }
    }

    public static void main(String[] args) {
        launch();
    }
}