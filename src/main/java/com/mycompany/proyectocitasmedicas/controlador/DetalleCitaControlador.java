package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.componentes.Avatar;
import com.mycompany.proyectocitasmedicas.componentes.Aviso;
import com.mycompany.proyectocitasmedicas.componentes.Estrellas;
import com.mycompany.proyectocitasmedicas.componentes.Icono;
import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.modelo.EstadoCita;
import com.mycompany.proyectocitasmedicas.modelo.MovimientoCita;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import com.mycompany.proyectocitasmedicas.servicio.ValidacionException;
import com.mycompany.proyectocitasmedicas.util.Dialogos;
import com.mycompany.proyectocitasmedicas.util.Formatos;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Detalle de una cita con su bitacora y las acciones que le corresponden segun
 * su estado: confirmar asistencia, reagendar, cancelar o calificar.
 */
public class DetalleCitaControlador extends ControladorBase {

    @FXML
    private BarraInferiorControlador barraController;

    @FXML
    private Label lblFolio;
    @FXML
    private Label lblEstado;
    @FXML
    private Label lblDescripcionEstado;
    @FXML
    private Label lblCuentaRegresiva;
    @FXML
    private Avatar avatarDoctor;
    @FXML
    private Label lblNombreDoctor;
    @FXML
    private Label lblEspecialidadDoctor;
    @FXML
    private Label lblFecha;
    @FXML
    private Label lblHora;
    @FXML
    private Label lblLugar;
    @FXML
    private Label lblTipo;
    @FXML
    private Label lblMotivo;
    @FXML
    private Label lblTelefono;
    @FXML
    private Label lblCosto;
    @FXML
    private VBox cajaNotas;
    @FXML
    private Label lblNotas;
    @FXML
    private VBox cajaCalificacion;
    @FXML
    private Estrellas estrellas;
    @FXML
    private Label lblComentario;
    @FXML
    private VBox contenedorBitacora;
    @FXML
    private Button btnConfirmar;
    @FXML
    private Button btnCalificar;
    @FXML
    private Button btnReagendar;
    @FXML
    private Button btnCancelar;

    private Cita cita;

    @Override
    public void alMostrar() {
        if (!exigirSesion()) {
            return;
        }
        cita = sesion.getCitaSeleccionada();
        if (cita == null) {
            navegador.irLimpiando(Vista.MIS_CITAS);
            return;
        }
        barraController.marcarActiva(null);

        pintarEncabezado();
        pintarDatos();
        pintarNotasYCalificacion();
        pintarBitacora();
        actualizarBotones();
    }

    private void pintarEncabezado() {
        lblFolio.setText("Folio " + cita.getFolio());
        lblEstado.setText(cita.getEstado().getEtiqueta());
        lblEstado.getStyleClass().setAll("insignia", "insignia-" + cita.getEstado().name().toLowerCase());
        lblDescripcionEstado.setText(cita.getEstado().getDescripcion());

        String cuenta = cita.getCuentaRegresiva();
        boolean mostrar = !cuenta.isEmpty() && cita.getEstado().esActiva();
        lblCuentaRegresiva.setText(cuenta);
        lblCuentaRegresiva.setVisible(mostrar);
        lblCuentaRegresiva.setManaged(mostrar);
    }

    private void pintarDatos() {
        avatarDoctor.mostrar(cita.getDoctor().getIniciales(), cita.getDoctor().getNombre());
        lblNombreDoctor.setText(cita.getDoctor().getNombre());
        lblEspecialidadDoctor.setText(cita.getDoctor().getEspecialidad());
        lblFecha.setText(Formatos.fechaConDia(cita.getFecha()));
        lblHora.setText(Formatos.hora(cita.getHora()));
        lblLugar.setText(cita.getDoctor().getConsultorio());
        lblTipo.setText(cita.getTipo().getEtiqueta());
        lblMotivo.setText(cita.getMotivo());
        lblTelefono.setText(cita.getTelefonoContacto());
        lblCosto.setText(Formatos.dinero(cita.getCosto()));
    }

    private void pintarNotasYCalificacion() {
        boolean hayNotas = cita.getNotasMedico() != null && !cita.getNotasMedico().isBlank();
        cajaNotas.setVisible(hayNotas);
        cajaNotas.setManaged(hayNotas);
        if (hayNotas) {
            lblNotas.setText(cita.getNotasMedico());
        }

        boolean calificada = cita.estaCalificada();
        cajaCalificacion.setVisible(calificada);
        cajaCalificacion.setManaged(calificada);
        if (calificada) {
            estrellas.mostrar(cita.getCalificacion());
            boolean hayComentario = cita.getComentario() != null && !cita.getComentario().isBlank();
            lblComentario.setText(hayComentario ? cita.getComentario() : "");
            lblComentario.setVisible(hayComentario);
            lblComentario.setManaged(hayComentario);
        }
    }

    /** Linea de tiempo de la cita, del movimiento mas reciente al mas antiguo. */
    private void pintarBitacora() {
        contenedorBitacora.getChildren().clear();
        for (MovimientoCita movimiento : servicios.citas().historialDeCambios(cita)) {
            Label descripcion = new Label(movimiento.getDescripcion());
            descripcion.getStyleClass().add("dato-suave");
            descripcion.setWrapText(true);

            Label momento = new Label(Formatos.momento(movimiento.getMomento()));
            momento.getStyleClass().add("texto-tenue");

            VBox textos = new VBox(1, descripcion, momento);
            HBox fila = new HBox(10, new Icono(Icono.Tipo.RELOJ, 14, "icono-tenue"), textos);
            fila.setAlignment(Pos.TOP_LEFT);
            contenedorBitacora.getChildren().add(fila);
        }
    }

    /** Las acciones disponibles dependen del estado de la cita. */
    private void actualizarBotones() {
        boolean activa = cita.getEstado().esActiva();
        boolean pendiente = cita.getEstado() == EstadoCita.PENDIENTE;
        boolean porCalificar = cita.getEstado() == EstadoCita.ATENDIDA && !cita.estaCalificada();

        mostrar(btnConfirmar, pendiente);
        mostrar(btnCalificar, porCalificar);
        mostrar(btnReagendar, activa);
        mostrar(btnCancelar, activa);
    }

    private void mostrar(Button boton, boolean visible) {
        boton.setVisible(visible);
        boton.setManaged(visible);
    }

    // --- Acciones ----------------------------------------------------------

    @FXML
    private void alConfirmar() {
        try {
            servicios.citas().confirmar(cita);
            servicios.notificaciones().retirarPendienteDeConfirmar(usuarioActual(), cita);
            navegador.recargar();
            Aviso.exito("Asistencia confirmada. ¡Te esperamos!");
        } catch (ValidacionException e) {
            Dialogos.error("No se pudo confirmar", e.getMessage());
        }
    }

    @FXML
    private void alReagendar() {
        sesion.iniciarReagendado(cita);
        navegador.ir(Vista.SELECCIONAR_FECHA);
    }

    @FXML
    private void alCalificar() {
        navegador.ir(Vista.CALIFICAR);
    }

    @FXML
    private void alVerMedico() {
        sesion.setDoctorConsultado(cita.getDoctor());
        navegador.ir(Vista.PERFIL_DOCTOR);
    }

    @FXML
    private void alCancelar() {
        boolean acepta = Dialogos.confirmar("Cancelar cita",
                "¿Seguro que quieres cancelar tu cita con " + cita.getDoctor().getNombre()
                        + " del " + Formatos.fechaLarga(cita.getFecha()) + "?");
        if (!acepta) {
            return;
        }
        try {
            servicios.citas().cancelar(cita, null);
            servicios.notificaciones().avisarCancelacion(usuarioActual(), cita);
            navegador.irLimpiando(Vista.MIS_CITAS);
            Aviso.informacion("Cita " + cita.getFolio() + " cancelada");
        } catch (ValidacionException e) {
            Dialogos.error("No se pudo cancelar", e.getMessage());
        }
    }
}
