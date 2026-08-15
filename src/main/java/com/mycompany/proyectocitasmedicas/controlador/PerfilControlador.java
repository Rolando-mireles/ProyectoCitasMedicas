package com.mycompany.proyectocitasmedicas.controlador;

import com.mycompany.proyectocitasmedicas.componentes.Avatar;
import com.mycompany.proyectocitasmedicas.modelo.Cita;
import com.mycompany.proyectocitasmedicas.modelo.Doctor;
import com.mycompany.proyectocitasmedicas.modelo.EstadoCita;
import com.mycompany.proyectocitasmedicas.modelo.Usuario;
import com.mycompany.proyectocitasmedicas.navegacion.ControladorBase;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import com.mycompany.proyectocitasmedicas.util.Dialogos;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Datos del paciente, resumen de su actividad y cierre de sesion.
 */
public class PerfilControlador extends ControladorBase {

    @FXML
    private BarraInferiorControlador barraController;

    @FXML
    private Avatar avatarUsuario;
    @FXML
    private Label lblNombre;
    @FXML
    private Label lblCorreo;
    @FXML
    private Label lblNombreCompleto;
    @FXML
    private Label lblCorreoDetalle;
    @FXML
    private Label lblTelefono;
    @FXML
    private Label lblTotalCitas;
    @FXML
    private Label lblProximas;
    @FXML
    private Label lblAtendidas;
    @FXML
    private Label lblCanceladas;
    @FXML
    private VBox cajaFavorito;
    @FXML
    private Avatar avatarFavorito;
    @FXML
    private Label lblFavorito;
    @FXML
    private Label lblFavoritoDetalle;
    @FXML
    private Label lblResumenAvisos;

    @Override
    public void alMostrar() {
        if (!exigirSesion()) {
            return;
        }
        barraController.marcarActiva(Vista.PERFIL);
        Usuario usuario = usuarioActual();

        avatarUsuario.mostrar(usuario.getIniciales(), usuario.getNombreCompleto());
        avatarUsuario.agrandar();
        lblNombre.setText(usuario.getNombreCompleto());
        lblCorreo.setText(usuario.getCorreo());
        lblNombreCompleto.setText(usuario.getNombreCompleto());
        lblCorreoDetalle.setText(usuario.getCorreo());
        lblTelefono.setText(usuario.getTelefono());

        List<Cita> citas = servicios.citas().listarPorPaciente(usuario);
        pintarResumen(citas);
        pintarFavorito(citas);

        int sinLeer = servicios.notificaciones().contarSinLeer(usuario);
        lblResumenAvisos.setText(sinLeer == 0
                ? "Sin avisos pendientes"
                : sinLeer + (sinLeer == 1 ? " aviso sin leer" : " avisos sin leer"));
    }

    private void pintarResumen(List<Cita> citas) {
        int atendidas = 0;
        int canceladas = 0;
        for (Cita cita : citas) {
            if (cita.getEstado() == EstadoCita.ATENDIDA) {
                atendidas++;
            } else if (cita.getEstado() == EstadoCita.CANCELADA) {
                canceladas++;
            }
        }
        lblTotalCitas.setText(String.valueOf(citas.size()));
        lblProximas.setText(String.valueOf(servicios.citas().listarProximas(usuarioActual()).size()));
        lblAtendidas.setText(String.valueOf(atendidas));
        lblCanceladas.setText(String.valueOf(canceladas));
    }

    /** El medico con el que el paciente ha tenido mas citas. */
    private void pintarFavorito(List<Cita> citas) {
        Map<String, Integer> conteo = new HashMap<>();
        Map<String, Doctor> porId = new HashMap<>();
        for (Cita cita : citas) {
            String id = cita.getDoctor().getId();
            conteo.merge(id, 1, Integer::sum);
            porId.put(id, cita.getDoctor());
        }

        String idMasVisitado = null;
        int maximo = 0;
        for (Map.Entry<String, Integer> entrada : conteo.entrySet()) {
            if (entrada.getValue() > maximo) {
                maximo = entrada.getValue();
                idMasVisitado = entrada.getKey();
            }
        }

        // Con una sola visita no hay un "favorito" que valga la pena mostrar.
        boolean hayFavorito = idMasVisitado != null && maximo > 1;
        cajaFavorito.setVisible(hayFavorito);
        cajaFavorito.setManaged(hayFavorito);
        if (!hayFavorito) {
            return;
        }

        Doctor doctor = porId.get(idMasVisitado);
        avatarFavorito.mostrar(doctor.getIniciales(), doctor.getNombre());
        lblFavorito.setText(doctor.getNombre());
        lblFavoritoDetalle.setText(doctor.getEspecialidad() + " · " + maximo + " citas");
    }

    @FXML
    private void alEditar() {
        navegador.ir(Vista.EDITAR_PERFIL);
    }

    @FXML
    private void alCerrarSesion() {
        if (Dialogos.confirmar("Cerrar sesion", "¿Seguro que quieres salir de tu cuenta?")) {
            sesion.cerrar();
            navegador.irLimpiando(Vista.LOGIN);
        }
    }
}
