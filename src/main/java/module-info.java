module com.example.shutdownapp {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.shutdownapp to javafx.fxml;
    exports com.example.shutdownapp;
}