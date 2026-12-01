module ms67i.testhibernepoikotlin {
    requires javafx.controls;
    requires javafx.fxml;
    requires kotlin.stdlib;
    requires jakarta.persistence;

    opens ms67i.testhibernepoikotlin to javafx.fxml;
    exports ms67i.testhibernepoikotlin;
}