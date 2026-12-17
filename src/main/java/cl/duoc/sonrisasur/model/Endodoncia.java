package cl.duoc.sonrisasur.model;

import cl.duoc.sonrisasur.exception.ValidacionException;

/**
 * Tratamiento de endodoncia (tratamiento de conductos).
 * Costo estimado: base $55.000 + $15.000 por cada conducto;
 * si la complejidad es alta, se suman $20.000.
 */
public class Endodoncia extends Tratamiento implements Confirmable {

    private static final double COSTO_BASE = 55000;
    private static final double COSTO_POR_CONDUCTO = 15000;
    private static final double RECARGO_COMPLEJIDAD_ALTA = 20000;

    private int cantidadConductos;
    private NivelComplejidad complejidad;

    public Endodoncia(String codigo, String descripcion, int piezaDental, int duracionMinutos,
                      Paciente paciente, int cantidadConductos, NivelComplejidad complejidad) {
        super(codigo, descripcion, piezaDental, duracionMinutos, paciente);
        setCantidadConductos(cantidadConductos);
        setComplejidad(complejidad);
    }

    public int getCantidadConductos() {
        return cantidadConductos;
    }

    public void setCantidadConductos(int cantidadConductos) {
        validarRango("Cantidad de conductos", cantidadConductos, 1, 4);
        this.cantidadConductos = cantidadConductos;
    }

    public NivelComplejidad getComplejidad() {
        return complejidad;
    }

    public void setComplejidad(NivelComplejidad complejidad) {
        if (complejidad == null) {
            throw new ValidacionException("Complejidad: debe seleccionar Baja, Media o Alta.");
        }
        this.complejidad = complejidad;
    }

    @Override
    public double calcularCosto() {
        double costo = COSTO_BASE + COSTO_POR_CONDUCTO * cantidadConductos;
        if (complejidad == NivelComplejidad.ALTA) {
            costo += RECARGO_COMPLEJIDAD_ALTA;
        }
        return costo;
    }

    @Override
    public String getTipo() {
        return "Endodoncia";
    }

    /** Solo las endodoncias de complejidad alta requieren cita de control. */
    @Override
    public boolean requiereCitaControl() {
        return complejidad == NivelComplejidad.ALTA;
    }

    @Override
    public String generarDetallePresupuesto() {
        return "PRESUPUESTO " + getCodigo() + "\n"
                + "Tipo: Endodoncia\n"
                + "Paciente: " + getPaciente() + "\n"
                + "Descripción: " + getDescripcion() + "\n"
                + "Pieza dental: " + getPiezaDental() + "\n"
                + "Duración estimada: " + getDuracionMinutos() + " min\n"
                + "Conductos: " + cantidadConductos + "\n"
                + "Complejidad: " + complejidad + "\n"
                + "Costo estimado: " + formatearPesos(calcularCosto()) + "\n"
                + "Cita de control: " + (requiereCitaControl() ? "Sí, un control posterior" : "No");
    }
}
