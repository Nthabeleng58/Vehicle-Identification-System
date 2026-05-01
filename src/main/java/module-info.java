module groupassignment.vehicle_identification_system {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;           // Required for PostgreSQL JDBC
    requires java.desktop;       // Required for animations & visual effects

    // Open packages so JavaFX FXML can access controllers
    opens groupassignment.vehicle_identification_system to javafx.fxml;
    opens groupassignment.vehicle_identification_system.controller to javafx.fxml;

    // Export main packages
    exports groupassignment.vehicle_identification_system;
    exports groupassignment.vehicle_identification_system.controller;
    exports groupassignment.vehicle_identification_system.model;
    exports groupassignment.vehicle_identification_system.dao;
    exports groupassignment.vehicle_identification_system.util;
}