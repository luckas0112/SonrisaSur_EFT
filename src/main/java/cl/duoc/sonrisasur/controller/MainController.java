package cl.duoc.sonrisasur.controller;

import cl.duoc.sonrisasur.exception.PersistenciaException;
import cl.duoc.sonrisasur.model.Confirmable;
import cl.duoc.sonrisasur.model.EstadoTratamiento;
import cl.duoc.sonrisasur.model.Tratamiento;
import cl.duoc.sonrisasur.repository.TratamientoRepository;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

/**
 * Controlador de la vista principal: tabla de tratamientos, búsqueda,
 * filtro por tipo, indicadores y botones de acción.
 * <p>
 * Solo conversa con {@link TratamientoRepository}; no conoce SQL, DAO ni la
 * base de datos.
 */
public class MainController {

    private static final String VISTA_FORMULARIO = "/cl/duoc/sonrisasur/view/formulario-view.fxml";
    private static final String HOJA_ESTILOS = "/cl/duoc/sonrisasur/css/estilos.css";
    private static final String FILTRO_TODOS = "Todos";

    private static final NumberFormat FORMATO_PESOS =
            NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));

    // --- Búsqueda y filtro ---
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;

    // --- Tabla ---
    @FXML private TableView<Tratamiento> tablaTratamientos;
    @FXML private TableColumn<Tratamiento, String> colCodigo;
    @FXML private TableColumn<Tratamiento, String> colTipo;
    @FXML private TableColumn<Tratamiento, String> colPaciente;
    @FXML private TableColumn<Tratamiento, String> colDescripcion;
    @FXML private TableColumn<Tratamiento, String> colEstado;
    @FXML private TableColumn<Tratamiento, Number> colCosto;

    // --- Indicadores y mensajes ---
    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;
    @FXML private Label lblMensaje;

    private final TratamientoRepository repositorio;

    /** Colección observable que respalda la tabla. */
    private final ObservableList<Tratamiento> tratamientos = FXCollections.observableArrayList();

    /** Vista filtrada de la colección: se actualiza al escribir en el buscador. */
    private FilteredList<Tratamiento> tratamientosFiltrados;

    public MainController(TratamientoRepository repositorio) {
        this.repositorio = repositorio;
    }

    // ----------------------------------------------------------------------
    // Inicialización
    // ----------------------------------------------------------------------

    @FXML
    private void initialize() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList(FILTRO_TODOS, "Ortodoncia", "Endodoncia"));
        cmbFiltroTipo.setValue(FILTRO_TODOS);

        configurarTabla();

        // Filtrado en tiempo real: cada cambio recalcula lo que muestra la tabla.
        txtBuscar.textProperty().addListener((observable, anterior, actual) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((observable, anterior, actual) -> aplicarFiltro());

        if (recargarTabla()) {
            mostrarMensaje(tratamientos.isEmpty()
                    ? "No hay tratamientos registrados."
                    : tratamientos.size() + " tratamiento(s) cargado(s).");
        }
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colPaciente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPaciente().getNombreCompleto()));
        colDescripcion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescripcion()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().getNombre()));
        colCosto.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().calcularCosto()));

        colCosto.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Number valor, boolean vacia) {
                super.updateItem(valor, vacia);
                setText(vacia || valor == null ? null : "$" + FORMATO_PESOS.format(valor.doubleValue()));
            }
        });

        // Cada fila se pinta según el estado del tratamiento.
        tablaTratamientos.setRowFactory(tabla -> new TableRow<>() {
            @Override
            protected void updateItem(Tratamiento tratamiento, boolean vacia) {
                super.updateItem(tratamiento, vacia);
                getStyleClass().removeAll("fila-agendado", "fila-en-curso", "fila-finalizado");
                if (!vacia && tratamiento != null) {
                    getStyleClass().add(claseCssPorEstado(tratamiento.getEstado()));
                }
            }
        });

        tratamientosFiltrados = new FilteredList<>(tratamientos, t -> true);
        SortedList<Tratamiento> ordenados = new SortedList<>(tratamientosFiltrados);
        ordenados.comparatorProperty().bind(tablaTratamientos.comparatorProperty());
        tablaTratamientos.setItems(ordenados);
    }

    private String claseCssPorEstado(EstadoTratamiento estado) {
        return switch (estado) {
            case AGENDADO -> "fila-agendado";
            case EN_CURSO -> "fila-en-curso";
            case FINALIZADO -> "fila-finalizado";
        };
    }

    // ----------------------------------------------------------------------
    // Acciones de los botones
    // ----------------------------------------------------------------------

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Tratamiento seleccionado = tablaTratamientos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Debe seleccionar un tratamiento de la tabla para editarlo.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        Tratamiento seleccionado = tablaTratamientos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Debe seleccionar un tratamiento de la tabla para eliminarlo.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar tratamiento");
        confirmacion.setHeaderText("¿Eliminar el tratamiento " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText("Paciente: " + seleccionado.getPaciente().getNombreCompleto()
                + "\nEsta acción no se puede deshacer.");
        aplicarEstilos(confirmacion);

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            mostrarMensaje("Eliminación cancelada.");
            return;
        }

        try {
            repositorio.eliminar(seleccionado.getCodigo());
        } catch (PersistenciaException e) {
            mostrarMensaje("Error al eliminar la información: " + e.getMessage());
            return;
        }

        recargarTabla();
        mostrarMensaje("Tratamiento " + seleccionado.getCodigo() + " eliminado.");
    }

    /** Muestra el presupuesto del tratamiento seleccionado (interfaz Confirmable). */
    @FXML
    private void onVerPresupuesto() {
        Tratamiento seleccionado = tablaTratamientos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Debe seleccionar un tratamiento de la tabla para ver su presupuesto.");
            return;
        }

        if (seleccionado instanceof Confirmable confirmable) {
            Alert detalle = new Alert(Alert.AlertType.INFORMATION);
            detalle.setTitle("Presupuesto");
            detalle.setHeaderText("Presupuesto del tratamiento " + seleccionado.getCodigo());
            detalle.setContentText(confirmable.generarDetallePresupuesto());
            aplicarEstilos(detalle);
            detalle.showAndWait();
        }
    }

    // ----------------------------------------------------------------------
    // Vista secundaria: formulario
    // ----------------------------------------------------------------------

    /**
     * Abre el formulario en una ventana secundaria. Si recibe un tratamiento,
     * el formulario se abre en modo edición con sus datos cargados.
     */
    private void abrirFormulario(Tratamiento tratamientoAEditar) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(VISTA_FORMULARIO));
            cargador.setControllerFactory(clase -> new FormularioController(repositorio));
            Parent raiz = cargador.load();

            // Transferencia de datos hacia el controlador de la vista secundaria.
            FormularioController formulario = cargador.getController();
            if (tratamientoAEditar == null) {
                formulario.prepararRegistro();
            } else {
                formulario.prepararEdicion(tratamientoAEditar);
            }

            Stage ventana = new Stage();
            ventana.initOwner(tablaTratamientos.getScene().getWindow());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setTitle(tratamientoAEditar == null ? "Nuevo tratamiento" : "Editar tratamiento");
            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(getClass().getResource(HOJA_ESTILOS).toExternalForm());
            ventana.setScene(escena);
            ventana.showAndWait();

            // Transferencia de datos de vuelta: resultado del formulario.
            if (formulario.isGuardado()) {
                recargarTabla();
                mostrarMensaje(formulario.getMensajeResultado());
            }
        } catch (IOException e) {
            mostrarMensaje("No fue posible abrir el formulario: " + e.getMessage());
        }
    }

    // ----------------------------------------------------------------------
    // Datos de la tabla
    // ----------------------------------------------------------------------

    /**
     * Vuelve a leer los tratamientos y actualiza la tabla y los indicadores.
     *
     * @return true si la lectura fue exitosa
     */
    private boolean recargarTabla() {
        try {
            tratamientos.setAll(repositorio.obtenerTodos());
            actualizarIndicadores();
            return true;
        } catch (PersistenciaException e) {
            tratamientos.clear();
            actualizarIndicadores();
            mostrarMensaje("Error al leer la información: " + e.getMessage());
            return false;
        }
    }

    /** Aplica el texto buscado y el tipo seleccionado a la colección filtrada. */
    private void aplicarFiltro() {
        String texto = txtBuscar.getText();
        String tipo = cmbFiltroTipo.getValue();
        tratamientosFiltrados.setPredicate(tratamiento -> tratamiento.coincide(texto, tipo));
    }

    /** Muestra la cantidad de tratamientos y la suma de sus costos estimados. */
    private void actualizarIndicadores() {
        lblCantidad.setText("Tratamientos registrados: " + tratamientos.size());
        double total = 0;
        for (Tratamiento tratamiento : tratamientos) {
            total += tratamiento.calcularCosto();
        }
        lblTotal.setText("Suma de costos estimados: $" + FORMATO_PESOS.format(total));
    }

    private void aplicarEstilos(Alert alerta) {
        alerta.getDialogPane().getStylesheets().add(getClass().getResource(HOJA_ESTILOS).toExternalForm());
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }
}
