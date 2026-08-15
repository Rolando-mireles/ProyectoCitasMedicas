package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.componentes.TarjetaDoctor;
import com.mycompany.proyectocitasmedicas.modelo.Doctor;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Catalogo de medicos con buscador por texto y filtro por especialidad.
 * Elegir uno abre su ficha.
 */
public class BuscarMedicoControlador extends ControladorBase {

    @FXML
    private BarraInferiorControlador barraController;

    @FXML
    private TextField txtBuscar;
    @FXML
    private FlowPane contenedorEspecialidades;
    @FXML
    private VBox contenedorDoctores;
    @FXML
    private VBox cajaSinResultados;
    @FXML
    private Label lblResumen;

    /** null significa "todas las especialidades". */
    private String especialidadElegida;

    @FXML
    private void initialize() {
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> pintarDoctores());
    }

    @Override
    public void alMostrar() {
        if (!exigirSesion()) {
            return;
        }
        barraController.marcarActiva(null);
        // Si se llego desde el catalogo, el filtro ya viene elegido.
        especialidadElegida = sesion.getEspecialidadElegida();
        pintarEspecialidades();
        pintarDoctores();
    }

    private void pintarEspecialidades() {
        contenedorEspecialidades.getChildren().clear();
        contenedorEspecialidades.getChildren().add(crearChip("Todas", null));
        for (String especialidad : servicios.doctores().listarEspecialidades()) {
            contenedorEspecialidades.getChildren().add(crearChip(especialidad, especialidad));
        }
    }

    private Button crearChip(String texto, String especialidad) {
        Button chip = new Button(texto);
        chip.getStyleClass().add("chip-filtro");
        if (java.util.Objects.equals(especialidad, especialidadElegida)) {
            chip.getStyleClass().add("chip-filtro-activo");
        }
        chip.setOnAction(evento -> {
            especialidadElegida = especialidad;
            sesion.setEspecialidadElegida(especialidad);
            pintarEspecialidades();
            pintarDoctores();
        });
        return chip;
    }

    private void pintarDoctores() {
        List<Doctor> encontrados = servicios.doctores().buscar(txtBuscar.getText(), especialidadElegida);

        contenedorDoctores.getChildren().clear();
        for (Doctor doctor : encontrados) {
            contenedorDoctores.getChildren().add(new TarjetaDoctor(doctor, this::alElegirDoctor));
        }

        boolean vacio = encontrados.isEmpty();
        cajaSinResultados.setVisible(vacio);
        cajaSinResultados.setManaged(vacio);
        lblResumen.setVisible(!vacio);
        lblResumen.setManaged(!vacio);
        lblResumen.setText(encontrados.size() == 1
                ? "1 medico disponible"
                : encontrados.size() + " medicos disponibles");
    }

    private void alElegirDoctor(Doctor doctor) {
        sesion.setDoctorConsultado(doctor);
        navegador.ir(Vista.PERFIL_DOCTOR);
    }
}
