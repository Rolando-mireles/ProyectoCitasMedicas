package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.componentes.Aviso;
import com.mycompany.proyectocitasmedicas.modelo.Preferencias;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.util.Dialogos;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Preferencias de aviso del paciente y datos de la instalacion.
 */
public class ConfiguracionControlador extends ControladorBase {

    @FXML
    private CheckBox chkRecordatorios;
    @FXML
    private CheckBox chkPorConfirmar;
    @FXML
    private CheckBox chkPorCalificar;
    @FXML
    private FlowPane contenedorHoras;
    @FXML
    private Label lblRutaBd;
    @FXML
    private Label lblMensaje;

    private Preferencias preferencias;

    @Override
    public void alMostrar() {
        if (!exigirSesion()) {
            return;
        }
        preferencias = servicios.expediente().obtenerPreferencias(usuarioActual());

        chkRecordatorios.setSelected(preferencias.isRecordatoriosActivos());
        chkPorConfirmar.setSelected(preferencias.isAvisarPorConfirmar());
        chkPorCalificar.setSelected(preferencias.isAvisarPorCalificar());

        // Sin recordatorios activos, elegir anticipacion no tiene sentido.
        contenedorHoras.disableProperty().bind(chkRecordatorios.selectedProperty().not());

        pintarHoras();
        lblRutaBd.setText(rutaDeLaBaseDeDatos().toString());
        ocultarMensaje(lblMensaje);
    }

    private Path rutaDeLaBaseDeDatos() {
        String personalizada = System.getProperty("medicita.db");
        if (personalizada != null && !personalizada.isBlank()) {
            return Paths.get(personalizada).toAbsolutePath();
        }
        return Paths.get(System.getProperty("user.dir"), "medicita.db").toAbsolutePath();
    }

    private void pintarHoras() {
        contenedorHoras.getChildren().clear();
        for (int horas : Preferencias.HORAS_DISPONIBLES) {
            Button chip = new Button(etiquetaDe(horas));
            chip.getStyleClass().add("chip-filtro");
            if (horas == preferencias.getHorasAnticipacion()) {
                chip.getStyleClass().add("chip-filtro-activo");
            }
            chip.setOnAction(evento -> {
                preferencias.setHorasAnticipacion(horas);
                pintarHoras();
            });
            contenedorHoras.getChildren().add(chip);
        }
    }

    private String etiquetaDe(int horas) {
        if (horas % 24 == 0) {
            int dias = horas / 24;
            return dias == 1 ? "1 dia" : dias + " dias";
        }
        return horas + " horas";
    }

    @FXML
    private void alGuardar() {
        preferencias.setRecordatoriosActivos(chkRecordatorios.isSelected());
        preferencias.setAvisarPorConfirmar(chkPorConfirmar.isSelected());
        preferencias.setAvisarPorCalificar(chkPorCalificar.isSelected());
        servicios.expediente().guardarPreferencias(preferencias);

        navegador.volver();
        Aviso.exito("Preferencias guardadas · recordatorio " + preferencias.describirAnticipacion());
    }

    @FXML
    private void alBorrarNotificaciones() {
        if (!Dialogos.confirmar("Borrar notificaciones",
                "¿Borrar todos tus avisos? Los que sigan aplicando se volveran a generar.")) {
            return;
        }
        servicios.notificaciones().borrarTodas(usuarioActual());
        Aviso.informacion("Notificaciones borradas");
    }
}
