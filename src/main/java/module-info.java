module com.mycompany.proyectocitasmedicas {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.mycompany.proyectocitasmedicas to javafx.fxml;
    exports com.mycompany.proyectocitasmedicas;
}
