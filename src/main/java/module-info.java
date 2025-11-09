module com.example.libraryapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;


    opens com.example.libraryapp to javafx.fxml;
    exports com.example.libraryapp;
}