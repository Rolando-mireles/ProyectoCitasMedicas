package com.mycompany.proyectocitasmedicas.componentes;

import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.util.Formatos;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/**
 * Tarjeta de una cita dentro de una lista. Reemplaza el bloque que antes se
 * repetia a mano en mis_citas.fxml, para que las citas se pinten desde los
 * datos reales.
 */
public class TarjetaCita extends HBox {

    public TarjetaCita(Cita cita, Consumer<Cita> alSeleccionar) {
        super(14);
        getStyleClass().add("tarjeta-cita");
        setPadding(new Insets(16));

        Label avatar = new Label(cita.getDoctor().getIniciales());
        avatar.getStyleClass().add("avatar");

        Label nombre = new Label(cita.getDoctor().getNombre());
        nombre.getStyleClass().add("nombre-doctor");

        Label especialidad = new Label(cita.getDoctor().getEspecialidad());
        especialidad.getStyleClass().add("especialidad");

        Label cuando = new Label(Formatos.fechaYHora(cita.getFecha(), cita.getHora()));
        cuando.getStyleClass().add("dato");

        Label lugar = new Label(cita.getDoctor().getConsultorio());
        lugar.getStyleClass().add("dato");

        Label etiquetaEstado = new Label("Estado:");
        etiquetaEstado.getStyleClass().add("etiqueta-estado");

        Label estado = new Label(cita.getEstado().getEtiqueta());
        estado.getStyleClass().add(cita.getEstado().getClaseCss());

        HBox filaEstado = new HBox(6, etiquetaEstado, estado);

        VBox detalles = new VBox(6, nombre, especialidad, cuando, lugar, filaEstado);
        HBox.setHgrow(detalles, Priority.ALWAYS);

        getChildren().addAll(avatar, detalles);

        if (alSeleccionar != null) {
            setOnMouseClicked(evento -> alSeleccionar.accept(cita));
        }
    }
}
