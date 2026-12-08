module cl.duoc.faunaria {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.faunaria to javafx.fxml;
    exports cl.duoc.faunaria;
}
