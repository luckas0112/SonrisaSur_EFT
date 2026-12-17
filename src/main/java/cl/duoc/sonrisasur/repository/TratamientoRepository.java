package cl.duoc.sonrisasur.repository;

import cl.duoc.sonrisasur.dao.PacienteDAO;
import cl.duoc.sonrisasur.dao.TratamientoDAO;
import cl.duoc.sonrisasur.exception.ReglaNegocioException;
import cl.duoc.sonrisasur.model.Paciente;
import cl.duoc.sonrisasur.model.Tratamiento;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Centraliza las operaciones sobre los tratamientos y aplica las reglas de
 * negocio de la clínica. Es la única clase con la que conversan los
 * controladores.
 * <p>
 * Trabaja únicamente con las interfaces {@link TratamientoDAO} y
 * {@link PacienteDAO}: no sabe cómo ni dónde se guardan los datos. Las
 * implementaciones concretas se le entregan al crearlo.
 * <p>
 * Reglas de negocio:
 * <ul>
 *     <li>R2: cada paciente puede tener como máximo 3 tratamientos.</li>
 *     <li>R3: como máximo 10 ortodoncias y 8 endodoncias sin finalizar.</li>
 * </ul>
 */
public class TratamientoRepository {

    public static final int MAXIMO_POR_PACIENTE = 3;

    private static final Map<String, Integer> CAPACIDAD_POR_TIPO = Map.of(
            "Ortodoncia", 10,
            "Endodoncia", 8
    );

    private final TratamientoDAO tratamientoDAO;
    private final PacienteDAO pacienteDAO;

    /** Tratamientos leídos por última vez desde el almacenamiento. */
    private final List<Tratamiento> tratamientos = new ArrayList<>();

    public TratamientoRepository(TratamientoDAO tratamientoDAO, PacienteDAO pacienteDAO) {
        this.tratamientoDAO = tratamientoDAO;
        this.pacienteDAO = pacienteDAO;
    }

    // ----------------------------------------------------------------------
    // Consultas
    // ----------------------------------------------------------------------

    /** Lee los tratamientos desde el almacenamiento y los entrega. */
    public List<Tratamiento> obtenerTodos() {
        recargar();
        return new ArrayList<>(tratamientos);
    }

    /** Entrega los pacientes registrados. */
    public List<Paciente> obtenerPacientes() {
        return pacienteDAO.obtenerTodos();
    }

    /** Cantidad de tratamientos registrados (según la última lectura). */
    public int contarRegistrados() {
        return tratamientos.size();
    }

    /** Suma del costo estimado de todos los tratamientos (según la última lectura). */
    public double sumarCostos() {
        double total = 0;
        for (Tratamiento tratamiento : tratamientos) {
            total += tratamiento.calcularCosto();
        }
        return total;
    }

    /** Indica si ya existe un tratamiento con ese código. */
    public boolean existeCodigo(String codigo) {
        for (Tratamiento tratamiento : tratamientos) {
            if (tratamiento.getCodigo().equals(codigo)) {
                return true;
            }
        }
        return false;
    }

    // ----------------------------------------------------------------------
    // Operaciones de escritura
    // ----------------------------------------------------------------------

    /**
     * Registra un tratamiento nuevo. Si su paciente aún no está registrado
     * (identificador 0), lo registra en ese momento.
     *
     * @throws ReglaNegocioException si el código o el RUT ya existen, o si se
     *                               supera algún límite de la clínica
     */
    public void registrar(Tratamiento tratamiento) {
        recargar();

        if (existeCodigo(tratamiento.getCodigo())) {
            throw new ReglaNegocioException("Código: ya existe un tratamiento con el código "
                    + tratamiento.getCodigo() + ".");
        }

        Paciente paciente = tratamiento.getPaciente();
        boolean pacienteNuevo = paciente.getId() == 0;

        if (pacienteNuevo) {
            verificarRutNoRegistrado(paciente);
        } else {
            verificarLimitePorPaciente(paciente);
        }
        verificarCapacidadPorTipo(tratamiento);

        if (pacienteNuevo) {
            pacienteDAO.insertar(paciente);
        }
        tratamientoDAO.insertar(tratamiento);
        recargar();
    }

    /**
     * Guarda los cambios de un tratamiento existente.
     *
     * @throws ReglaNegocioException si el cambio supera la capacidad de su tipo
     */
    public void actualizar(Tratamiento tratamiento) {
        recargar();

        if (!existeCodigo(tratamiento.getCodigo())) {
            throw new ReglaNegocioException("El tratamiento " + tratamiento.getCodigo() + " ya no existe.");
        }
        verificarCapacidadPorTipo(tratamiento);

        tratamientoDAO.actualizar(tratamiento);
        recargar();
    }

    /** Elimina el tratamiento con el código indicado. */
    public void eliminar(String codigo) {
        tratamientoDAO.eliminar(codigo);
        tratamientos.removeIf(tratamiento -> tratamiento.getCodigo().equals(codigo));
    }

    // ----------------------------------------------------------------------
    // Reglas de negocio
    // ----------------------------------------------------------------------

    /** R2: un paciente no puede superar el máximo de tratamientos. */
    private void verificarLimitePorPaciente(Paciente paciente) {
        int cantidad = 0;
        for (Tratamiento tratamiento : tratamientos) {
            if (tratamiento.getPaciente().getId() == paciente.getId()) {
                cantidad++;
            }
        }
        if (cantidad >= MAXIMO_POR_PACIENTE) {
            throw new ReglaNegocioException("No se puede registrar: " + paciente.getNombreCompleto()
                    + " ya tiene " + MAXIMO_POR_PACIENTE + " tratamientos, que es el máximo por paciente.");
        }
    }

    /** R3: cada tipo admite un máximo de tratamientos sin finalizar. */
    private void verificarCapacidadPorTipo(Tratamiento nuevo) {
        if (!nuevo.estaActivo()) {
            return;
        }
        int capacidad = CAPACIDAD_POR_TIPO.getOrDefault(nuevo.getTipo(), Integer.MAX_VALUE);

        long activos = tratamientos.stream()
                .filter(t -> t.getTipo().equals(nuevo.getTipo()))
                .filter(Tratamiento::estaActivo)
                .filter(t -> !t.getCodigo().equals(nuevo.getCodigo()))
                .count();

        if (activos >= capacidad) {
            throw new ReglaNegocioException("No hay capacidad para más tratamientos de " + nuevo.getTipo()
                    + ": ya hay " + capacidad + " sin finalizar.");
        }
    }

    private void verificarRutNoRegistrado(Paciente nuevo) {
        for (Paciente existente : pacienteDAO.obtenerTodos()) {
            if (existente.getRut().equals(nuevo.getRut())) {
                throw new ReglaNegocioException("RUT: ya existe un paciente registrado con el RUT "
                        + nuevo.getRut() + ". Selecciónalo de la lista.");
            }
        }
    }

    // ----------------------------------------------------------------------
    // Auxiliar
    // ----------------------------------------------------------------------

    private void recargar() {
        List<Tratamiento> leidos = tratamientoDAO.obtenerTodos();
        tratamientos.clear();
        tratamientos.addAll(leidos);
    }
}
