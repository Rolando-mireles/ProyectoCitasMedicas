package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import javafx.fxml.FXML;
import javafx.scene.layout.VBox;

import java.util.EnumMap;
import java.util.Map;

/**
 * Barra de navegacion inferior. Vive en su propio FXML y las pantallas la
 * incluyen con {@code <fx:include>}, en lugar de repetir el mismo bloque en
 * cada una.
 */
public class BarraInferiorControlador extends ControladorBase {

    private static final String CLASE_ACTIVA = "item-menu-activo";

    @FXML
    private VBox itemInicio;
    @FXML
    private VBox itemCitas;
    @FXML
    private VBox itemHistorial;
    @FXML
    private VBox itemPerfil;

    /**
     * Resalta la pestana correspondiente a la pantalla que la incluye.
     *
     * @param vista pantalla activa, o null para no resaltar ninguna (las
     *              pantallas de paso, como el detalle de una cita)
     */
    public void marcarActiva(Vista vista) {
        // EnumMap y no Map.of: este ultimo revienta al consultarlo con null.
        Map<Vista, VBox> pestanas = new EnumMap<>(Vista.class);
        pestanas.put(Vista.INICIO, itemInicio);
        pestanas.put(Vista.MIS_CITAS, itemCitas);
        pestanas.put(Vista.HISTORIAL, itemHistorial);
        pestanas.put(Vista.PERFIL, itemPerfil);

        pestanas.values().forEach(item -> item.getStyleClass().remove(CLASE_ACTIVA));
        if (vista == null) {
            return;
        }
        VBox activa = pestanas.get(vista);
        if (activa != null && !activa.getStyleClass().contains(CLASE_ACTIVA)) {
            activa.getStyleClass().add(CLASE_ACTIVA);
        }
    }
}
