package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.modelo.EstadoCita;
import com.mycompany.proyectocitasmedicas.modelo.Usuario;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import com.mycompany.proyectocitasmedicas.util.Dialogos;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.util.List;

/**
 * Datos del paciente, resumen de sus citas y cierre de sesion.
 */
public class PerfilControlador extends ControladorBase {

    @FXML
    private Label lblIniciales;
    @FXML
    private Label lblNombre;
    @FXML
    private Label lblCorreo;
    @FXML
    private Label lblNombreCompleto;
    @FXML
    private Label lblCorreoDetalle;
    @FXML
    private Label lblTelefono;
    @FXML
    private Label lblTotalCitas;
    @FXML
    private Label lblConfirmadas;
    @FXML
    private Label lblPendientes;
    @FXML
    private Label lblCanceladas;

    @Override
    public void alMostrar() {
        if (!exigirSesion()) {
            return;
        }
        Usuario usuario = usuarioActual();

        lblIniciales.setText(usuario.getIniciales());
        lblNombre.setText(usuario.getNombreCompleto());
        lblCorreo.setText(usuario.getCorreo());
        lblNombreCompleto.setText(usuario.getNombreCompleto());
        lblCorreoDetalle.setText(usuario.getCorreo());
        lblTelefono.setText(usuario.getTelefono());

        pintarResumen(servicios.citas().listarPorPaciente(usuario));
    }

    private void pintarResumen(List<Cita> citas) {
        int confirmadas = 0;
        int pendientes = 0;
        int canceladas = 0;
        for (Cita cita : citas) {
            if (cita.getEstado() == EstadoCita.CONFIRMADA) {
                confirmadas++;
            } else if (cita.getEstado() == EstadoCita.PENDIENTE) {
                pendientes++;
            } else if (cita.getEstado() == EstadoCita.CANCELADA) {
                canceladas++;
            }
        }
        lblTotalCitas.setText(String.valueOf(citas.size()));
        lblConfirmadas.setText(String.valueOf(confirmadas));
        lblPendientes.setText(String.valueOf(pendientes));
        lblCanceladas.setText(String.valueOf(canceladas));
    }

    @FXML
    private void alCerrarSesion() {
        if (Dialogos.confirmar("Cerrar sesion", "¿Seguro que quieres salir de tu cuenta?")) {
            sesion.cerrar();
            navegador.irLimpiando(Vista.LOGIN);
        }
    }
}
