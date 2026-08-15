package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.componentes.Avatar;
import com.mycompany.proyectocitasmedicas.componentes.Aviso;
import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.modelo.Doctor;
import com.mycompany.proyectocitasmedicas.modelo.TipoConsulta;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import com.mycompany.proyectocitasmedicas.servicio.ValidacionException;
import com.mycompany.proyectocitasmedicas.util.Formatos;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Ultimo paso del agendado: resume lo elegido, pide el tipo de consulta y los
 * datos de contacto, calcula el costo y crea la cita.
 */
public class ConfirmarCitaControlador extends ControladorBase {

    private static final int LARGO_MAXIMO_MOTIVO = 200;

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
    private VBox contenedorTipos;
    @FXML
    private TextField txtNombrePaciente;
    @FXML
    private TextArea txtMotivo;
    @FXML
    private Label lblContadorMotivo;
    @FXML
    private TextField txtTelefono;
    @FXML
    private Label lblDetalleCosto;
    @FXML
    private Label lblCostoTotal;
    @FXML
    private Label lblMensaje;

    private TipoConsulta tipoElegido = TipoConsulta.PRIMERA_VEZ;

    @FXML
    private void initialize() {
        txtTelefono.textProperty().addListener((obs, anterior, nuevo) -> {
            String limpio = nuevo.replaceAll("\\D", "");
            if (limpio.length() > 10) {
                limpio = limpio.substring(0, 10);
            }
            if (!limpio.equals(nuevo)) {
                txtTelefono.setText(limpio);
            }
        });

        txtMotivo.textProperty().addListener((obs, anterior, nuevo) -> {
            if (nuevo.length() > LARGO_MAXIMO_MOTIVO) {
                txtMotivo.setText(nuevo.substring(0, LARGO_MAXIMO_MOTIVO));
                return;
            }
            lblContadorMotivo.setText(nuevo.length() + " / " + LARGO_MAXIMO_MOTIVO);
        });
    }

    @Override
    public void alMostrar() {
        if (!exigirSesion()) {
            return;
        }
        Doctor doctor = sesion.getDoctorSeleccionado();
        if (doctor == null || sesion.getFechaSeleccionada() == null || sesion.getHoraSeleccionada() == null) {
            // Falta informacion del paso anterior: regresamos a completarla.
            navegador.irLimpiando(Vista.BUSCAR_MEDICO);
            return;
        }

        avatarDoctor.mostrar(doctor.getIniciales(), doctor.getNombre());
        lblNombreDoctor.setText(doctor.getNombre());
        lblEspecialidadDoctor.setText(doctor.getEspecialidad());
        lblLugar.setText(doctor.getConsultorio());
        lblFecha.setText(Formatos.fechaConDia(sesion.getFechaSeleccionada()));
        lblHora.setText(Formatos.hora(sesion.getHoraSeleccionada()));

        // Los datos del paciente ya se conocen: se precargan y se pueden editar.
        txtNombrePaciente.setText(usuarioActual().getNombreCompleto());
        txtTelefono.setText(usuarioActual().getTelefono());

        pintarTipos();
        actualizarCosto();
        ocultarMensaje(lblMensaje);
    }

    /** Tarjetas seleccionables, una por tipo de consulta. */
    private void pintarTipos() {
        contenedorTipos.getChildren().clear();
        for (TipoConsulta tipo : TipoConsulta.values()) {
            contenedorTipos.getChildren().add(crearOpcion(tipo));
        }
    }

    private HBox crearOpcion(TipoConsulta tipo) {
        Label titulo = new Label(tipo.getEtiqueta());
        titulo.getStyleClass().add("opcion-titulo");

        Label detalle = new Label(tipo.getDescripcion());
        detalle.getStyleClass().add("opcion-detalle");

        VBox textos = new VBox(2, titulo, detalle);
        HBox.setHgrow(textos, Priority.ALWAYS);

        Label precio = new Label(Formatos.dinero(costoDe(tipo)));
        precio.getStyleClass().addAll("insignia", "insignia-costo");

        Region separador = new Region();
        HBox.setHgrow(separador, Priority.ALWAYS);

        HBox opcion = new HBox(10, textos, separador, precio);
        opcion.setAlignment(Pos.CENTER_LEFT);
        opcion.getStyleClass().add("opcion");
        if (tipo == tipoElegido) {
            opcion.getStyleClass().add("opcion-elegida");
        }
        opcion.setOnMouseClicked(evento -> {
            tipoElegido = tipo;
            pintarTipos();
            actualizarCosto();
        });
        return opcion;
    }

    private double costoDe(TipoConsulta tipo) {
        return tipo.calcularCosto(sesion.getDoctorSeleccionado().getCostoConsulta());
    }

    private void actualizarCosto() {
        lblCostoTotal.setText(Formatos.dinero(costoDe(tipoElegido)));
        lblDetalleCosto.setText(tipoElegido.getEtiqueta() + " · tarifa base "
                + Formatos.dinero(sesion.getDoctorSeleccionado().getCostoConsulta()));
    }

    @FXML
    private void alEnviarSolicitud() {
        try {
            Cita cita = servicios.citas().agendar(
                    usuarioActual(),
                    sesion.getDoctorSeleccionado(),
                    sesion.getFechaSeleccionada(),
                    sesion.getHoraSeleccionada(),
                    tipoElegido,
                    txtNombrePaciente.getText(),
                    txtMotivo.getText(),
                    txtTelefono.getText());

            // La cita nueva puede disparar avisos de inmediato (por ejemplo si
            // es para manana y el recordatorio esta a 24 horas).
            servicios.notificaciones().generar(usuarioActual(),
                    servicios.citas().listarPorPaciente(usuarioActual()),
                    servicios.expediente().obtenerPreferencias(usuarioActual()));

            sesion.limpiarBorrador();
            sesion.setCitaSeleccionada(cita);
            navegador.irLimpiando(Vista.MIS_CITAS);
            Aviso.exito("Cita " + cita.getFolio() + " registrada para el "
                    + Formatos.fechaLarga(cita.getFecha()) + " a las " + Formatos.hora(cita.getHora()));
        } catch (ValidacionException e) {
            mostrarError(lblMensaje, e.getMessage());
        }
    }
}
