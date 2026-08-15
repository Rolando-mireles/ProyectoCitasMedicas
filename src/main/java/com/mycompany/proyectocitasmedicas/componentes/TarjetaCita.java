package com.mycompany.proyectocitasmedicas.componentes;

import com.mycompany.proyectocitasmedicas.modelo.Cita;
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
 * Tarjeta de una cita dentro de una lista. Muestra medico, cuando, donde y en
 * que estado esta, con la cuenta regresiva cuando la cita aun no ocurre.
 */
public class TarjetaCita extends HBox {

    public TarjetaCita(Cita cita, Consumer<Cita> alSeleccionar) {
        super(14);
        getStyleClass().add("tarjeta-cita");
        setPadding(new Insets(14));
        setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(
                new Avatar(cita.getDoctor().getIniciales(), cita.getDoctor().getNombre()),
                construirDetalles(cita),
                new Icono(Icono.Tipo.CHEVRON_DERECHA, 18, "icono-tenue"));

        if (alSeleccionar != null) {
            setOnMouseClicked(evento -> alSeleccionar.accept(cita));
        }
    }

    private VBox construirDetalles(Cita cita) {
        Label nombre = new Label(cita.getDoctor().getNombre());
        nombre.getStyleClass().add("nombre-doctor");

        Label especialidad = new Label(cita.getDoctor().getEspecialidad());
        especialidad.getStyleClass().add("especialidad");

        VBox detalles = new VBox(6,
                nombre,
                especialidad,
                filaConIcono(Icono.Tipo.CALENDARIO, Formatos.fechaYHora(cita.getFecha(), cita.getHora())),
                filaConIcono(Icono.Tipo.UBICACION, cita.getDoctor().getConsultorio()),
                construirPie(cita));
        HBox.setHgrow(detalles, Priority.ALWAYS);
        return detalles;
    }

    /** Estado a la izquierda y, si aplica, cuanto falta para la cita a la derecha. */
    private HBox construirPie(Cita cita) {
        Label estado = new Label(cita.getEstado().getEtiqueta());
        estado.getStyleClass().addAll("insignia", "insignia-" + cita.getEstado().name().toLowerCase());

        HBox pie = new HBox(8, estado);
        pie.setAlignment(Pos.CENTER_LEFT);

        String cuenta = cita.getCuentaRegresiva();
        if (!cuenta.isEmpty() && cita.getEstado().esActiva()) {
            Region separador = new Region();
            HBox.setHgrow(separador, Priority.ALWAYS);

            Label restante = new Label(cuenta);
            restante.getStyleClass().add("texto-tenue");
            pie.getChildren().addAll(separador, restante);
        }
        return pie;
    }

    private HBox filaConIcono(Icono.Tipo tipo, String texto) {
        Label etiqueta = new Label(texto);
        etiqueta.getStyleClass().add("dato-suave");

        HBox fila = new HBox(6, new Icono(tipo, 14, "icono-tenue"), etiqueta);
        fila.setAlignment(Pos.CENTER_LEFT);
        return fila;
    }
}
