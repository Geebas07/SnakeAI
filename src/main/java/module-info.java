module com.example.snakeenv {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.java_websocket;
    requires com.google.gson;


    opens com.example.snakeenv to javafx.fxml;
    exports com.example.snakeenv;
    exports com.example.snakeenv.ClientEssentials;
    opens com.example.snakeenv.ClientEssentials to javafx.fxml;
    exports com.example.snakeenv.Logic_Visualization;
    opens com.example.snakeenv.Logic_Visualization to javafx.fxml;
}