package com.mycompany.proyectocitasmedicas.componentes;

import com.mycompany.proyectocitasmedicas.modelo.Doctor;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/**
 * Tarjeta de un medico en el catalogo. Al hacer clic arranca el flujo de
 * agendado con ese medico.
 */
public class TarjetaDoctor extends HBox {

    public TarjetaDoctor(Doctor doctor, Consumer<Doctor> alSeleccionar) {
        super(14);
        getStyleClass().add("tarjeta-doctor");
        setPadding(new Insets(14));
        setAlignment(Pos.CENTER_LEFT);

        Label avatar = new Label(doctor.getIniciales());
        avatar.getStyleClass().add("avatar");

        Label nombre = new Label(doctor.getNombre());
        nombre.getStyleClass().add("nombre-doctor");

        Label especialidad = new Label(doctor.getEspecialidad());
        especialidad.getStyleClass().add("especialidad");

        Label consultorio = new Label(doctor.getConsultorio());
        consultorio.getStyleClass().add("dato");

        VBox detalles = new VBox(4, nombre, especialidad, consultorio);
        HBox.setHgrow(detalles, Priority.ALWAYS);

        Label flecha = new Label("›");
        flecha.getStyleClass().add("flecha-mes");

        getChildren().addAll(avatar, detalles, flecha);

        if (alSeleccionar != null) {
            setOnMouseClicked(evento -> alSeleccionar.accept(doctor));
        }
    }
}
