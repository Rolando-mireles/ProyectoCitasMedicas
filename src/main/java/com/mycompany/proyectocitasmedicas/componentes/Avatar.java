package com.mycompany.proyectocitasmedicas.componentes;

import javafx.scene.control.Label;

/**
 * Circulo con las iniciales de una persona.
 *
 * <p>El color no es siempre el mismo: se deriva del nombre, asi dos medicos
 * distintos se distinguen de un vistazo en una lista sin necesidad de fotos.</p>
 */
public class Avatar extends Label {

    /** Cuantas variantes de color hay definidas en la hoja de estilos. */
    private static final int PALETAS = 6;

    public Avatar() {
        getStyleClass().add("avatar");
    }

    public Avatar(String iniciales, String semilla) {
        this();
        mostrar(iniciales, semilla);
    }

    /**
     * @param iniciales texto corto que va dentro del circulo
     * @param semilla   nombre completo del que se deriva el color
     */
    public final void mostrar(String iniciales, String semilla) {
        setText(iniciales);
        getStyleClass().removeIf(clase -> clase.startsWith("avatar-color-"));
        getStyleClass().add("avatar-color-" + indiceDeColor(semilla));
    }

    /** Tamano grande, para las cabeceras de perfil y ficha del medico. */
    public void agrandar() {
        getStyleClass().add("avatar-grande");
    }

    private int indiceDeColor(String semilla) {
        if (semilla == null || semilla.isBlank()) {
            return 1;
        }
        return Math.floorMod(semilla.hashCode(), PALETAS) + 1;
    }
}
