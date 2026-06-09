module org.example.ball {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    // Экспортируем пакеты, чтобы FXMLLoader мог их использовать
    exports org.example.ball;
    exports controller;
    exports model;

    // Открываем пакеты для FXML (обязательно!)
    opens org.example.ball to javafx.fxml;
    opens controller to javafx.fxml;
    opens model to javafx.fxml;
}