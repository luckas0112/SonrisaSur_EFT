package cl.duoc.sonrisasur.exception;

/**
 * Se lanza cuando un dato ingresado no cumple el formato, el rango o la lista
 * de opciones permitida. El mensaje indica qué debe corregir el usuario.
 */
public class ValidacionException extends RuntimeException {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
