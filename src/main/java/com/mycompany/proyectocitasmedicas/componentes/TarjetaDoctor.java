package com.mycompany.proyectocitasmedicas.componentes;

import com.mycompany.proyectocitasmedicas.modelo.Doctor;
import com.mycompany.proyectocitasmedicas.util.Formatos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/**
 * Tarjeta de un medico en el catalogo: especialidad, calificacion, dias que
 * atiende y costo de la consulta.
 */
public class TarjetaDoctor extends HBox {

    public TarjetaDoctor(Doctor doctor, Consumer<Doctor> alSeleccionar) {
        super(14);
        getStyleClass().add("tarjeta-doctor");
        setPadding(new Insets(14));
        setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(
                new Avatar(doctor.getIniciales(), doctor.getNombre()),
                construirDetalles(doctor),
                new Icono(Icono.Tipo.CHEVRON_DERECHA, 18, "icono-tenue"));

        if (alSeleccionar != null) {
            setOnMouseClicked(evento -> alSeleccionar.accept(doctor));
        }
    }

    private VBox construirDetalles(Doctor doctor) {
        Label nombre = new Label(doctor.getNombre());
        nombre.getStyleClass().add("nombre-doctor");

        Label especialidad = new Label(doctor.getEspecialidad());
        especialidad.getStyleClass().add("especialidad");

        VBox detalles = new VBox(6, nombre, especialidad, construirValoracion(doctor),
                construirDisponibilidad(doctor));
        HBox.setHgrow(detalles, Priority.ALWAYS);
        return detalles;
    }

    private HBox construirValoracion(Doctor doctor) {
        HBox fila = new HBox(6);
        fila.setAlignment(Pos.CENTER_LEFT);

        if (doctor.tieneResenas()) {
            Icono estrella = new Icono(Icono.Tipo.ESTRELLA, 13, "estrella", "estrella-activa");
            Label promedio = new Label(Formatos.calificacion(
                    doctor.getCalificacionPromedio(), doctor.getTotalResenas()));
            promedio.getStyleClass().add("dato");

            Label resenas = new Label("(" + doctor.getTotalResenas() + ")");
            resenas.getStyleClass().add("texto-tenue");
            fila.getChildren().addAll(estrella, promedio, resenas);
        } else {
            Label sinResenas = new Label("Sin resenas todavia");
            sinResenas.getStyleClass().add("texto-tenue");
            fila.getChildren().add(sinResenas);
        }

        Region separador = new Region();
        HBox.setHgrow(separador, Priority.ALWAYS);

        Label costo = new Label(Formatos.dinero(doctor.getCostoConsulta()));
        costo.getStyleClass().addAll("insignia", "insignia-costo");
        fila.getChildren().addAll(separador, costo);
        return fila;
    }

    private HBox construirDisponibilidad(Doctor doctor) {
        Label dias = new Label(doctor.getAgenda().resumenDias());
        dias.getStyleClass().add("dato-suave");

        HBox fila = new HBox(6, new Icono(Icono.Tipo.CALENDARIO, 14, "icono-tenue"), dias);
        fila.setAlignment(Pos.CENTER_LEFT);
        return fila;
    }
}
