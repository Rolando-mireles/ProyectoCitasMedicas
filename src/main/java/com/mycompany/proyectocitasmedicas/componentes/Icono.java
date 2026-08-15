package com.mycompany.proyectocitasmedicas.componentes;

import javafx.scene.layout.StackPane;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/**
 * Icono de linea dibujado con {@link SVGPath}, usable directamente desde FXML:
 *
 * <pre>{@code <Icono tipo="CASA" tamano="22.0" styleClass="icono-claro"/>}</pre>
 *
 * <p>Sustituye a los emojis: se ve igual en cualquier equipo, escala sin
 * pixelarse y toma su color de la hoja de estilos, asi que el mismo icono puede
 * ir blanco en el encabezado y rosa dentro de un boton.</p>
 *
 * <p>Todas las rutas estan dibujadas sobre una caja de 24x24.</p>
 */
public class Icono extends StackPane {

    /** Lado de la caja sobre la que se dibujaron las rutas. */
    private static final double CAJA = 24.0;
    private static final double TAMANO_POR_DEFECTO = 20.0;

    /** Catalogo de iconos disponibles. */
    public enum Tipo {
        CASA("M3 10.5 L12 3.5 L21 10.5 V20.5 H14.5 V14.5 H9.5 V20.5 H3 Z"),
        CALENDARIO("M4 6.5 H20 V20.5 H4 Z M4 10.5 H20 M8.5 4 V8 M15.5 4 V8"),
        USUARIO("M4.5 20.5 C4.5 16.6 8 14.5 12 14.5 C16 14.5 19.5 16.6 19.5 20.5 "
                + "M12 11.6 A3.8 3.8 0 1 0 12 4 A3.8 3.8 0 0 0 12 11.6"),
        BUSCAR("M10.5 17.5 A7 7 0 1 1 10.5 3.5 A7 7 0 0 1 10.5 17.5 M15.6 15.6 L20.5 20.5"),
        RELOJ("M12 21 A9 9 0 1 1 12 3 A9 9 0 0 1 12 21 M12 6.8 V12.3 L15.8 14.6"),
        UBICACION("M12 21 C12 21 19 14.2 19 9.5 A7 7 0 1 0 5 9.5 C5 14.2 12 21 12 21 Z "
                + "M12 7.4 A2.2 2.2 0 1 0 12 11.8 A2.2 2.2 0 0 0 12 7.4"),
        NOTA("M6 3.5 H14.5 L18.5 7.5 V20.5 H6 Z M14.5 3.5 V7.5 H18.5 M9 12 H15.5 M9 16 H15.5"),
        TELEFONO("M5.5 3.5 H9.5 L11.5 8.5 L9 10 A11.5 11.5 0 0 0 14 15 L15.5 12.5 L20.5 14.5 V18.5 "
                + "A2 2 0 0 1 18.5 20.5 A17 17 0 0 1 3.5 5.5 A2 2 0 0 1 5.5 3.5 Z"),
        SOBRE("M3.5 6 H20.5 V18 H3.5 Z M3.5 6 L12 13 L20.5 6"),
        FLECHA_IZQUIERDA("M15 4.5 L7.5 12 L15 19.5 M7.5 12 H20"),
        CHEVRON_IZQUIERDA("M14.5 5 L7.5 12 L14.5 19"),
        CHEVRON_DERECHA("M9.5 5 L16.5 12 L9.5 19"),
        CHEVRON_ABAJO("M5 9 L12 16 L19 9"),
        ESTRELLA("M12 3.2 L14.7 8.9 L21 9.8 L16.5 14.2 L17.6 20.5 L12 17.5 L6.4 20.5 "
                + "L7.5 14.2 L3 9.8 L9.3 8.9 Z"),
        CRUZ_MEDICA("M9.5 3.5 H14.5 V9.5 H20.5 V14.5 H14.5 V20.5 H9.5 V14.5 H3.5 V9.5 H9.5 Z"),
        PALOMA("M4.5 12.5 L9.5 17.5 L19.5 6.5"),
        EQUIS("M6 6 L18 18 M18 6 L6 18"),
        MAS("M12 4.5 V19.5 M4.5 12 H19.5"),
        LAPIZ("M4 20 L4.9 16.1 L16 5 L19 8 L7.9 19.1 Z M14 7 L17 10"),
        CANDADO("M5.5 10.5 H18.5 V20.5 H5.5 Z M8.5 10.5 V7.5 A3.5 3.5 0 0 1 15.5 7.5 V10.5"),
        SALIR("M14 3.5 H4.5 V20.5 H14 M11 12 H20.5 M17.5 8.5 L21 12 L17.5 15.5"),
        PORTAPAPELES("M9 4 H15 V6.5 H9 Z M9 5.2 H6.5 V20.5 H17.5 V5.2 H15 M9 11 H15 M9 15 H13"),
        DINERO("M12 3.5 V20.5 M16.5 7.5 H10 A2.8 2.8 0 0 0 10 13 H14 A2.8 2.8 0 0 1 14 18.5 H7.5"),
        MALETIN("M3.5 8 H20.5 V19.5 H3.5 Z M8.5 8 V5 H15.5 V8 M3.5 12.5 H20.5"),
        FILTRO("M3.5 5 H20.5 L14 12.5 V19.5 L10 21 V12.5 Z"),
        HISTORIAL("M3.6 12 A8.5 8.5 0 1 0 6.2 6 M3.5 4 V9 H8.5 M12 7.5 V12.3 L15.5 14.5"),
        CAMPANA("M6 17 V11 A6 6 0 1 1 18 11 V17 H19.5 H4.5 Z M9.8 20 A2.3 2.3 0 0 0 14.2 20"),
        OJO("M2.5 12 C5 7.5 8.4 5.5 12 5.5 C15.6 5.5 19 7.5 21.5 12 "
                + "C19 16.5 15.6 18.5 12 18.5 C8.4 18.5 5 16.5 2.5 12 Z "
                + "M12 9 A3 3 0 1 0 12 15 A3 3 0 0 0 12 9"),
        OJO_TACHADO("M2.5 12 C5 7.5 8.4 5.5 12 5.5 C15.6 5.5 19 7.5 21.5 12 "
                + "C19 16.5 15.6 18.5 12 18.5 C8.4 18.5 5 16.5 2.5 12 Z M4 20 L20 4"),
        INFORMACION("M12 21 A9 9 0 1 1 12 3 A9 9 0 0 1 12 21 M12 11 V16.5 M12 7.3 V8.4");

        private final String ruta;

        Tipo(String ruta) {
            this.ruta = ruta;
        }

        public String getRuta() {
            return ruta;
        }
    }

    private final SVGPath trazo = new SVGPath();
    private Tipo tipo;
    private double tamano = TAMANO_POR_DEFECTO;

    /** Constructor sin argumentos: el que usa FXML. */
    public Icono() {
        getStyleClass().add("icono");
        trazo.getStyleClass().add("icono-trazo");
        trazo.setStrokeLineCap(StrokeLineCap.ROUND);
        trazo.setStrokeLineJoin(StrokeLineJoin.ROUND);
        getChildren().add(trazo);
        setMinSize(USE_PREF_SIZE, USE_PREF_SIZE);
        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        aplicarTamano();
    }

    public Icono(Tipo tipo, double tamano, String... clasesCss) {
        this();
        setTamano(tamano);
        setTipo(tipo);
        getStyleClass().addAll(clasesCss);
    }

    public Tipo getTipo() {
        return tipo;
    }

    public void setTipo(Tipo tipo) {
        this.tipo = tipo;
        trazo.setContent(tipo == null ? "" : tipo.getRuta());
    }

    public double getTamano() {
        return tamano;
    }

    public void setTamano(double tamano) {
        this.tamano = tamano;
        aplicarTamano();
    }

    /**
     * El SVGPath conserva sus 24x24 originales; se escala visualmente y es el
     * StackPane el que reserva el espacio real en el layout.
     */
    private void aplicarTamano() {
        double escala = tamano / CAJA;
        trazo.setScaleX(escala);
        trazo.setScaleY(escala);
        setPrefSize(tamano, tamano);
    }
}
