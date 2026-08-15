package com.mycompany.proyectocitasmedicas;

import com.mycompany.proyectocitasmedicas.navegacion.Navegador;
import com.mycompany.proyectocitasmedicas.navegacion.Vista;
import com.mycompany.proyectocitasmedicas.servicio.Servicios;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Punto de entrada de MediCita. Solo levanta la ventana y le entrega el control
 * al {@link Navegador}; toda la logica vive en los servicios y los controladores.
 *
 * <p>Estructura del proyecto:</p>
 * <ul>
 *   <li><b>modelo</b> - Usuario, Doctor, Cita, EstadoCita.</li>
 *   <li><b>datos</b> - conexion SQLite y repositorios.</li>
 *   <li><b>servicio</b> - reglas de negocio y validaciones.</li>
 *   <li><b>navegacion</b> - Navegador, Vista, Sesion y ControladorBase.</li>
 *   <li><b>controlador</b> - un controlador por pantalla FXML.</li>
 *   <li><b>componentes</b> - tarjetas reutilizables de la interfaz.</li>
 *   <li><b>util</b> - validaciones, formatos y dialogos.</li>
 * </ul>
 */
public class App extends Application {

    @Override
    public void start(Stage escenario) {
        Navegador.getInstancia().iniciar(escenario, Vista.LOGIN);
    }

    @Override
    public void stop() {
        Servicios.getInstancia().cerrar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
