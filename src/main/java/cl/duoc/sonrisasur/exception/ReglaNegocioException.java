package cl.duoc.sonrisasur.exception;

/**
 * Se lanza cuando una operación incumple una regla de negocio de la clínica
 * (por ejemplo, superar el máximo de tratamientos por paciente).
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
