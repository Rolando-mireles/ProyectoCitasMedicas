package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.componentes.Icono;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Preguntas frecuentes con buscador. Cada tarjeta se despliega al tocarla.
 */
public class AyudaControlador extends ControladorBase {

    /** Par pregunta / respuesta del catalogo de ayuda. */
    private record Pregunta(String titulo, String respuesta) {

        boolean coincideCon(String filtro) {
            return (titulo + " " + respuesta).toLowerCase().contains(filtro);
        }
    }

    private static final List<Pregunta> PREGUNTAS = List.of(
            new Pregunta("¿Como agendo una cita?",
                    "Entra a Inicio y toca Agendar cita. Elige la especialidad, despues el medico, "
                            + "luego el dia y la hora, y por ultimo confirma tus datos. La cita queda "
                            + "en estado Pendiente hasta que confirmes tu asistencia."),
            new Pregunta("¿Por que no puedo elegir ciertos dias?",
                    "Cada medico atiende solo algunos dias de la semana. En el calendario, los dias "
                            + "sin cupo aparecen en gris y los que si tienen espacio van subrayados. "
                            + "Tampoco se puede agendar en el pasado ni con menos de una hora de "
                            + "anticipacion."),
            new Pregunta("¿Puedo cambiar la fecha de una cita?",
                    "Si. Abre la cita desde Mis citas y toca Reagendar. Al mover una cita vuelve a "
                            + "quedar Pendiente, porque el consultorio necesita aprobar el cambio."),
            new Pregunta("¿Como cancelo una cita?",
                    "Desde el detalle de la cita, con el boton Cancelar cita. Solo se pueden cancelar "
                            + "las citas Pendientes o Confirmadas; una vez atendida ya no se modifica."),
            new Pregunta("¿Que significa cada estado?",
                    "Pendiente: falta que confirmes tu asistencia. Confirmada: el consultorio te "
                            + "espera. Atendida: la consulta ya ocurrio y paso a tu historial. "
                            + "Cancelada: no se llevara a cabo."),
            new Pregunta("¿Cuantas citas puedo tener al mismo tiempo?",
                    "Hasta cinco citas activas. Ademas no puedes tener dos citas a la misma hora, "
                            + "aunque sean con medicos distintos."),
            new Pregunta("¿Como se calcula el costo?",
                    "Cada medico tiene su tarifa base. Un seguimiento cuesta 70% de esa tarifa, una "
                            + "primera vez el 100% y una urgencia el 150%. El total se muestra antes "
                            + "de enviar la solicitud."),
            new Pregunta("¿Para que sirve mi ficha medica?",
                    "Guarda tu tipo de sangre, alergias, padecimientos y contacto de emergencia. "
                            + "Es informacion util para el consultorio, sobre todo en una urgencia. "
                            + "La encuentras en Perfil, Mi ficha medica."),
            new Pregunta("¿Como califico a un medico?",
                    "Cuando una consulta pasa a Atendida puedes calificarla de una a cinco estrellas "
                            + "y dejar un comentario. Solo se puede calificar una vez, y el promedio "
                            + "del medico sale de esas calificaciones."),
            new Pregunta("¿Donde se guardan mis datos?",
                    "En un archivo de base de datos en tu propia computadora, no en internet. Puedes "
                            + "ver su ubicacion exacta en Configuracion."),
            new Pregunta("Olvide mi contrasena, ¿que hago?",
                    "En la pantalla de inicio de sesion toca ¿Olvidaste tu contrasena? Vas a necesitar "
                            + "el correo y el telefono con los que te registraste."),
            new Pregunta("¿Puedo cambiar mi correo?",
                    "No. El correo identifica tu cuenta y a el estan ligadas todas tus citas. Si "
                            + "necesitas otro correo tendrias que crear una cuenta nueva."));

    @FXML
    private TextField txtBuscar;
    @FXML
    private VBox contenedorPreguntas;
    @FXML
    private VBox cajaVacia;

    @FXML
    private void initialize() {
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> pintar());
    }

    @Override
    public void alMostrar() {
        pintar();
    }

    private void pintar() {
        List<Pregunta> encontradas = filtrar();

        contenedorPreguntas.getChildren().clear();
        for (Pregunta pregunta : encontradas) {
            contenedorPreguntas.getChildren().add(construirTarjeta(pregunta));
        }

        boolean vacio = encontradas.isEmpty();
        cajaVacia.setVisible(vacio);
        cajaVacia.setManaged(vacio);
    }

    private List<Pregunta> filtrar() {
        String texto = txtBuscar.getText();
        if (texto == null || texto.isBlank()) {
            return PREGUNTAS;
        }
        String filtro = texto.trim().toLowerCase();
        List<Pregunta> resultado = new ArrayList<>();
        for (Pregunta pregunta : PREGUNTAS) {
            if (pregunta.coincideCon(filtro)) {
                resultado.add(pregunta);
            }
        }
        return resultado;
    }

    /** Tarjeta plegable: la respuesta aparece al tocar la pregunta. */
    private VBox construirTarjeta(Pregunta pregunta) {
        Label titulo = new Label(pregunta.titulo());
        titulo.getStyleClass().add("dato");
        titulo.setWrapText(true);
        HBox.setHgrow(titulo, Priority.ALWAYS);

        Icono flecha = new Icono(Icono.Tipo.CHEVRON_DERECHA, 16, "icono-tenue");

        HBox cabecera = new HBox(10, titulo, flecha);
        cabecera.setAlignment(Pos.CENTER_LEFT);

        Label respuesta = new Label(pregunta.respuesta());
        respuesta.getStyleClass().add("parrafo");
        respuesta.setWrapText(true);
        respuesta.setVisible(false);
        respuesta.setManaged(false);

        VBox tarjeta = new VBox(8, cabecera, respuesta);
        tarjeta.getStyleClass().add("tarjeta-pregunta");
        tarjeta.setPadding(new Insets(14));
        tarjeta.setOnMouseClicked(evento -> {
            boolean abierta = !respuesta.isVisible();
            respuesta.setVisible(abierta);
            respuesta.setManaged(abierta);
            flecha.setTipo(abierta ? Icono.Tipo.CHEVRON_ABAJO : Icono.Tipo.CHEVRON_DERECHA);
        });
        return tarjeta;
    }
}
