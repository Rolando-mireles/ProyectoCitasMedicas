module com.mycompany.proyectocitasmedicas {
    requires javafx.controls;
    requires javafx.fxml;

    // FXMLLoader construye los controladores por reflexion.
    opens com.mycompany.proyectocitasmedicas to javafx.fxml;
    opens com.mycompany.proyectocitasmedicas.controlador to javafx.fxml;
    opens com.mycompany.proyectocitasmedicas.navegacion to javafx.fxml;

    exports com.mycompany.proyectocitasmedicas;
    exports com.mycompany.proyectocitasmedicas.componentes;
    exports com.mycompany.proyectocitasmedicas.controlador;
    exports com.mycompany.proyectocitasmedicas.datos;
    exports com.mycompany.proyectocitasmedicas.modelo;
    exports com.mycompany.proyectocitasmedicas.navegacion;
    exports com.mycompany.proyectocitasmedicas.servicio;
    exports com.mycompany.proyectocitasmedicas.util;
}
