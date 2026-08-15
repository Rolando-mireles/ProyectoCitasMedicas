package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.componentes.Aviso;
import com.mycompany.proyectocitasmedicas.componentes.Icono;
import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.modelo.Notificacion;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import com.mycompany.proyectocitasmedicas.util.Dialogos;
import com.mycompany.proyectocitasmedicas.util.Formatos;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;

/**
 * Centro de avisos: recordatorios de citas proximas, citas por confirmar y
 * consultas por calificar. Tocar un aviso lleva a la cita de la que habla.
 */
public class NotificacionesControlador extends ControladorBase {

    @FXML
    private BarraInferiorControlador barraController;

    @FXML
    private Label lblResumen;
    @FXML
    private VBox contenedorAvisos;
    @FXML
    private VBox cajaVacia;
    @FXML
    private Button btnMarcarTodas;
    @FXML
    private Button btnLimpiar;

    @Override
    public void alMostrar() {
        if (!exigirSesion()) {
            return;
        }
        barraController.marcarActiva(null);
        pintar();
    }

    private void pintar() {
        List<Notificacion> avisos = servicios.notificaciones().listar(usuarioActual());

        contenedorAvisos.getChildren().clear();
        for (Notificacion aviso : avisos) {
            contenedorAvisos.getChildren().add(construirTarjeta(aviso));
        }

        boolean vacio = avisos.isEmpty();
        cajaVacia.setVisible(vacio);
        cajaVacia.setManaged(vacio);
        btnMarcarTodas.setDisable(vacio);
        btnLimpiar.setDisable(vacio);

        int sinLeer = servicios.notificaciones().contarSinLeer(usuarioActual());
        if (vacio) {
            lblResumen.setText("No tienes avisos");
        } else if (sinLeer == 0) {
            lblResumen.setText(avisos.size() + " avisos, todos leidos");
        } else {
            lblResumen.setText(sinLeer + (sinLeer == 1 ? " aviso sin leer" : " avisos sin leer"));
        }
    }

    private HBox construirTarjeta(Notificacion aviso) {
        Icono icono = new Icono(Icono.Tipo.valueOf(aviso.getTipo().getIcono()), 18, "icono-rosa");

        Label titulo = new Label(aviso.getTitulo());
        titulo.getStyleClass().add("dato");

        Label mensaje = new Label(aviso.getMensaje());
        mensaje.getStyleClass().add("dato-suave");
        mensaje.setWrapText(true);

        Label momento = new Label(Formatos.momento(aviso.getMomento()));
        momento.getStyleClass().add("texto-tenue");

        VBox textos = new VBox(4, titulo, mensaje, momento);
        HBox.setHgrow(textos, Priority.ALWAYS);

        HBox tarjeta = new HBox(12, icono, textos);
        tarjeta.setAlignment(Pos.TOP_LEFT);
        tarjeta.setPadding(new Insets(14));
        tarjeta.getStyleClass().add("tarjeta-aviso");
        // Un punto rosa a la izquierda distingue lo que aun no se ha leido.
        if (!aviso.estaLeida()) {
            tarjeta.getStyleClass().add("tarjeta-aviso-nueva");
        }
        tarjeta.setOnMouseClicked(evento -> abrir(aviso));
        return tarjeta;
    }

    private void abrir(Notificacion aviso) {
        servicios.notificaciones().marcarLeida(aviso);

        if (aviso.getFolioCita() == null) {
            pintar();
            return;
        }
        Optional<Cita> cita = servicios.citas().buscarPorFolio(aviso.getFolioCita());
        if (cita.isEmpty()) {
            pintar();
            return;
        }

        sesion.setCitaSeleccionada(cita.get());
        // Si el aviso invita a calificar, lo util es abrir directo el calificador.
        boolean aCalificar = aviso.getTipo() == Notificacion.Tipo.POR_CALIFICAR
                && !cita.get().estaCalificada();
        navegador.ir(aCalificar ? Vista.CALIFICAR : Vista.DETALLE_CITA);
    }

    @FXML
    private void alMarcarTodas() {
        servicios.notificaciones().marcarTodasLeidas(usuarioActual());
        pintar();
        Aviso.informacion("Avisos marcados como leidos");
    }

    @FXML
    private void alLimpiar() {
        if (!Dialogos.confirmar("Limpiar notificaciones",
                "¿Borrar todos tus avisos? Los recordatorios se volveran a generar si siguen aplicando.")) {
            return;
        }
        servicios.notificaciones().borrarTodas(usuarioActual());
        pintar();
        Aviso.informacion("Notificaciones borradas");
    }
}
