package com.mycompany.proyectocitasmedicas.navegacion;

import com.mycompany.proyectocitasmedicas.App;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Cambia la pantalla activa reemplazando la raiz de una unica escena y
 * mantiene la pila para el boton de regresar.
 */
public final class Navegador {

    private static final String HOJA_ESTILOS = "css/estilos.css";
    private static final String TITULO_APP = "MediCita";

    public static final double ANCHO = 400;
    public static final double ALTO = 780;

    private static Navegador instancia;

    private Stage escenario;
    private Scene escena;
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

        PantallaCargada pantalla = cargar(vistaInicial);
        this.escena = new Scene(pantalla.raiz, ANCHO, ALTO);
        aplicarHojaDeEstilos();

        this.vistaActual = vistaInicial;
        escenario.setTitle(TITULO_APP + " - " + vistaInicial.getTitulo());
        escenario.setScene(escena);
        escenario.setMinWidth(ANCHO);
        escenario.setMinHeight(560);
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

    /** La ventana principal, para colgar de ella los dialogos modales. */
    public Stage getEscenario() {
        return escenario;
    }

    /**
     * Monta la vista y solo despues avisa al controlador, para que este pueda
     * navegar a otra pantalla desde {@code alMostrar()} sin pelearse con la
     * carga en curso.
     */
    private void mostrar(Vista vista) {
        PantallaCargada pantalla = cargar(vista);
        escena.setRoot(pantalla.raiz);
        vistaActual = vista;
        escenario.setTitle(TITULO_APP + " - " + vista.getTitulo());
        pantalla.avisarAlControlador();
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
