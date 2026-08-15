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
    private BarraInferiorControlador barraController;

    @FXML
    private TextField txtBuscar;
    @FXML
    private FlowPane contenedorFiltros;
    @FXML
    private VBox contenedorCitas;
    @FXML
    private VBox cajaVacia;
    @FXML
    private Label lblTituloVacio;
    @FXML
    private Label lblDetalleVacio;

    /** null significa "todas". */
    private EstadoCita filtroEstado;

    @FXML
    private void initialize() {
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> pintarCitas());
    }

    @Override
    public void alMostrar() {
        if (!exigirSesion()) {
            return;
        }
        barraController.marcarActiva(Vista.MIS_CITAS);
        crearFiltros();
        pintarCitas();
    }

    private void crearFiltros() {
        List<Cita> todas = servicios.citas().listarPorPaciente(usuarioActual());

        contenedorFiltros.getChildren().clear();
        contenedorFiltros.getChildren().add(crearChip("Todas", null, todas.size()));
        for (EstadoCita estado : EstadoCita.values()) {
            contenedorFiltros.getChildren().add(
                    crearChip(estado.getEtiqueta(), estado, contar(todas, estado)));
        }
    }

    private int contar(List<Cita> citas, EstadoCita estado) {
        int total = 0;
        for (Cita cita : citas) {
            if (cita.getEstado() == estado) {
                total++;
            }
        }
        return total;
    }

    private Button crearChip(String texto, EstadoCita estado, int cuantas) {
        Button chip = new Button(texto + " (" + cuantas + ")");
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
        cajaVacia.setVisible(vacio);
        cajaVacia.setManaged(vacio);
        if (vacio) {
            boolean filtrando = filtroEstado != null || !txtBuscar.getText().isBlank();
            lblTituloVacio.setText(filtrando ? "Sin coincidencias" : "No tienes citas");
            lblDetalleVacio.setText(filtrando
                    ? "Prueba con otro texto o quita el filtro de estado."
                    : "Agenda tu primera consulta cuando quieras.");
        }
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
}
