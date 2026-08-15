package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.componentes.Avatar;
import com.mycompany.proyectocitasmedicas.componentes.Aviso;
import com.mycompany.proyectocitasmedicas.componentes.Estrellas;
import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import com.mycompany.proyectocitasmedicas.servicio.ValidacionException;
import com.mycompany.proyectocitasmedicas.util.Formatos;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

/**
 * Calificacion de una consulta ya atendida. El promedio del medico se recalcula
 * solo, porque su ficha lo saca directamente de las citas calificadas.
 */
public class CalificarControlador extends ControladorBase {

    private static final String[] LEYENDAS = {
            "Toca una estrella para calificar",
            "Muy mala",
            "Mala",
            "Regular",
            "Buena",
            "Excelente"
    };

    @FXML
    private Avatar avatarDoctor;
    @FXML
    private Label lblNombreDoctor;
    @FXML
    private Label lblDetalleCita;
    @FXML
    private Estrellas estrellas;
    @FXML
    private Label lblLeyenda;
    @FXML
    private TextArea txtComentario;
    @FXML
    private Label lblMensaje;

    private Cita cita;
    private int calificacion;

    @FXML
    private void initialize() {
        estrellas.permitirSeleccion(valor -> {
            calificacion = valor;
            lblLeyenda.setText(LEYENDAS[valor]);
            ocultarMensaje(lblMensaje);
        });
    }

    @Override
    public void alMostrar() {
        if (!exigirSesion()) {
            return;
        }
        cita = sesion.getCitaSeleccionada();
        if (cita == null) {
            navegador.irLimpiando(Vista.HISTORIAL);
            return;
        }

        avatarDoctor.mostrar(cita.getDoctor().getIniciales(), cita.getDoctor().getNombre());
        avatarDoctor.agrandar();
        lblNombreDoctor.setText(cita.getDoctor().getNombre());
        lblDetalleCita.setText(cita.getDoctor().getEspecialidad() + " · "
                + Formatos.fechaLarga(cita.getFecha()));
        lblLeyenda.setText(LEYENDAS[0]);
        ocultarMensaje(lblMensaje);
    }

    @FXML
    private void alEnviar() {
        try {
            servicios.citas().calificar(cita, calificacion, txtComentario.getText());
            servicios.notificaciones().retirarPendienteDeCalificar(usuarioActual(), cita);
            navegador.irLimpiando(Vista.HISTORIAL);
            Aviso.exito("Gracias por calificar a " + cita.getDoctor().getNombre());
        } catch (ValidacionException e) {
            mostrarError(lblMensaje, e.getMessage());
        }
    }
}
