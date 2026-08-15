package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.componentes.Avatar;
import com.mycompany.proyectocitasmedicas.componentes.Estrellas;
import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.modelo.Doctor;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import com.mycompany.proyectocitasmedicas.util.Formatos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Ficha del medico: datos profesionales, agenda, tarifa y opiniones de otros
 * pacientes. Desde aqui arranca el agendado.
 */
public class PerfilDoctorControlador extends ControladorBase {

    /** Cuantas opiniones se muestran, de la mas reciente hacia atras. */
    private static final int MAXIMO_OPINIONES = 3;

    @FXML
    private Avatar avatarDoctor;
    @FXML
    private Label lblNombre;
    @FXML
    private Label lblEspecialidad;
    @FXML
    private Label lblExperiencia;
    @FXML
    private Estrellas estrellas;
    @FXML
    private Label lblPromedio;
    @FXML
    private Label lblResenas;
    @FXML
    private Label lblCosto;
    @FXML
    private Label lblCedula;
    @FXML
    private Label lblConsultorio;
    @FXML
    private Label lblDias;
    @FXML
    private Label lblHorarios;
    @FXML
    private Label lblCostoDetalle;
    @FXML
    private Label lblBiografia;
    @FXML
    private Label lblProximoCupo;
    @FXML
    private Label lblTituloOpiniones;
    @FXML
    private VBox contenedorOpiniones;
    @FXML
    private Button btnAgendar;

    private Doctor doctor;

    @Override
    public void alMostrar() {
        if (!exigirSesion()) {
            return;
        }
        doctor = sesion.getDoctorConsultado();
        if (doctor == null) {
            navegador.irLimpiando(Vista.BUSCAR_MEDICO);
            return;
        }

        pintarEncabezado();
        pintarDatos();
        pintarDisponibilidad();
        pintarOpiniones();
    }

    private void pintarEncabezado() {
        avatarDoctor.mostrar(doctor.getIniciales(), doctor.getNombre());
        avatarDoctor.agrandar();
        lblNombre.setText(doctor.getNombre());
        lblEspecialidad.setText(doctor.getEspecialidad());
        lblExperiencia.setText(Formatos.experiencia(doctor.getAniosExperiencia()));

        estrellas.mostrar((int) Math.round(doctor.getCalificacionPromedio()));
        lblPromedio.setText(Formatos.calificacion(doctor.getCalificacionPromedio(), doctor.getTotalResenas()));
        lblResenas.setText(doctor.tieneResenas()
                ? "(" + doctor.getTotalResenas() + (doctor.getTotalResenas() == 1 ? " opinion)" : " opiniones)")
                : "");
        lblCosto.setText(Formatos.dinero(doctor.getCostoConsulta()));
    }

    private void pintarDatos() {
        lblCedula.setText(doctor.getCedula() == null ? "No disponible" : doctor.getCedula());
        lblConsultorio.setText(doctor.getConsultorio());
        lblDias.setText(doctor.getAgenda().resumenDias());
        lblHorarios.setText(resumenDeHorarios());
        lblCostoDetalle.setText(Formatos.dinero(doctor.getCostoConsulta()));
        lblBiografia.setText(doctor.getBiografia() == null
                ? "Sin semblanza registrada."
                : doctor.getBiografia());
    }

    /** Ejemplo: "9:00 a.m. a 5:00 p.m.". Toma el primer y ultimo horario. */
    private String resumenDeHorarios() {
        LocalTime primera = null;
        LocalTime ultima = null;
        for (java.time.DayOfWeek dia : doctor.getDiasQueAtiende()) {
            for (LocalTime hora : doctor.horariosDe(dia)) {
                if (primera == null || hora.isBefore(primera)) {
                    primera = hora;
                }
                if (ultima == null || hora.isAfter(ultima)) {
                    ultima = hora;
                }
            }
        }
        if (primera == null) {
            return "Sin agenda";
        }
        return Formatos.hora(primera) + " a " + Formatos.hora(ultima);
    }

    private void pintarDisponibilidad() {
        Optional<LocalDate> proximo = servicios.citas().primerDiaConCupo(doctor, usuarioActual());
        boolean hayCupo = proximo.isPresent();

        btnAgendar.setDisable(!hayCupo);
        if (hayCupo) {
            LocalDate dia = proximo.get();
            String cuando = dia.equals(LocalDate.now()) ? "hoy mismo" : "el " + Formatos.fechaConDia(dia);
            lblProximoCupo.setText("Proxima disponibilidad: " + cuando + ".");
        } else {
            lblProximoCupo.setText("Este medico no tiene cupo en los proximos dos meses.");
        }
    }

    private void pintarOpiniones() {
        List<Cita> opiniones = servicios.citas().opinionesDe(doctor, MAXIMO_OPINIONES);

        contenedorOpiniones.getChildren().clear();
        boolean hay = !opiniones.isEmpty();
        lblTituloOpiniones.setVisible(hay);
        lblTituloOpiniones.setManaged(hay);
        contenedorOpiniones.setVisible(hay);
        contenedorOpiniones.setManaged(hay);

        for (Cita cita : opiniones) {
            contenedorOpiniones.getChildren().add(construirOpinion(cita));
        }
    }

    private VBox construirOpinion(Cita cita) {
        Estrellas puntaje = new Estrellas(13);
        puntaje.mostrar(cita.getCalificacion());

        Label fecha = new Label(Formatos.fechaCorta(cita.getFecha()));
        fecha.getStyleClass().add("texto-tenue");

        // Las opiniones se firman con iniciales, no con el nombre completo.
        Label autor = new Label(cita.getPaciente().getIniciales());
        autor.getStyleClass().add("dato");

        Region separador = new Region();
        HBox.setHgrow(separador, Priority.ALWAYS);

        HBox cabecera = new HBox(8, autor, puntaje, separador, fecha);
        cabecera.setAlignment(Pos.CENTER_LEFT);

        VBox tarjeta = new VBox(6, cabecera);
        tarjeta.getStyleClass().add("tarjeta-plana");
        tarjeta.setPadding(new Insets(12, 14, 12, 14));

        if (cita.getComentario() != null && !cita.getComentario().isBlank()) {
            Label comentario = new Label(cita.getComentario());
            comentario.getStyleClass().add("parrafo");
            comentario.setWrapText(true);
            tarjeta.getChildren().add(comentario);
        }
        return tarjeta;
    }

    @FXML
    private void alAgendar() {
        sesion.iniciarAgendado(doctor);
        navegador.ir(Vista.SELECCIONAR_FECHA);
    }
}
