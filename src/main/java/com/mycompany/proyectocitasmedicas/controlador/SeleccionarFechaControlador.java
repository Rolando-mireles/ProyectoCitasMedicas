package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.componentes.Avatar;
import com.mycompany.proyectocitasmedicas.componentes.Aviso;
import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.modelo.Doctor;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Sesion;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import com.mycompany.proyectocitasmedicas.servicio.ValidacionException;
import com.mycompany.proyectocitasmedicas.util.Formatos;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;

/**
 * Calendario funcional: dibuja el mes, marca los dias con cupo real y muestra
 * solo los horarios que el medico tiene libres. Sirve tanto para agendar una
 * cita nueva como para reagendar una existente.
 */
public class SeleccionarFechaControlador extends ControladorBase {

    /** Cuantos meses hacia adelante se permite agendar. */
    private static final int MESES_MAXIMOS = 3;

    @FXML
    private Label lblTitulo;
    @FXML
    private Label lblPaso;
    @FXML
    private Avatar avatarDoctor;
    @FXML
    private Label lblNombreDoctor;
    @FXML
    private Label lblEspecialidadDoctor;
    @FXML
    private Label lblDiasDoctor;
    @FXML
    private Label lblMes;
    @FXML
    private Button btnMesAnterior;
    @FXML
    private Button btnMesSiguiente;
    @FXML
    private GridPane rejillaDias;
    @FXML
    private Label lblTituloHoras;
    @FXML
    private FlowPane contenedorHoras;
    @FXML
    private Label lblSinHoras;
    @FXML
    private Label lblMensaje;
    @FXML
    private Button btnSiguiente;

    private Doctor doctor;
    private YearMonth mesVisible;

    @Override
    public void alMostrar() {
        if (!exigirSesion()) {
            return;
        }
        doctor = sesion.getDoctorSeleccionado();
        if (doctor == null) {
            // Sin medico elegido no hay nada que calendarizar.
            navegador.irLimpiando(Vista.BUSCAR_MEDICO);
            return;
        }

        boolean reagendando = sesion.getModo() == Sesion.Modo.REAGENDAR;
        lblTitulo.setText(reagendando ? "Reagendar cita" : "Elige fecha y hora");
        lblPaso.setText(reagendando ? "Mueve tu cita a otro momento" : "Paso 2 de 3");
        btnSiguiente.setText(reagendando ? "Guardar cambio" : "Continuar");

        avatarDoctor.mostrar(doctor.getIniciales(), doctor.getNombre());
        lblNombreDoctor.setText(doctor.getNombre());
        lblEspecialidadDoctor.setText(doctor.getEspecialidad());
        lblDiasDoctor.setText("Atiende " + doctor.getAgenda().resumenDias());

        LocalDate referencia = sesion.getFechaSeleccionada() != null
                ? sesion.getFechaSeleccionada()
                : LocalDate.now();
        mesVisible = YearMonth.from(referencia);

        ocultarMensaje(lblMensaje);
        dibujarCalendario();
        dibujarHorarios();
    }

    // --- Calendario --------------------------------------------------------

    private void dibujarCalendario() {
        rejillaDias.getChildren().clear();
        lblMes.setText(Formatos.mesYAnio(mesVisible.atDay(1)));

        YearMonth mesMinimo = YearMonth.from(LocalDate.now());
        YearMonth mesMaximo = mesMinimo.plusMonths(MESES_MAXIMOS);
        btnMesAnterior.setDisable(!mesVisible.isAfter(mesMinimo));
        btnMesSiguiente.setDisable(!mesVisible.isBefore(mesMaximo));

        dibujarEncabezadosDeSemana();

        LocalDate hoy = LocalDate.now();
        LocalDate primerDia = mesVisible.atDay(1);
        // La semana arranca en lunes: lunes = columna 0, domingo = columna 6.
        int columna = primerDia.getDayOfWeek().getValue() - 1;
        int fila = 1;

        for (int dia = 1; dia <= mesVisible.lengthOfMonth(); dia++) {
            LocalDate fecha = mesVisible.atDay(dia);
            rejillaDias.add(crearBotonDia(fecha, hoy), columna, fila);

            columna++;
            if (columna > 6) {
                columna = 0;
                fila++;
            }
        }
    }

    private void dibujarEncabezadosDeSemana() {
        DayOfWeek[] dias = {DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY};
        for (int i = 0; i < dias.length; i++) {
            String nombre = dias[i].getDisplayName(TextStyle.SHORT, Formatos.ES_MX).replace(".", "");
            Label etiqueta = new Label(nombre.toUpperCase(Formatos.ES_MX));
            etiqueta.getStyleClass().add("dia-semana");
            rejillaDias.add(etiqueta, i, 0);
        }
    }

    /**
     * Un dia solo es elegible si no quedo atras, el medico atiende ese dia de
     * la semana y ademas queda al menos un horario libre.
     */
    private Button crearBotonDia(LocalDate fecha, LocalDate hoy) {
        Button boton = new Button(String.valueOf(fecha.getDayOfMonth()));
        boton.getStyleClass().add("dia");

        boolean pasado = fecha.isBefore(hoy);
        boolean conCupo = !pasado && !horariosDe(fecha).isEmpty();

        if (!conCupo) {
            boton.getStyleClass().add("dia-deshabilitado");
            boton.setDisable(true);
        } else {
            boton.getStyleClass().add("dia-con-cupo");
        }

        if (fecha.equals(sesion.getFechaSeleccionada())) {
            boton.getStyleClass().add("dia-elegido");
        } else if (fecha.equals(hoy)) {
            boton.getStyleClass().add("dia-hoy");
        }

        boton.setOnAction(evento -> alElegirDia(fecha));
        return boton;
    }

    private void alElegirDia(LocalDate fecha) {
        sesion.setFechaSeleccionada(fecha);
        // Cambiar de dia invalida la hora elegida antes.
        sesion.setHoraSeleccionada(null);
        ocultarMensaje(lblMensaje);
        dibujarCalendario();
        dibujarHorarios();
    }

    @FXML
    private void alMesAnterior() {
        mesVisible = mesVisible.minusMonths(1);
        dibujarCalendario();
    }

    @FXML
    private void alMesSiguiente() {
        mesVisible = mesVisible.plusMonths(1);
        dibujarCalendario();
    }

    // --- Horarios ----------------------------------------------------------

    private List<LocalTime> horariosDe(LocalDate fecha) {
        return servicios.citas().horariosDisponibles(doctor, usuarioActual(), fecha, folioQueSeIgnora());
    }

    private void dibujarHorarios() {
        contenedorHoras.getChildren().clear();
        LocalDate fecha = sesion.getFechaSeleccionada();

        if (fecha == null) {
            lblTituloHoras.setText("Horarios disponibles");
            mostrarAvisoDeHoras("Elige un dia del calendario para ver los horarios.");
            return;
        }

        lblTituloHoras.setText("Horarios del " + Formatos.fechaConDia(fecha).toLowerCase(Formatos.ES_MX));
        List<LocalTime> disponibles = horariosDe(fecha);

        if (disponibles.isEmpty()) {
            mostrarAvisoDeHoras("No queda cupo ese dia. Prueba con otra fecha.");
            return;
        }

        for (LocalTime hora : disponibles) {
            contenedorHoras.getChildren().add(crearChipHora(hora));
        }
        ocultarAvisoDeHoras();
    }

    private Button crearChipHora(LocalTime hora) {
        Button chip = new Button(Formatos.hora(hora));
        chip.getStyleClass().add("chip-hora");
        if (hora.equals(sesion.getHoraSeleccionada())) {
            chip.getStyleClass().add("chip-hora-elegida");
        }
        chip.setOnAction(evento -> {
            sesion.setHoraSeleccionada(hora);
            ocultarMensaje(lblMensaje);
            dibujarHorarios();
        });
        return chip;
    }

    private void mostrarAvisoDeHoras(String texto) {
        lblSinHoras.setText(texto);
        lblSinHoras.setVisible(true);
        lblSinHoras.setManaged(true);
        contenedorHoras.setVisible(false);
        contenedorHoras.setManaged(false);
    }

    private void ocultarAvisoDeHoras() {
        lblSinHoras.setVisible(false);
        lblSinHoras.setManaged(false);
        contenedorHoras.setVisible(true);
        contenedorHoras.setManaged(true);
    }

    /** Al reagendar, el horario actual de la cita no cuenta como ocupado. */
    private String folioQueSeIgnora() {
        Cita cita = sesion.getCitaSeleccionada();
        return sesion.getModo() == Sesion.Modo.REAGENDAR && cita != null ? cita.getFolio() : null;
    }

    // --- Continuar ---------------------------------------------------------

    @FXML
    private void alSiguiente() {
        if (sesion.getFechaSeleccionada() == null) {
            mostrarError(lblMensaje, "Selecciona un dia en el calendario.");
            return;
        }
        if (sesion.getHoraSeleccionada() == null) {
            mostrarError(lblMensaje, "Selecciona un horario disponible.");
            return;
        }

        if (sesion.getModo() == Sesion.Modo.REAGENDAR) {
            guardarReagendado();
        } else {
            navegador.ir(Vista.CONFIRMAR_CITA);
        }
    }

    private void guardarReagendado() {
        Cita cita = sesion.getCitaSeleccionada();
        try {
            servicios.citas().reagendar(cita, sesion.getFechaSeleccionada(), sesion.getHoraSeleccionada());
            sesion.limpiarBorrador();
            navegador.irLimpiando(Vista.MIS_CITAS);
            Aviso.exito("Cita movida al " + Formatos.fechaLarga(cita.getFecha())
                    + " a las " + Formatos.hora(cita.getHora()));
        } catch (ValidacionException e) {
            mostrarError(lblMensaje, e.getMessage());
            dibujarHorarios();
        }
    }
}
