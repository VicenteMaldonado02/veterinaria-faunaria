package cl.duoc.tareas.controller;

import cl.duoc.tareas.dao.MascotaDAO;
import cl.duoc.tareas.dao.MySqlMascotaDAO;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

public class MainController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
}