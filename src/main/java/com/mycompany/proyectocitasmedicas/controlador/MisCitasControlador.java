package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.componentes.TarjetaCita;
import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.modelo.EstadoCita;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Listado de las citas del paciente, con buscador por texto y filtro por
 * estado. Cada tarjeta abre el detalle.
 */
public class MisCitasControlador extends ControladorBase {

    @FXML
    private TextField txtBuscar;
    @FXML
    private FlowPane contenedorFiltros;
    @FXML
    private VBox contenedorCitas;
    @FXML
    private Label lblSinCitas;

    /** null significa "Todas". */
    private EstadoCita filtroEstado;

    @FXML
    private void initialize() {
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> pintarCitas());
        crearFiltros();
    }

    @Override
    public void alMostrar() {
        if (!exigirSesion()) {
            return;
        }
        pintarCitas();
    }

    private void crearFiltros() {
        contenedorFiltros.getChildren().clear();
        contenedorFiltros.getChildren().add(crearChipFiltro("Todas", null));
        contenedorFiltros.getChildren().add(crearChipFiltro("Pendientes", EstadoCita.PENDIENTE));
        contenedorFiltros.getChildren().add(crearChipFiltro("Confirmadas", EstadoCita.CONFIRMADA));
        contenedorFiltros.getChildren().add(crearChipFiltro("Canceladas", EstadoCita.CANCELADA));
    }

    private Button crearChipFiltro(String texto, EstadoCita estado) {
        Button chip = new Button(texto);
        chip.getStyleClass().add("chip-filtro");
        if (estado == filtroEstado) {
            chip.getStyleClass().add("chip-filtro-activo");
        }
        chip.setOnAction(evento -> {
            filtroEstado = estado;
            crearFiltros();
            pintarCitas();
        });
        return chip;
    }

    private void pintarCitas() {
        List<Cita> citas = filtrar(servicios.citas().buscar(usuarioActual(), txtBuscar.getText()));

        contenedorCitas.getChildren().clear();
        for (Cita cita : citas) {
            contenedorCitas.getChildren().add(new TarjetaCita(cita, this::alAbrirDetalle));
        }

        boolean vacio = citas.isEmpty();
        lblSinCitas.setVisible(vacio);
        lblSinCitas.setManaged(vacio);
    }

    private List<Cita> filtrar(List<Cita> citas) {
        if (filtroEstado == null) {
            return citas;
        }
        List<Cita> resultado = new ArrayList<>();
        for (Cita cita : citas) {
            if (cita.getEstado() == filtroEstado) {
                resultado.add(cita);
            }
        }
        return resultado;
    }

    private void alAbrirDetalle(Cita cita) {
        sesion.setCitaSeleccionada(cita);
        navegador.ir(Vista.DETALLE_CITA);
    }

    @FXML
    private void alAgendarNueva() {
        sesion.limpiarBorrador();
        navegador.ir(Vista.BUSCAR_MEDICO);
    }
}
