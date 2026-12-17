package cl.duoc.sonrisasur.exception;

/**
 * Indica que una operación sobre la base de datos no pudo completarse.
 * Las clases DAO la lanzan para que el resto de la aplicación no dependa de
 * SQLException ni del mecanismo de almacenamiento.
 */
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
