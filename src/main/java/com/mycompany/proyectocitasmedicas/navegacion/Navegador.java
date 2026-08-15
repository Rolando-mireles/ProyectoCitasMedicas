package com.mycompany.proyectocitasmedicas.navegacion;

import com.mycompany.proyectocitasmedicas.App;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Cambia la pantalla activa dentro de una unica escena y mantiene la pila para
 * el boton de regresar.
 *
 * <p>La raiz de la escena es un {@link StackPane} con dos capas: abajo la
 * pantalla actual, arriba una capa transparente donde aparecen los avisos
 * flotantes. Asi un aviso puede sobrevivir a un cambio de pantalla y no hay que
 * reservarle espacio en cada FXML.</p>
 */
public final class Navegador {

    private static final String HOJA_ESTILOS = "css/estilos.css";
    private static final String TITULO_APP = "MediCita";
    private static final Duration DURACION_TRANSICION = Duration.millis(180);

    public static final double ANCHO = 420;
    public static final double ALTO = 800;

    private static Navegador instancia;

    private Stage escenario;
    private Scene escena;
    private StackPane contenedor;
    private VBox capaAvisos;

    private Vista vistaActual;
    private final Deque<Vista> historial = new ArrayDeque<>();

    private Navegador() {
    }

    public static synchronized Navegador getInstancia() {
        if (instancia == null) {
            instancia = new Navegador();
        }
        return instancia;
    }

    /** Crea la escena unica y muestra la primera pantalla. */
    public void iniciar(Stage escenario, Vista vistaInicial) {
        this.escenario = escenario;

        this.capaAvisos = new VBox(8);
        capaAvisos.setAlignment(Pos.BOTTOM_CENTER);
        capaAvisos.setPadding(new Insets(0, 16, 88, 16));
        // La capa no debe robarle los clics a la pantalla que tiene debajo.
        capaAvisos.setPickOnBounds(false);
        capaAvisos.setMouseTransparent(true);

        PantallaCargada pantalla = cargar(vistaInicial);
        this.contenedor = new StackPane(pantalla.raiz, capaAvisos);
        this.escena = new Scene(contenedor, ANCHO, ALTO);
        aplicarHojaDeEstilos();

        this.vistaActual = vistaInicial;
        escenario.setTitle(TITULO_APP + " - " + vistaInicial.getTitulo());
        escenario.setScene(escena);
        escenario.setMinWidth(ANCHO);
        escenario.setMinHeight(620);
        escenario.show();

        pantalla.avisarAlControlador();
    }

    /** Navega hacia adelante y guarda la pantalla actual en el historial. */
    public void ir(Vista vista) {
        if (vistaActual != null) {
            historial.push(vistaActual);
        }
        mostrar(vista);
    }

    /**
     * Navega sin apilar y limpia el historial. Se usa al iniciar o cerrar
     * sesion y en la barra inferior, donde no tiene sentido "regresar".
     */
    public void irLimpiando(Vista vista) {
        historial.clear();
        mostrar(vista);
    }

    /** Regresa a la pantalla anterior; si no hay, se queda donde esta. */
    public void volver() {
        if (!historial.isEmpty()) {
            mostrar(historial.pop());
        }
    }

    public boolean puedeVolver() {
        return !historial.isEmpty();
    }

    /** Vuelve a cargar la pantalla actual para refrescar los datos. */
    public void recargar() {
        if (vistaActual != null) {
            mostrar(vistaActual);
        }
    }

    public Vista getVistaActual() {
        return vistaActual;
    }

    /** La ventana principal, para colgar de ella los dialogos modales. */
    public Stage getEscenario() {
        return escenario;
    }

    /** Capa superior donde se insertan los avisos flotantes. */
    public Pane getCapaAvisos() {
        return capaAvisos;
    }

    /**
     * Monta la vista con una transicion corta y solo despues avisa al
     * controlador, para que este pueda navegar a otra pantalla desde
     * {@code alMostrar()} sin pelearse con la carga en curso.
     */
    private void mostrar(Vista vista) {
        PantallaCargada pantalla = cargar(vista);
        contenedor.getChildren().set(0, pantalla.raiz);
        vistaActual = vista;
        escenario.setTitle(TITULO_APP + " - " + vista.getTitulo());

        animarEntrada(pantalla.raiz);
        pantalla.avisarAlControlador();
    }

    /** Aparicion suave: la pantalla entra subiendo unos pixeles. */
    private void animarEntrada(Parent raiz) {
        FadeTransition aparicion = new FadeTransition(DURACION_TRANSICION, raiz);
        aparicion.setFromValue(0);
        aparicion.setToValue(1);

        TranslateTransition deslizamiento = new TranslateTransition(DURACION_TRANSICION, raiz);
        deslizamiento.setFromY(12);
        deslizamiento.setToY(0);
        deslizamiento.setInterpolator(Interpolator.EASE_OUT);

        aparicion.play();
        deslizamiento.play();
    }

    private PantallaCargada cargar(Vista vista) {
        URL url = App.class.getResource(vista.getRuta());
        if (url == null) {
            throw new IllegalStateException("No se encontro la vista: " + vista.getRuta());
        }
        try {
            FXMLLoader cargador = new FXMLLoader(url);
            Parent raiz = cargador.load();
            return new PantallaCargada(raiz, cargador.getController());
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo cargar " + vista.getRuta(), e);
        }
    }

    private void aplicarHojaDeEstilos() {
        URL css = App.class.getResource(HOJA_ESTILOS);
        if (css == null) {
            throw new IllegalStateException("No se encontro la hoja de estilos: " + HOJA_ESTILOS);
        }
        escena.getStylesheets().add(css.toExternalForm());
    }

    /** Par raiz + controlador que devuelve la carga de un FXML. */
    private static final class PantallaCargada {

        private final Parent raiz;
        private final Object controlador;

        private PantallaCargada(Parent raiz, Object controlador) {
            this.raiz = raiz;
            this.controlador = controlador;
        }

        private void avisarAlControlador() {
            if (controlador instanceof ControladorBase) {
                ((ControladorBase) controlador).alMostrar();
            }
        }
    }
}
