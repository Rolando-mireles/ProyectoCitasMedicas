package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.componentes.Aviso;
import com.mycompany.proyectocitasmedicas.modelo.FichaMedica;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.servicio.ValidacionException;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;

/**
 * Ficha clinica del paciente: tipo de sangre, antecedentes y contacto de
 * emergencia. Todo es opcional y se puede ir llenando poco a poco.
 */
public class FichaMedicaControlador extends ControladorBase {

    @FXML
    private Label lblProgreso;
    @FXML
    private FlowPane contenedorTiposSangre;
    @FXML
    private TextArea txtAlergias;
    @FXML
    private TextArea txtPadecimientos;
    @FXML
    private TextArea txtMedicamentos;
    @FXML
    private TextField txtContactoNombre;
    @FXML
    private TextField txtContactoTelefono;
    @FXML
    private Label lblMensaje;

    private FichaMedica ficha;

    @FXML
    private void initialize() {
        txtContactoTelefono.textProperty().addListener((obs, anterior, nuevo) -> {
            String limpio = nuevo.replaceAll("\\D", "");
            if (limpio.length() > 10) {
                limpio = limpio.substring(0, 10);
            }
            if (!limpio.equals(nuevo)) {
                txtContactoTelefono.setText(limpio);
            }
        });
    }

    @Override
    public void alMostrar() {
        if (!exigirSesion()) {
            return;
        }
        ficha = servicios.expediente().obtenerFicha(usuarioActual());

        txtAlergias.setText(vacioSiNulo(ficha.getAlergias()));
        txtPadecimientos.setText(vacioSiNulo(ficha.getPadecimientos()));
        txtMedicamentos.setText(vacioSiNulo(ficha.getMedicamentos()));
        txtContactoNombre.setText(vacioSiNulo(ficha.getContactoNombre()));
        txtContactoTelefono.setText(vacioSiNulo(ficha.getContactoTelefono()));

        pintarTiposDeSangre();
        actualizarProgreso();
        ocultarMensaje(lblMensaje);
    }

    private String vacioSiNulo(String valor) {
        return valor == null ? "" : valor;
    }

    /** Chips seleccionables, uno por grupo sanguineo. */
    private void pintarTiposDeSangre() {
        contenedorTiposSangre.getChildren().clear();
        for (String tipo : FichaMedica.TIPOS_DE_SANGRE) {
            Button chip = new Button(tipo);
            chip.getStyleClass().add("chip-filtro");
            if (tipo.equals(ficha.getTipoSangre())) {
                chip.getStyleClass().add("chip-filtro-activo");
            }
            chip.setOnAction(evento -> {
                ficha.setTipoSangre(tipo);
                pintarTiposDeSangre();
                actualizarProgreso();
            });
            contenedorTiposSangre.getChildren().add(chip);
        }
    }

    /** Cuenta sobre lo que el usuario lleva escrito, no sobre lo ya guardado. */
    private void actualizarProgreso() {
        volcarCampos();
        int llenos = ficha.camposLlenos();
        lblProgreso.setText(ficha.estaCompleta()
                ? "Ficha completa"
                : llenos + " de " + ficha.totalCampos() + " apartados llenos");
    }

    private void volcarCampos() {
        ficha.setAlergias(txtAlergias.getText());
        ficha.setPadecimientos(txtPadecimientos.getText());
        ficha.setMedicamentos(txtMedicamentos.getText());
        ficha.setContactoNombre(txtContactoNombre.getText());
        ficha.setContactoTelefono(txtContactoTelefono.getText());
    }

    @FXML
    private void alGuardar() {
        volcarCampos();
        try {
            servicios.expediente().guardarFicha(ficha);
            actualizarProgreso();
            ocultarMensaje(lblMensaje);
            navegador.volver();
            Aviso.exito("Ficha medica guardada");
        } catch (ValidacionException e) {
            mostrarError(lblMensaje, e.getMessage());
        }
    }
}
