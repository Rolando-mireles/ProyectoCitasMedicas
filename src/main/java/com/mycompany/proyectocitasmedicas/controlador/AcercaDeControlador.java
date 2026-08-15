package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.componentes.Avatar;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Informacion del proyecto: version, equipo y tecnologias empleadas.
 */
public class AcercaDeControlador extends ControladorBase {

    private static final String VERSION = "1.0";

    /**
     * Integrantes del equipo: nombre, area de la que se encargo e iniciales del
     * avatar. Las iniciales van explicitas porque derivarlas del nombre no
     * funciona bien con apodos.
     */
    private static final List<String[]> EQUIPO = List.of(
            new String[]{"Koki Carrizales", "Interfaz y experiencia de usuario", "KC"},
            new String[]{"La Cabra Mireles", "Backend, base de datos y reglas de negocio", "CM"});

    @FXML
    private Label lblVersion;
    @FXML
    private Label lblJava;
    @FXML
    private VBox contenedorEquipo;
    @FXML
    private Label lblEstadisticas;

    @Override
    public void alMostrar() {
        lblVersion.setText("Version " + VERSION + " · Equipo 7");
        lblJava.setText("Java " + System.getProperty("java.version"));
        pintarEquipo();
        pintarEstadisticas();
    }

    private void pintarEquipo() {
        contenedorEquipo.getChildren().clear();
        for (int i = 0; i < EQUIPO.size(); i++) {
            if (i > 0) {
                contenedorEquipo.getChildren().add(new Separator());
            }
            contenedorEquipo.getChildren().add(construirIntegrante(EQUIPO.get(i)));
        }
    }

    private HBox construirIntegrante(String[] integrante) {
        Label nombre = new Label(integrante[0]);
        nombre.getStyleClass().add("dato");

        Label rol = new Label(integrante[1]);
        rol.getStyleClass().add("texto-tenue");
        rol.setWrapText(true);

        VBox textos = new VBox(2, nombre, rol);
        HBox.setHgrow(textos, Priority.ALWAYS);

        HBox fila = new HBox(12, new Avatar(integrante[2], integrante[0]), textos);
        fila.setAlignment(Pos.CENTER_LEFT);
        fila.setPadding(new Insets(14, 16, 14, 16));
        return fila;
    }

    /** Numeros del propio sistema, calculados en vivo. */
    private void pintarEstadisticas() {
        int pantallas = Vista.values().length;
        int medicos = servicios.doctores().listarTodos().size();
        int especialidades = servicios.doctores().listarEspecialidades().size();
        lblEstadisticas.setText(pantallas + " pantallas · " + especialidades
                + " especialidades · " + medicos + " medicos en el cuadro basico");
    }
}
