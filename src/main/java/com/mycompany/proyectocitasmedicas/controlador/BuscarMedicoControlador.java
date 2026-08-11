package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.componentes.TarjetaDoctor;
import com.mycompany.proyectocitasmedicas.modelo.Doctor;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Catalogo de medicos con buscador. Elegir uno arranca el flujo de agendado.
 */
public class BuscarMedicoControlador extends ControladorBase {

    @FXML
    private TextField txtBuscar;
    @FXML
    private VBox contenedorDoctores;
    @FXML
    private Label lblSinResultados;

    @FXML
    private void initialize() {
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> pintarDoctores(nuevo));
    }

    @Override
    public void alMostrar() {
        if (!exigirSesion()) {
            return;
        }
        pintarDoctores(txtBuscar.getText());
    }

    private void pintarDoctores(String filtro) {
        List<Doctor> encontrados = servicios.doctores().buscar(filtro);

        contenedorDoctores.getChildren().clear();
        for (Doctor doctor : encontrados) {
            contenedorDoctores.getChildren().add(new TarjetaDoctor(doctor, this::alElegirDoctor));
        }

        boolean vacio = encontrados.isEmpty();
        lblSinResultados.setVisible(vacio);
        lblSinResultados.setManaged(vacio);
    }

    private void alElegirDoctor(Doctor doctor) {
        sesion.iniciarAgendado(doctor);
        navegador.ir(Vista.SELECCIONAR_FECHA);
    }
}
