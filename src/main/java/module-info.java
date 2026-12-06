module cl.duoc.tareas {
    requires javafx.controls;
    requires javafx.fxml;

    opens cl.duoc.tareas to javafx.fxml;
    exports cl.duoc.tareas;
}
