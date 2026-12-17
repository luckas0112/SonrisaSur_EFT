package cl.duoc.sonrisasur.model;

/**
 * Contrato común de los tratamientos que se pueden presupuestar y confirmar
 * con el paciente. Cada tipo de tratamiento lo implementa a su manera.
 */
public interface Confirmable {

    /**
     * Genera el detalle formateado del presupuesto del tratamiento.
     *
     * @return texto con los datos del tratamiento y su costo estimado
     */
    String generarDetallePresupuesto();

    /**
     * Indica si el tratamiento exige una cita de control posterior.
     *
     * @return true si requiere cita de control
     */
    boolean requiereCitaControl();
}
