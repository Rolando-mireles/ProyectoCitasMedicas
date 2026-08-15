package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.componentes.Icono;
import com.mycompany.proyectocitasmedicas.modelo.Doctor;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import com.mycompany.proyectocitasmedicas.util.Formatos;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Primer paso del agendado: el catalogo de especialidades, con cuantos medicos
 * hay en cada una y desde que precio.
 */
public class EspecialidadesControlador extends ControladorBase {

    private static final int COLUMNAS = 2;

    /** Icono con el que se representa cada especialidad. */
    private static final Map<String, Icono.Tipo> ICONOS = Map.of(
            "Cardiologia", Icono.Tipo.CRUZ_MEDICA,
            "Dermatologia", Icono.Tipo.USUARIO,
            "Ginecologia", Icono.Tipo.CRUZ_MEDICA,
            "Medicina General", Icono.Tipo.MALETIN,
            "Nutricion", Icono.Tipo.NOTA,
            "Oftalmologia", Icono.Tipo.OJO,
            "Pediatria", Icono.Tipo.USUARIO,
            "Traumatologia", Icono.Tipo.MALETIN);

    @FXML
    private BarraInferiorControlador barraController;

    @FXML
    private GridPane rejillaEspecialidades;

    @Override
    public void alMostrar() {
        if (!exigirSesion()) {
            return;
        }
        barraController.marcarActiva(null);
        pintar();
    }

    private void pintar() {
        rejillaEspecialidades.getChildren().clear();

        int columna = 0;
        int fila = 0;
        for (Map.Entry<String, List<Doctor>> grupo : agruparPorEspecialidad().entrySet()) {
            rejillaEspecialidades.add(crearTarjeta(grupo.getKey(), grupo.getValue()), columna, fila);
            columna++;
            if (columna == COLUMNAS) {
                columna = 0;
                fila++;
            }
        }
    }

    /** El catalogo ya viene ordenado por especialidad, asi que basta agrupar. */
    private Map<String, List<Doctor>> agruparPorEspecialidad() {
        Map<String, List<Doctor>> grupos = new LinkedHashMap<>();
        for (Doctor doctor : servicios.doctores().listarTodos()) {
            grupos.computeIfAbsent(doctor.getEspecialidad(), e -> new java.util.ArrayList<>()).add(doctor);
        }
        return grupos;
    }

    private VBox crearTarjeta(String especialidad, List<Doctor> medicos) {
        Label nombre = new Label(especialidad);
        nombre.getStyleClass().add("dato");
        nombre.setWrapText(true);

        Label cuantos = new Label(medicos.size() == 1
                ? "1 especialista"
                : medicos.size() + " especialistas");
        cuantos.getStyleClass().add("texto-tenue");

        Label desde = new Label("Desde " + Formatos.dinero(tarifaMasBaja(medicos)));
        desde.getStyleClass().addAll("insignia", "insignia-costo");

        VBox tarjeta = new VBox(6,
                new Icono(ICONOS.getOrDefault(especialidad, Icono.Tipo.CRUZ_MEDICA), 24, "icono-rosa"),
                nombre, cuantos, desde);
        tarjeta.getStyleClass().add("tarjeta-menu");
        tarjeta.setOnMouseClicked(evento -> abrir(especialidad));
        return tarjeta;
    }

    private double tarifaMasBaja(List<Doctor> medicos) {
        double minima = Double.MAX_VALUE;
        for (Doctor doctor : medicos) {
            minima = Math.min(minima, doctor.getCostoConsulta());
        }
        return minima == Double.MAX_VALUE ? 0 : minima;
    }

    private void abrir(String especialidad) {
        sesion.setEspecialidadElegida(especialidad);
        navegador.ir(Vista.BUSCAR_MEDICO);
    }

    @FXML
    private void alVerTodos() {
        sesion.setEspecialidadElegida(null);
        navegador.ir(Vista.BUSCAR_MEDICO);
    }
}
