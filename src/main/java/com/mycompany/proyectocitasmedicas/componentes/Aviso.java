package com.mycompany.proyectocitasmedicas.componentes;

import com.mycompany.proyectocitasmedicas.navegacion.Navegador;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

/**
 * Aviso flotante que aparece abajo de la pantalla y se va solo.
 *
 * <p>Se usa para confirmar acciones que salieron bien. A diferencia de un
 * dialogo, no interrumpe: el usuario puede seguir navegando mientras lo lee.
 * Los dialogos quedan para lo que si exige una decision.</p>
 */
public final class Aviso extends HBox {

    private static final Duration ENTRADA = Duration.millis(200);
    private static final Duration LECTURA = Duration.seconds(2.8);
    private static final Duration SALIDA = Duration.millis(260);

    /** Ancho tope para que el aviso no se estire de lado a lado. */
    private static final double ANCHO_MAXIMO = 360;

    private Aviso(String mensaje, Icono.Tipo icono, String claseCss) {
        super(10);
        getStyleClass().addAll("aviso", claseCss);
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(12, 16, 12, 14));
        setMaxWidth(ANCHO_MAXIMO);

        Label texto = new Label(mensaje);
        texto.getStyleClass().add("aviso-texto");
        texto.setWrapText(true);

        getChildren().addAll(new Icono(icono, 18, "icono-aviso"), texto);
    }

    public static void exito(String mensaje) {
        mostrar(new Aviso(mensaje, Icono.Tipo.PALOMA, "aviso-exito"));
    }

    public static void informacion(String mensaje) {
        mostrar(new Aviso(mensaje, Icono.Tipo.INFORMACION, "aviso-info"));
    }

    public static void error(String mensaje) {
        mostrar(new Aviso(mensaje, Icono.Tipo.EQUIS, "aviso-error"));
    }

    private static void mostrar(Aviso aviso) {
        Pane capa = Navegador.getInstancia().getCapaAvisos();
        if (capa == null) {
            return;
        }
        capa.getChildren().add(aviso);

        TranslateTransition entrada = new TranslateTransition(ENTRADA, aviso);
        entrada.setFromY(24);
        entrada.setToY(0);

        FadeTransition aparicion = new FadeTransition(ENTRADA, aviso);
        aparicion.setFromValue(0);
        aparicion.setToValue(1);

        FadeTransition desaparicion = new FadeTransition(SALIDA, aviso);
        desaparicion.setFromValue(1);
        desaparicion.setToValue(0);

        SequentialTransition secuencia = new SequentialTransition(
                aparicion, new PauseTransition(LECTURA), desaparicion);
        secuencia.setOnFinished(evento -> capa.getChildren().remove(aviso));

        entrada.play();
        secuencia.play();
    }
}
