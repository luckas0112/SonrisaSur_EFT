package cl.duoc.sonrisasur.dao;

import cl.duoc.sonrisasur.exception.PersistenciaException;
import cl.duoc.sonrisasur.model.Paciente;

import java.util.List;

/**
 * Contrato de acceso a datos de los pacientes.
 * Si una operación no puede completarse, la implementación lanza una
 * {@link PersistenciaException}.
 */
public interface PacienteDAO {

    /** Obtiene todos los pacientes registrados, ordenados por nombre. */
    List<Paciente> obtenerTodos();

    /** Almacena un paciente nuevo y le asigna el identificador generado. */
    void insertar(Paciente paciente);
}
