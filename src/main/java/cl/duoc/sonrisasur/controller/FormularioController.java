package cl.duoc.sonrisasur.controller;

import cl.duoc.sonrisasur.exception.PersistenciaException;
import cl.duoc.sonrisasur.exception.ReglaNegocioException;
import cl.duoc.sonrisasur.exception.ValidacionException;
import cl.duoc.sonrisasur.model.Endodoncia;
import cl.duoc.sonrisasur.model.EstadoTratamiento;
import cl.duoc.sonrisasur.model.NivelComplejidad;
import cl.duoc.sonrisasur.model.Ortodoncia;
import cl.duoc.sonrisasur.model.Paciente;
import cl.duoc.sonrisasur.model.TipoAparato;
import cl.duoc.sonrisasur.model.Tratamiento;
import cl.duoc.sonrisasur.repository.TratamientoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Controlador del formulario (vista secundaria) para registrar o editar un
 * tratamiento. Valida los datos antes de enviarlos al Repository y muestra
 * mensajes que indican qué debe corregir el usuario.
 */
public class FormularioController {

    private static final String TIPO_ORTODONCIA = "Ortodoncia";
    private static final String TIPO_ENDODONCIA = "Endodoncia";

    // --- Datos comunes ---
    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtPieza;
    @FXML private TextField txtDuracion;
    @FXML private ComboBox<EstadoTratamiento> cmbEstado;

    // --- Datos propios de cada tipo ---
    @FXML private VBox panelOrtodoncia;
    @FXML private ComboBox<TipoAparato> cmbAparato;
    @FXML private TextField txtMeses;
    @FXML private VBox panelEndodoncia;
    @FXML private TextField txtConductos;
    @FXML private ComboBox<NivelComplejidad> cmbComplejidad;

    // --- Paciente ---
    @FXML private ComboBox<Paciente> cmbPaciente;
    @FXML private CheckBox chkPacienteNuevo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombrePaciente;
    @FXML private TextField txtTelefono;

    // --- Mensajes y botones ---
    @FXML private Label lblError;
    @FXML private Button btnCancelar;

    private final TratamientoRepository repositorio;

    /** Tratamiento que se está editando; null cuando el formulario registra uno nuevo. */
    private Tratamiento tratamientoEnEdicion;

    private boolean guardado;
    private String mensajeResultado = "";

    public FormularioController(TratamientoRepository repositorio) {
        this.repositorio = repositorio;
    }

    // ----------------------------------------------------------------------
    // Inicialización
    // ----------------------------------------------------------------------

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_ORTODONCIA, TIPO_ENDODONCIA));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoTratamiento.values()));
        cmbAparato.setItems(FXCollections.observableArrayList(TipoAparato.values()));
        cmbComplejidad.setItems(FXCollections.observableArrayList(NivelComplejidad.values()));

        // RF6: al elegir el tipo, solo quedan habilitados sus datos propios.
        cmbTipo.valueProperty().addListener((observable, anterior, actual) -> actualizarPanelesPorTipo());
        chkPacienteNuevo.selectedProperty().addListener((observable, anterior, actual) -> actualizarModoPaciente());

        actualizarPanelesPorTipo();
        actualizarModoPaciente();

        try {
            cmbPaciente.setItems(FXCollections.observableArrayList(repositorio.obtenerPacientes()));
        } catch (PersistenciaException e) {
            mostrarError("Error al leer los pacientes: " + e.getMessage());
        }
    }

    /** Deja el formulario listo para registrar un tratamiento nuevo. */
    public void prepararRegistro() {
        tratamientoEnEdicion = null;
        lblTitulo.setText("Nuevo tratamiento");
        cmbEstado.setValue(EstadoTratamiento.AGENDADO);
        cmbEstado.setDisable(true);   // todo tratamiento se registra como Agendado

        if (cmbPaciente.getItems().isEmpty()) {
            chkPacienteNuevo.setSelected(true);
            chkPacienteNuevo.setDisable(true);
        }
    }

    /** Deja el formulario listo para editar el tratamiento recibido, con sus datos cargados. */
    public void prepararEdicion(Tratamiento tratamiento) {
        tratamientoEnEdicion = tratamiento;
        lblTitulo.setText("Editar tratamiento " + tratamiento.getCodigo());

        cmbTipo.setValue(tratamiento.getTipo());
        cmbTipo.setDisable(true);
        txtCodigo.setText(tratamiento.getCodigo());
        txtCodigo.setDisable(true);              // el código no se puede modificar
        txtDescripcion.setText(tratamiento.getDescripcion());
        txtPieza.setText(String.valueOf(tratamiento.getPiezaDental()));
        txtDuracion.setText(String.valueOf(tratamiento.getDuracionMinutos()));
        cmbEstado.setValue(tratamiento.getEstado());

        if (tratamiento instanceof Ortodoncia ortodoncia) {
            cmbAparato.setValue(ortodoncia.getTipoAparato());
            txtMeses.setText(String.valueOf(ortodoncia.getMesesTratamiento()));
        } else if (tratamiento instanceof Endodoncia endodoncia) {
            txtConductos.setText(String.valueOf(endodoncia.getCantidadConductos()));
            cmbComplejidad.setValue(endodoncia.getComplejidad());
        }

        // El paciente de un tratamiento existente no se cambia.
        cmbPaciente.setValue(tratamiento.getPaciente());
        cmbPaciente.setDisable(true);
        chkPacienteNuevo.setDisable(true);
    }

    // ----------------------------------------------------------------------
    // Acciones
    // ----------------------------------------------------------------------

    @FXML
    private void onGuardar() {
        try {
            Tratamiento tratamiento = construirTratamiento();

            if (tratamientoEnEdicion == null) {
                repositorio.registrar(tratamiento);
                mensajeResultado = "Tratamiento " + tratamiento.getCodigo() + " registrado correctamente.";
            } else {
                repositorio.actualizar(tratamiento);
                mensajeResultado = "Tratamiento " + tratamiento.getCodigo() + " actualizado correctamente.";
            }

            guardado = true;
            cerrarVentana();
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        } catch (ReglaNegocioException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error al guardar la información: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    /** Indica si el tratamiento se guardó (para que la vista principal actualice la tabla). */
    public boolean isGuardado() {
        return guardado;
    }

    public String getMensajeResultado() {
        return mensajeResultado;
    }

    // ----------------------------------------------------------------------
    // Validación y construcción del objeto
    // ----------------------------------------------------------------------

    /**
     * Valida los datos del formulario y construye el tratamiento del tipo elegido.
     *
     * @throws ValidacionException si algún dato no es válido
     */
    private Tratamiento construirTratamiento() {
        // Los datos se validan en el mismo orden en que aparecen en el formulario.
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new ValidacionException("Tipo: debe seleccionar Ortodoncia o Endodoncia.");
        }

        boolean editando = tratamientoEnEdicion != null;
        String codigo = editando ? tratamientoEnEdicion.getCodigo() : Tratamiento.validarCodigo(txtCodigo.getText());
        String descripcion = Tratamiento.validarDescripcion(txtDescripcion.getText());
        int pieza = leerEntero(txtPieza, "Pieza dental", 1, 32);
        int duracion = leerEntero(txtDuracion, "Duración estimada (minutos)", 15, 180);

        int meses = 0;
        int conductos = 0;
        if (TIPO_ORTODONCIA.equals(tipo)) {
            if (cmbAparato.getValue() == null) {
                throw new ValidacionException("Tipo de aparato: debe seleccionar Metálico, Estético o Alineador.");
            }
            meses = leerEntero(txtMeses, "Meses de tratamiento", 6, 36);
        } else {
            conductos = leerEntero(txtConductos, "Cantidad de conductos", 1, 4);
            if (cmbComplejidad.getValue() == null) {
                throw new ValidacionException("Complejidad: debe seleccionar Baja, Media o Alta.");
            }
        }

        Paciente paciente = editando ? tratamientoEnEdicion.getPaciente() : obtenerPaciente();

        Tratamiento tratamiento;
        if (TIPO_ORTODONCIA.equals(tipo)) {
            tratamiento = new Ortodoncia(codigo, descripcion, pieza, duracion, paciente,
                    cmbAparato.getValue(), meses);
        } else {
            tratamiento = new Endodoncia(codigo, descripcion, pieza, duracion, paciente,
                    conductos, cmbComplejidad.getValue());
        }

        tratamiento.setEstado(cmbEstado.getValue());
        return tratamiento;
    }

    /** Obtiene el paciente elegido en la lista o crea uno nuevo con los datos escritos. */
    private Paciente obtenerPaciente() {
        if (chkPacienteNuevo.isSelected()) {
            return new Paciente(txtRut.getText(), txtNombrePaciente.getText(), txtTelefono.getText());
        }
        Paciente seleccionado = cmbPaciente.getValue();
        if (seleccionado == null) {
            throw new ValidacionException("Paciente: debe seleccionar un paciente registrado o registrar uno nuevo.");
        }
        return seleccionado;
    }

    /** Lee un número entero de un campo de texto; si no lo es, explica qué corregir. */
    private int leerEntero(TextField campo, String nombre, int minimo, int maximo) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty()) {
            throw new ValidacionException(nombre + ": no puede estar vacío.");
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new ValidacionException(nombre + ": debe ser un número entero entre "
                    + minimo + " y " + maximo + ".");
        }
    }

    // ----------------------------------------------------------------------
    // Estado de los componentes
    // ----------------------------------------------------------------------

    /** Habilita solo los datos propios del tipo seleccionado y limpia los del otro. */
    private void actualizarPanelesPorTipo() {
        boolean esOrtodoncia = TIPO_ORTODONCIA.equals(cmbTipo.getValue());
        boolean esEndodoncia = TIPO_ENDODONCIA.equals(cmbTipo.getValue());

        panelOrtodoncia.setDisable(!esOrtodoncia);
        panelEndodoncia.setDisable(!esEndodoncia);

        if (!esOrtodoncia) {
            cmbAparato.setValue(null);
            txtMeses.clear();
        }
        if (!esEndodoncia) {
            txtConductos.clear();
            cmbComplejidad.setValue(null);
        }
    }

    /** Alterna entre elegir un paciente registrado y escribir los datos de uno nuevo. */
    private void actualizarModoPaciente() {
        boolean nuevo = chkPacienteNuevo.isSelected();
        cmbPaciente.setDisable(nuevo || tratamientoEnEdicion != null);
        txtRut.setDisable(!nuevo);
        txtNombrePaciente.setDisable(!nuevo);
        txtTelefono.setDisable(!nuevo);

        if (nuevo) {
            cmbPaciente.setValue(null);
        } else {
            txtRut.clear();
            txtNombrePaciente.clear();
            txtTelefono.clear();
        }
    }

    private void mostrarError(String mensaje) {
        lblError.setText(mensaje);
    }

    private void cerrarVentana() {
        ((Stage) btnCancelar.getScene().getWindow()).close();
    }
}
