package cl.duoc.faunaria.controller;

import cl.duoc.faunaria.dao.MySqlMascotaDAO;
import cl.duoc.faunaria.dao.MySqlPropietarioDAO;
import cl.duoc.faunaria.dao.PersistenciaException;
import cl.duoc.faunaria.model.*;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class MainController {

    //Partimos con FXML de mascotas
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtEdad;
    @FXML private TextField txtPeso;
    @FXML private ComboBox<String> cmbSexo;
    @FXML private ComboBox<Propietario> cmbPropietario;
    @FXML private TextField txtEstado;

    @FXML private VBox boxPerro;
    @FXML private ComboBox<String> cmbRaza;
    @FXML private ComboBox<String> cmbTamanio;

    @FXML private VBox boxGato;
    @FXML private ComboBox<String> cmbColorPelaje;
    @FXML private ComboBox<String> cmbEntorno;

    @FXML private VBox boxAve;
    @FXML private ComboBox<String> cmbEspecieAve;
    @FXML private TextField txtEnvergadura;

    @FXML private Label lblTarifa;
    @FXML private Button btnRegistrar;

    @FXML private TableView<Mascota> tblMascotas;
    @FXML private TableColumn<Mascota, String>  colCodigo;
    @FXML private TableColumn<Mascota, String> colNombre;
    @FXML private TableColumn<Mascota, String> colTipo;
    @FXML private TableColumn<Mascota, String> colEstado;
    @FXML private TableColumn<Mascota, String> colPropietario;
    @FXML private TableColumn<Mascota, String> colRutProp;
    @FXML private TableColumn<Mascota, String> colTelefonoProp;
    @FXML private Label lblDescripcion;

    //FXML de los propietarios (Si esto falla me corcheo en plena presentación)
    @FXML private TextField txtRut;
    @FXML private TextField txtNombrePropietario;
    @FXML private TextField txtTelefono;
    @FXML private Button btnRegistrarPropietario;

    @FXML private TableView<Propietario> tblPropietarios;
    @FXML private TableColumn<Propietario, String> colPropRut;
    @FXML private TableColumn<Propietario, String> colPropNombre;
    @FXML private TableColumn<Propietario, String> colPropTelefono;

    //Trabajar lo duro

    private static final NumberFormat FORMATO_PESOS = NumberFormat.getIntegerInstance(Locale.of("es","CL"));
    private static final String TEXTO_DESCRIPCION = "Seleccione una mascota para ver su descripción.";

    private MascotaServicio mascotaServicio;
    private PropietarioServicio propietarioServicio;

    private Mascota mascotaEnEdicion;
    private Propietario propietarioEnEdicion;

    //Por si algo falla y no hay algo planeado tira esto para suplir
    @FunctionalInterface
    private interface Accion {
        void ejecutar() throws PersistenciaException;
    }

    //Inicialización

    @FXML
    private void initialize() {
        MySqlMascotaDAO mascotaDAO = new MySqlMascotaDAO();
        mascotaServicio = new MascotaServicio(mascotaDAO);
        propietarioServicio = new PropietarioServicio(new MySqlPropietarioDAO());

        //Lista de opciones definidas
        cmbTipo.getItems().addAll("Perro", "Gato", "Ave");
        cmbSexo.getItems().addAll(Mascota.SEXOS);
        cmbRaza.getItems().addAll(Perro.RAZAS);
        cmbTamanio.getItems().addAll(Perro.TAMANIOS);
        cmbColorPelaje.getItems().addAll(Gato.COLORES);
        cmbEntorno.getItems().addAll(Gato.ENTORNOS);
        cmbEspecieAve.getItems().addAll(Ave.ESPECIES);

        //Al elegir el tipo se muestra solo el bloque de datos con la tarifa
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> {
            mostrarBloque(nuevo);
            actualizarTarifa(nuevo);
        });
        mostrarBloque(null);
        actualizarTarifa(null);

        //Para la columna de la tabla de mascotas
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getEtiqueta()));
        colPropietario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPropietario().getNombreCompleto()));
        colRutProp.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPropietario().getRut()));
        colTelefonoProp.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPropietario().getTelefono()));
        tblMascotas.setPlaceholder(new Label("No hay mascotas registradas."));
        lblDescripcion.setText(TEXTO_DESCRIPCION);

        //Seleccionar una mascota debería mostrar su descripción y tarifa
        tblMascotas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, mascota) -> {
            if (mascota == null) {
                lblDescripcion.setText(TEXTO_DESCRIPCION);
            } else {
                lblDescripcion.setText(mascota.getCodigo() + " - " + mascota.getNombre() + ": " + mascota.GenerarDescripcion() + " Tarifa estimada de consulta: "
                        + formatearPesos(mascota.calculartarifa()) + ".");
            }
        });

        //Columna de la tabla de propietarios

        colPropRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colPropNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colPropTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));
        tblPropietarios.setPlaceholder(new Label("No hay propietarios registradas."));

        //Por si algo falla mucho y el arranque no se pille
        Platform.runLater(() -> ejecutarSeguro(() -> {
            recargarPropietarios();
            recargarMascotas();
        }));
    }
    //Para mascotas, las acciones de los botones
    //Registrar y guardar cambios
    @FXML
    private void onRegistrar() {
        ejecutarSeguro(this::guardarMascota);
    }

    @FXML
    private void onCancelarEdicion() {
        limpiarFormularioMascota();
    }

    @FXML
    private void onEditar() {
        Mascota seleccionada = tblMascotas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAviso("Seleccione una mascota de la tabla para editarla.");
            return;
        }
        cargarMascotaEnFormulario(seleccionada);
    }

    //Eliminar
    @FXML
    private void onEliminar() {
        Mascota seleccionada = tblMascotas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAviso("Seleccione una mascota de la tabla para eliminarla.");
            return;
        }
        ejecutarSeguro(() -> {
            mascotaServicio.eliminar(seleccionada.getCodigo());
            if (mascotaEnEdicion != null && mascotaEnEdicion.getCodigo().equals(seleccionada.getCodigo())) {
                limpiarFormularioMascota();
            }
            recargarMascotas();
            mostrarInfo("Mascota eliminada.");
        });
    }

    //Para avanzar al siguiente estado de la mascota
    @FXML
    private void onCambiarEstado() {
        Mascota seleccionada = tblMascotas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAviso("Seleccione una mascota de la tabla para cambiar su estado.");
            return;
        }
        Estado siguiente = seleccionada.getEstado().siguiente();
        if( siguiente == null) {
            mostrarAviso("La mascota ya está en el estado final (Atendida)");
            return;
        }
        String pregunta = seleccionada.getNombre() + " pasará de " + seleccionada.getEstado() + " a " + siguiente + ". Este cambio no se puede revertir. ¿Continuar?";
        if (!confirmar(pregunta)) {
            return;
        }
        ejecutarSeguro(() -> {
            Mascota actualizada = mascotaServicio.avanzarEstado(seleccionada.getCodigo());
            if (mascotaEnEdicion != null && mascotaEnEdicion.getCodigo().equals(actualizada.getCodigo())) {
                txtEstado.setText(actualizada.getEstado().getEtiqueta());
            }
            recargarMascotas();
            seleccionarMascota(actualizada.getCodigo());
        });
    }

    //Registrar y guardar cambios en propietario

    @FXML
    private void onRegistrarPropietario() {
        ejecutarSeguro(() -> {
            boolean editando = propietarioEnEdicion != null;
            if (editando) {
                propietarioServicio.modificar(propietarioEnEdicion.getRut(),
                        txtNombrePropietario.getText(), txtTelefono.getText());
            } else {
                propietarioServicio.registrar(txtRut.getText(),
                        txtNombrePropietario.getText(), txtTelefono.getText());
            }
            limpiarFormularioPropietario();
            recargarPropietarios();
            recargarMascotas();
            mostrarInfo(editando ? "Propietario modificado." : "Propietario registrado.");
        });
    }

    @FXML
    private void onCancelarEdicionPropietario() {
        limpiarFormularioPropietario();
    }

    @FXML
    private void onEditarPropietario() {
        Propietario seleccionado = tblPropietarios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAviso("Seleccione un propietario de la tabla para editarlo.");
            return;
        }
        propietarioEnEdicion = seleccionado;
        txtRut.setText(seleccionado.getRut());
        txtRut.setEditable(false);//Identifica al propietario, no se modifica
        txtNombrePropietario.setText(seleccionado.getNombreCompleto());
        txtTelefono.setText(seleccionado.getTelefono());
        btnRegistrarPropietario.setText("Guardar cambios");
    }

    @FXML
    private void onEliminarPropietario() {
        Propietario seleccionado = tblPropietarios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAviso("Seleccione un propietario de la tabla para eliminarlo.");
            return;
        }
        if (!confirmar("¿Eliminar a " + seleccionado.getNombreCompleto() + " (" + seleccionado.getRut() + ")?")) {
            return;
        }
        if (!confirmar("¿Eliminar a " + seleccionado.getNombreCompleto() + " (" + seleccionado.getRut() + ")?")) {
            return;
        }
        ejecutarSeguro(() -> {
            propietarioServicio.eliminar(seleccionado.getRut());
            if (propietarioEnEdicion != null && propietarioEnEdicion.getRut().equals(seleccionado.getRut())) {
                limpiarFormularioPropietario();
            }
            recargarPropietarios();
            mostrarInfo("Propietario eliminado.");
        });
    }

    //Lógica del formulario de las mascotas
    private void guardarMascota() throws PersistenciaException {
        boolean editando = mascotaEnEdicion != null;
        String tipo = editando ? mascotaEnEdicion.getTipo() : cmbTipo.getValue();
        if (tipo == null){
            throw new IllegalArgumentException("Seleccione el tipo de mascota.");
        }

        String codigo = editando ? mascotaEnEdicion.getCodigo() : null;
        String nombre = txtNombre.getText();
        int edad = leerEntero(txtEdad, "edad");
        double peso = leerPeso();
        String sexo = cmbSexo.getValue();
        Propietario propietario = cmbPropietario.getValue();

        Mascota guardada = switch (tipo) {
            case "Perro" -> editando
                    ? mascotaServicio.modificarPerro(codigo, nombre, edad, peso, sexo, propietario, cmbRaza.getValue(), cmbTamanio.getValue())
                    : mascotaServicio.registrarPerro(nombre, edad, peso, sexo, propietario, cmbRaza.getValue(), cmbTamanio.getValue());
            case "Gato" -> editando
                    ? mascotaServicio.modificarGato(codigo, nombre, edad, peso, sexo, propietario, cmbColorPelaje.getValue(), cmbEntorno.getValue())
                    : mascotaServicio.registrarGato(nombre, edad, peso, sexo, propietario, cmbColorPelaje.getValue(), cmbEntorno.getValue());
            case "Ave" -> editando
                    ? mascotaServicio.modificarAve(codigo, nombre, edad, peso, sexo, propietario, cmbEspecieAve.getValue(),
                    leerEntero(txtEnvergadura,"envergadura del ala"))
                    : mascotaServicio.registrarAve(nombre, edad, peso, sexo, propietario, cmbEspecieAve.getValue(),
                    leerEntero(txtEnvergadura,"envergadura del ala"));
            default -> throw new IllegalArgumentException("Tipo de mascota desconocido");
        };

            limpiarFormularioMascota();
            recargarMascotas();
            seleccionarMascota(guardada.getCodigo());
            mostrarInfo(editando
            ? "Mascota " + guardada.getCodigo() + " modificada."
                    : "Mascota registrada con el código " + guardada.getCodigo() + ".");
        }

        private void cargarMascotaEnFormulario(Mascota mascota) {
            limpiarFormularioMascota();
            mascotaEnEdicion = mascota;

            txtCodigo.setText(mascota.getCodigo());
            cmbTipo.setValue(mascota.getTipo());   // el listener muestra el bloque que corresponde
            cmbTipo.setDisable(true);
            txtNombre.setText(mascota.getNombre());
            txtEdad.setText(String.valueOf(mascota.getEdad()));
            txtPeso.setText(String.valueOf(mascota.getPeso()));
            cmbSexo.setValue(mascota.getSexo());
            seleccionarPropietario(mascota.getPropietario().getRut());
            txtEstado.setText(mascota.getEstado().getEtiqueta());

            if (mascota instanceof Perro perro) {
                cmbRaza.setValue(perro.getRaza());
                cmbTamanio.setValue(perro.getTamanio());
            } else if (mascota instanceof Gato gato) {
                cmbColorPelaje.setValue(gato.getColorPelaje());
                cmbEntorno.setValue(gato.getEntorno());
            } else if (mascota instanceof Ave ave) {
                cmbEspecieAve.setValue(ave.getEspecie());
                txtEnvergadura.setText(String.valueOf(ave.getEnvergadura()));
            }
            btnRegistrar.setText("Guardar cambios");
        }

        //Limpia el formulario
        private void limpiarFormularioMascota() {
            mascotaEnEdicion = null;
            cmbTipo.setDisable(false);
            txtCodigo.clear();
            cmbTipo.setValue(null);
            txtNombre.clear();
            txtEdad.clear();
            txtPeso.clear();
            cmbSexo.setValue(null);
            cmbPropietario.setValue(null);
            txtEstado.clear();
            cmbRaza.setValue(null);
            cmbTamanio.setValue(null);
            cmbColorPelaje.setValue(null);
            cmbEntorno.setValue(null);
            cmbEspecieAve.setValue(null);
            txtEnvergadura.clear();
            btnRegistrar.setText("Registrar");
        }

        private void limpiarFormularioPropietario() {
            propietarioEnEdicion = null;
            txtRut.setEditable(true);
            txtRut.clear();
            txtNombrePropietario.clear();
            txtTelefono.clear();
            btnRegistrarPropietario.setText("Registrar");
        }

        //Muestra el bloque de datos del tipo elegido
        private void mostrarBloque(String tipo) {
            fijarVisible(boxPerro, "Perro".equals(tipo));
            fijarVisible(boxGato, "Gato".equals(tipo));
            fijarVisible(boxAve, "Ave".equals(tipo));
        }

        private void fijarVisible(VBox bloque, boolean visible) {
            bloque.setVisible(visible);
            bloque.setManaged(visible);
        }

        private void actualizarTarifa(String tipo) {
            if (tipo == null) {
                lblTarifa.setText("Tarifa estimada: seleccione un tipo");
                return;
            }
            int tarifa = switch (tipo) {
                case "Perro" -> Perro.TARIFA;
                case "Gato" -> Gato.TARIFA;
                default -> Ave.TARIFA;
            };
            lblTarifa.setText("Tarifa estimada: " + formatearPesos(tarifa));
        }


        //Carga de datos y seleccion

        private void recargarMascotas() throws PersistenciaException{
            List<Mascota> mascotas = mascotaServicio.listar();
            tblMascotas.setItems(FXCollections.observableArrayList(mascotas));
        }

        private void recargarPropietarios() throws PersistenciaException {
            Propietario elegido = cmbPropietario.getValue();
            String rutElegido = (elegido == null) ? null : elegido.getRut();

            List<Propietario> propietarios = propietarioServicio.listar();
            tblPropietarios.setItems(FXCollections.observableArrayList(propietarios));
            cmbPropietario.setItems(FXCollections.observableArrayList(propietarios));

            if (rutElegido != null) {
                seleccionarPropietario(rutElegido);
            }
        }

        private void seleccionarPropietario(String rut) {
            for (Propietario p : cmbPropietario.getItems()) {
                if (p.getRut().equals(rut)) {
                    cmbPropietario.setValue(p);
                    return;
                }
            }
            cmbPropietario.setValue(null);
        }

        private void seleccionarMascota(String codigo){
            for (Mascota m : tblMascotas.getItems()) {
                if (m.getCodigo().equals(codigo)) {
                    tblMascotas.getSelectionModel().select(m);
                    tblMascotas.scrollTo(m);
                    return;
                }
            }
        }


        private int leerEntero(TextField campo, String nombreCampo) {
            String texto = campo.getText() == null ? "" : campo.getText().trim();
            if (texto.isEmpty()) {
                throw new IllegalArgumentException("Debe completar el campo " + nombreCampo + ".");
            }
            if (!texto.matches("\\d{1,9}")) {
                throw new IllegalArgumentException("El campo " + nombreCampo + " debe ser un número entero.");
            }
            return Integer.parseInt(texto);
        }

        private double leerPeso() {
            String texto = txtPeso.getText() == null ? "" : txtPeso.getText().trim();
            if (texto.isEmpty()) {
                throw new IllegalArgumentException("Debe completar el campo peso.");
            }
            if (!texto.matches("\\d{1,2}([.,]\\d{1,2})?")) {
                throw new IllegalArgumentException(
                        "El peso debe ser un número mayor que 0 y hasta 30 (ej: 12,5), con máximo 2 decimales.");
            }
            return Double.parseDouble(texto.replace(',', '.'));
        }

        private String formatearPesos(int monto) {
            return "$" + FORMATO_PESOS.format(monto);
        }

        /** Ejecuta una acción y muestra en un Alert cualquier error de datos, de reglas o de base de datos. */
        private void ejecutarSeguro(Accion accion) {
            try {
                accion.ejecutar();
            } catch (IllegalArgumentException | IllegalStateException | PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        }

        private void mostrarError(String mensaje) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", mensaje);
        }

        private void mostrarAviso(String mensaje) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", mensaje);
        }

        private void mostrarInfo(String mensaje) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Información", mensaje);
        }

        private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
            Alert alerta = new Alert(tipo);
            alerta.setTitle(titulo);
            alerta.setHeaderText(null);
            alerta.setContentText(mensaje);
            alerta.showAndWait();
        }

        private boolean confirmar(String mensaje) {
            Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.OK, ButtonType.CANCEL);
            alerta.setTitle("Confirmar");
            alerta.setHeaderText(null);
            return alerta.showAndWait().filter(boton -> boton == ButtonType.OK).isPresent();
        }

}