module com.mycompany.proyectocitasmedicas {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    // FXMLLoader construye por reflexion los controladores y los componentes
    // que las plantillas instancian (por ejemplo <Icono/>).
    opens com.mycompany.proyectocitasmedicas to javafx.fxml;
    opens com.mycompany.proyectocitasmedicas.componentes to javafx.fxml;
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
