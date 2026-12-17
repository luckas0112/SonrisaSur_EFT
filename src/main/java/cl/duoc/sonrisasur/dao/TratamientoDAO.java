package cl.duoc.sonrisasur.dao;

import cl.duoc.sonrisasur.exception.PersistenciaException;
import cl.duoc.sonrisasur.model.Tratamiento;

import java.util.List;

/**
 * Contrato de acceso a datos de los tratamientos.
 * <p>
 * Define qué operaciones necesita la aplicación, sin indicar dónde ni cómo se
 * guarda la información. Cada forma de almacenamiento corresponde a una clase
 * que implementa esta interfaz. Si una operación no puede completarse, la
 * implementación lanza una {@link PersistenciaException}.
 */
public interface TratamientoDAO {

    /**
     * Obtiene todos los tratamientos con su paciente, cada uno como objeto de
     * su tipo real (Ortodoncia o Endodoncia).
     */
    List<Tratamiento> obtenerTodos();

    /** Almacena un tratamiento nuevo con todos sus datos. */
    void insertar(Tratamiento tratamiento);

    /** Reemplaza los datos del tratamiento que tiene el mismo código. */
    void actualizar(Tratamiento tratamiento);

    /** Elimina el tratamiento con el código indicado. */
    void eliminar(String codigo);
}
