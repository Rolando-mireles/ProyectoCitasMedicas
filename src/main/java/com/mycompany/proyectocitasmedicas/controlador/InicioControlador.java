package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.componentes.Avatar;
import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.modelo.EstadoCita;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import com.mycompany.proyectocitasmedicas.util.Formatos;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Pantalla principal: saluda al paciente, muestra su proxima cita, un resumen
 * de su actividad y los accesos rapidos.
 */
public class InicioControlador extends ControladorBase {

    @FXML
    private BarraInferiorControlador barraController;

    @FXML
    private Label lblSaludo;
    @FXML
    private Label lblNombreUsuario;
    @FXML
    private Avatar avatarUsuario;

    @FXML
    private VBox tarjetaProximaCita;
    @FXML
    private VBox cajaSinCitas;
    @FXML
    private Avatar avatarDoctor;
    @FXML
    private Label lblDoctorProxima;
    @FXML
    private Label lblEspecialidadProxima;
    @FXML
    private Label lblCuandoProxima;
    @FXML
    private Label lblLugarProxima;
    @FXML
    private Label lblEstadoProxima;
    @FXML
    private Label lblCuentaRegresiva;

    @FXML
    private Label lblTotalProximas;
    @FXML
    private Label lblTotalAtendidas;
    @FXML
    private Label lblTotalEspecialistas;

    @FXML
    private VBox cajaPorCalificar;
    @FXML
    private Label lblPorCalificar;
    @FXML
    private Label lblContadorAvisos;

    private Cita proximaCita;
    private Cita citaPorCalificar;

    @Override
    public void alMostrar() {
        if (!exigirSesion()) {
            return;
        }
        barraController.marcarActiva(Vista.INICIO);

        lblSaludo.setText(saludoSegunLaHora());
        lblNombreUsuario.setText(usuarioActual().getNombre());
        avatarUsuario.mostrar(usuarioActual().getIniciales(), usuarioActual().getNombreCompleto());

        List<Cita> todas = servicios.citas().listarPorPaciente(usuarioActual());
        pintarProximaCita();
        pintarResumen(todas);
        pintarPendienteDeCalificar(todas);
        pintarContadorDeAvisos();
    }

    /** Globo con el numero de avisos sin leer sobre la campana. */
    private void pintarContadorDeAvisos() {
        int sinLeer = servicios.notificaciones().contarSinLeer(usuarioActual());
        boolean hay = sinLeer > 0;
        lblContadorAvisos.setText(sinLeer > 9 ? "9+" : String.valueOf(sinLeer));
        lblContadorAvisos.setVisible(hay);
        lblContadorAvisos.setManaged(hay);
    }

    /** El saludo cambia con la hora del dia, como en cualquier app real. */
    private String saludoSegunLaHora() {
        int hora = LocalTime.now().getHour();
        if (hora < 12) {
            return "Buenos dias,";
        }
        if (hora < 19) {
            return "Buenas tardes,";
        }
        return "Buenas noches,";
    }

    private void pintarProximaCita() {
        Optional<Cita> proxima = servicios.citas().proximaCita(usuarioActual());
        proximaCita = proxima.orElse(null);

        boolean hayCita = proximaCita != null;
        tarjetaProximaCita.setVisible(hayCita);
        tarjetaProximaCita.setManaged(hayCita);
        cajaSinCitas.setVisible(!hayCita);
        cajaSinCitas.setManaged(!hayCita);
        lblCuentaRegresiva.setVisible(hayCita);
        lblCuentaRegresiva.setManaged(hayCita);

        if (!hayCita) {
            return;
        }
        avatarDoctor.mostrar(proximaCita.getDoctor().getIniciales(), proximaCita.getDoctor().getNombre());
        lblDoctorProxima.setText(proximaCita.getDoctor().getNombre());
        lblEspecialidadProxima.setText(proximaCita.getDoctor().getEspecialidad());
        lblCuandoProxima.setText(Formatos.fechaConDia(proximaCita.getFecha())
                + " · " + Formatos.hora(proximaCita.getHora()));
        lblLugarProxima.setText(proximaCita.getDoctor().getConsultorio());
        lblCuentaRegresiva.setText(proximaCita.getCuentaRegresiva());

        lblEstadoProxima.setText(proximaCita.getEstado().getEtiqueta());
        lblEstadoProxima.getStyleClass().setAll("insignia",
                "insignia-" + proximaCita.getEstado().name().toLowerCase());
    }

    private void pintarResumen(List<Cita> todas) {
        int atendidas = 0;
        Set<String> especialistas = new HashSet<>();
        for (Cita cita : todas) {
            if (cita.getEstado() == EstadoCita.ATENDIDA) {
                atendidas++;
            }
            especialistas.add(cita.getDoctor().getId());
        }
        lblTotalProximas.setText(String.valueOf(servicios.citas().listarProximas(usuarioActual()).size()));
        lblTotalAtendidas.setText(String.valueOf(atendidas));
        lblTotalEspecialistas.setText(String.valueOf(especialistas.size()));
    }

    /** Invita a calificar la consulta atendida mas reciente que siga sin nota. */
    private void pintarPendienteDeCalificar(List<Cita> todas) {
        citaPorCalificar = null;
        for (Cita cita : todas) {
            if (cita.getEstado() == EstadoCita.ATENDIDA && !cita.estaCalificada()) {
                if (citaPorCalificar == null
                        || cita.getFechaHora().isAfter(citaPorCalificar.getFechaHora())) {
                    citaPorCalificar = cita;
                }
            }
        }

        boolean hay = citaPorCalificar != null;
        cajaPorCalificar.setVisible(hay);
        cajaPorCalificar.setManaged(hay);
        if (hay) {
            lblPorCalificar.setText("Tu consulta con " + citaPorCalificar.getDoctor().getNombre()
                    + " del " + Formatos.fechaLarga(citaPorCalificar.getFecha())
                    + " aun no tiene calificacion.");
        }
    }

    @FXML
    private void alVerProximaCita() {
        if (proximaCita == null) {
            return;
        }
        sesion.setCitaSeleccionada(proximaCita);
        navegador.ir(Vista.DETALLE_CITA);
    }

    @FXML
    private void alCalificarPendiente() {
        if (citaPorCalificar == null) {
            return;
        }
        sesion.setCitaSeleccionada(citaPorCalificar);
        navegador.ir(Vista.CALIFICAR);
    }

    @FXML
    private void alBuscarMedico() {
        navegador.ir(Vista.BUSCAR_MEDICO);
    }
}
