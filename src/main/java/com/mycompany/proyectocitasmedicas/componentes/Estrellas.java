package com.mycompany.proyectocitasmedicas.componentes;

import javafx.geometry.Pos;
import javafx.scene.layout.HBox;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/**
 * Fila de cinco estrellas. Sirve para dos cosas: mostrar una calificacion ya
 * dada (modo lectura) o dejar que el paciente elija una (modo seleccion, con
 * vista previa al pasar el mouse).
 */
public class Estrellas extends HBox {

    private static final int TOTAL = 5;

    private final List<Icono> estrellas = new ArrayList<>();
    private int valor;
    private IntConsumer alElegir;

    private static final double TAMANO_POR_DEFECTO = 16;

    /** Constructor sin argumentos: el que usa FXML. */
    public Estrellas() {
        this(TAMANO_POR_DEFECTO);
    }

    public Estrellas(double tamano) {
        super(4);
        setAlignment(Pos.CENTER_LEFT);
        getStyleClass().add("estrellas");

        for (int i = 1; i <= TOTAL; i++) {
            Icono estrella = new Icono(Icono.Tipo.ESTRELLA, tamano, "estrella");
            estrellas.add(estrella);
            getChildren().add(estrella);
        }
        pintar(0);
    }

    /** Muestra una calificacion sin permitir cambiarla. */
    public void mostrar(int calificacion) {
        this.valor = calificacion;
        pintar(calificacion);
    }

    /**
     * Convierte la fila en un selector.
     *
     * @param alElegir se invoca con el numero de estrellas elegido
     */
    public void permitirSeleccion(IntConsumer alElegir) {
        this.alElegir = alElegir;
        getStyleClass().add("estrellas-seleccionables");

        for (int i = 0; i < estrellas.size(); i++) {
            int eleccion = i + 1;
            Icono estrella = estrellas.get(i);
            estrella.setOnMouseEntered(evento -> pintar(eleccion));
            estrella.setOnMouseExited(evento -> pintar(valor));
            estrella.setOnMouseClicked(evento -> {
                valor = eleccion;
                pintar(eleccion);
                if (this.alElegir != null) {
                    this.alElegir.accept(eleccion);
                }
            });
        }
    }

    public int getValor() {
        return valor;
    }

    private void pintar(int cuantas) {
        for (int i = 0; i < estrellas.size(); i++) {
            Icono estrella = estrellas.get(i);
            estrella.getStyleClass().remove("estrella-activa");
            if (i < cuantas) {
                estrella.getStyleClass().add("estrella-activa");
            }
        }
    }
}
