package com.mycompany.proyectocitasmedicas.util;

import com.mycompany.proyectocitasmedicas.navegacion.Navegador;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.stage.Stage;

import java.util.Optional;

/**
 * Alertas de la aplicacion, ya vestidas con la hoja de estilos para que no
 * desentonen con las pantallas.
 */
public final class Dialogos {

    private Dialogos() {
    }

    public static void informacion(String titulo, String mensaje) {
        mostrar(Alert.AlertType.INFORMATION, titulo, mensaje);
    }

    public static void error(String titulo, String mensaje) {
        mostrar(Alert.AlertType.ERROR, titulo, mensaje);
    }

    /** Pregunta si/no. Devuelve true solo si el usuario acepta. */
    public static boolean confirmar(String titulo, String mensaje) {
        Alert alerta = crear(Alert.AlertType.CONFIRMATION, titulo, mensaje);
        alerta.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.YES;
    }

    private static void mostrar(Alert.AlertType tipo, String titulo, String mensaje) {
        crear(tipo, titulo, mensaje).showAndWait();
    }

    private static Alert crear(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);

        Stage duenio = Navegador.getInstancia().getEscenario();
        if (duenio != null) {
            alerta.initOwner(duenio);
            DialogPane panel = alerta.getDialogPane();
            panel.getStylesheets().addAll(duenio.getScene().getStylesheets());
            panel.getStyleClass().add("dialogo");
        }
        return alerta;
    }
}
