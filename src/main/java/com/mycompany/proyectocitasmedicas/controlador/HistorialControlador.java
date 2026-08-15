package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.componentes.Avatar;
import com.mycompany.proyectocitasmedicas.componentes.Estrellas;
import com.mycompany.proyectocitasmedicas.componentes.Icono;
import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.modelo.EstadoCita;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import com.mycompany.proyectocitasmedicas.util.Formatos;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Expediente del paciente: las consultas ya cerradas, con las notas que dejo el
 * medico y la calificacion que el paciente le dio.
 */
public class HistorialControlador extends ControladorBase {

    @FXML
    private BarraInferiorControlador barraController;

    @FXML
    private Label lblResumen;
    @FXML
    private TextField txtBuscar;
    @FXML
    private VBox contenedorHistorial;
    @FXML
    private VBox cajaVacia;

    @FXML
    private void initialize() {
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> pintarHistorial());
    }

    @Override
    public void alMostrar() {
        if (!exigirSesion()) {
            return;
        }
        barraController.marcarActiva(Vista.HISTORIAL);
        pintarHistorial();
    }

    private void pintarHistorial() {
        List<Cita> historial = filtrar(servicios.citas().listarHistorial(usuarioActual()));

        contenedorHistorial.getChildren().clear();
        for (Cita cita : historial) {
            contenedorHistorial.getChildren().add(construirEntrada(cita));
        }

        boolean vacio = historial.isEmpty();
        cajaVacia.setVisible(vacio);
        cajaVacia.setManaged(vacio);

        int atendidas = 0;
        for (Cita cita : servicios.citas().listarHistorial(usuarioActual())) {
            if (cita.getEstado() == EstadoCita.ATENDIDA) {
                atendidas++;
            }
        }
        lblResumen.setText(atendidas == 1 ? "1 consulta atendida" : atendidas + " consultas atendidas");
    }

    private List<Cita> filtrar(List<Cita> citas) {
        String texto = txtBuscar.getText();
        if (texto == null || texto.isBlank()) {
            return citas;
        }
        String filtro = texto.trim().toLowerCase();
        List<Cita> resultado = new ArrayList<>();
        for (Cita cita : citas) {
            String notas = cita.getNotasMedico() == null ? "" : cita.getNotasMedico().toLowerCase();
            if (cita.getTextoBusqueda().contains(filtro) || notas.contains(filtro)) {
                resultado.add(cita);
            }
        }
        return resultado;
    }

    /** Una entrada del expediente, con cabecera, notas y calificacion. */
    private VBox construirEntrada(Cita cita) {
        VBox tarjeta = new VBox(10);
        tarjeta.getStyleClass().add("tarjeta");
        tarjeta.setPadding(new Insets(14));
        tarjeta.setOnMouseClicked(evento -> abrir(cita));
        tarjeta.setStyle("-fx-cursor: hand;");

        tarjeta.getChildren().add(construirCabecera(cita));

        if (cita.getNotasMedico() != null && !cita.getNotasMedico().isBlank()) {
            Label titulo = new Label("Nota del medico");
            titulo.getStyleClass().add("etiqueta-campo");

            Label notas = new Label(cita.getNotasMedico());
            notas.getStyleClass().add("parrafo");
            notas.setWrapText(true);

            VBox caja = new VBox(4, titulo, notas);
            caja.getStyleClass().add("tarjeta-plana");
            caja.setPadding(new Insets(10, 12, 10, 12));
            tarjeta.getChildren().add(caja);
        }

        tarjeta.getChildren().add(construirPie(cita));
        return tarjeta;
    }

    private HBox construirCabecera(Cita cita) {
        Label nombre = new Label(cita.getDoctor().getNombre());
        nombre.getStyleClass().add("nombre-doctor");

        Label especialidad = new Label(cita.getDoctor().getEspecialidad());
        especialidad.getStyleClass().add("especialidad");

        Label cuando = new Label(Formatos.fechaConDia(cita.getFecha())
                + " · " + Formatos.hora(cita.getHora()));
        cuando.getStyleClass().add("dato-suave");

        VBox textos = new VBox(3, nombre, especialidad, cuando);
        HBox.setHgrow(textos, Priority.ALWAYS);

        Label estado = new Label(cita.getEstado().getEtiqueta());
        estado.getStyleClass().addAll("insignia", "insignia-" + cita.getEstado().name().toLowerCase());

        HBox cabecera = new HBox(12,
                new Avatar(cita.getDoctor().getIniciales(), cita.getDoctor().getNombre()),
                textos, estado);
        cabecera.setAlignment(Pos.CENTER_LEFT);
        return cabecera;
    }

    /** Calificacion si ya la dio, o invitacion a calificar si todavia no. */
    private HBox construirPie(Cita cita) {
        HBox pie = new HBox(8);
        pie.setAlignment(Pos.CENTER_LEFT);

        if (cita.estaCalificada()) {
            Estrellas estrellas = new Estrellas(14);
            estrellas.mostrar(cita.getCalificacion());
            pie.getChildren().addAll(new Label("Tu calificacion:"), estrellas);
            ((Label) pie.getChildren().get(0)).getStyleClass().add("texto-tenue");
        } else if (cita.getEstado() == EstadoCita.ATENDIDA) {
            Label invitacion = new Label("Toca para calificar esta consulta");
            invitacion.getStyleClass().add("texto-tenue");
            pie.getChildren().addAll(new Icono(Icono.Tipo.ESTRELLA, 14, "estrella"), invitacion);
        } else {
            Label folio = new Label("Folio " + cita.getFolio());
            folio.getStyleClass().add("folio");
            pie.getChildren().add(folio);
        }

        Region separador = new Region();
        HBox.setHgrow(separador, Priority.ALWAYS);
        pie.getChildren().addAll(separador, new Icono(Icono.Tipo.CHEVRON_DERECHA, 16, "icono-tenue"));
        return pie;
    }

    private void abrir(Cita cita) {
        sesion.setCitaSeleccionada(cita);
        // Si la consulta ya paso y sigue sin nota, lo util es calificarla.
        boolean invitarACalificar = cita.getEstado() == EstadoCita.ATENDIDA && !cita.estaCalificada();
        navegador.ir(invitarACalificar ? Vista.CALIFICAR : Vista.DETALLE_CITA);
    }
}
