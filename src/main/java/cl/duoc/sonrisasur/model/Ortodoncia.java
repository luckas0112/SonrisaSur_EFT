package cl.duoc.sonrisasur.model;

import cl.duoc.sonrisasur.exception.ValidacionException;

/**
 * Tratamiento de ortodoncia.
 * Costo estimado: base $120.000 + $20.000 por cada mes de tratamiento;
 * si el aparato es alineador, se suman $80.000.
 */
public class Ortodoncia extends Tratamiento implements Confirmable {

    private static final double COSTO_BASE = 120000;
    private static final double COSTO_POR_MES = 20000;
    private static final double RECARGO_ALINEADOR = 80000;

    private TipoAparato tipoAparato;
    private int mesesTratamiento;

    public Ortodoncia(String codigo, String descripcion, int piezaDental, int duracionMinutos,
                      Paciente paciente, TipoAparato tipoAparato, int mesesTratamiento) {
        super(codigo, descripcion, piezaDental, duracionMinutos, paciente);
        setTipoAparato(tipoAparato);
        setMesesTratamiento(mesesTratamiento);
    }

    public TipoAparato getTipoAparato() {
        return tipoAparato;
    }

    public void setTipoAparato(TipoAparato tipoAparato) {
        if (tipoAparato == null) {
            throw new ValidacionException("Tipo de aparato: debe seleccionar Metálico, Estético o Alineador.");
        }
        this.tipoAparato = tipoAparato;
    }

    public int getMesesTratamiento() {
        return mesesTratamiento;
    }

    public void setMesesTratamiento(int mesesTratamiento) {
        validarRango("Meses de tratamiento", mesesTratamiento, 6, 36);
        this.mesesTratamiento = mesesTratamiento;
    }

    @Override
    public double calcularCosto() {
        double costo = COSTO_BASE + COSTO_POR_MES * mesesTratamiento;
        if (tipoAparato == TipoAparato.ALINEADOR) {
            costo += RECARGO_ALINEADOR;
        }
        return costo;
    }

    @Override
    public String getTipo() {
        return "Ortodoncia";
    }

    /** La ortodoncia siempre requiere controles periódicos. */
    @Override
    public boolean requiereCitaControl() {
        return true;
    }

    @Override
    public String generarDetallePresupuesto() {
        return "PRESUPUESTO " + getCodigo() + "\n"
                + "Tipo: Ortodoncia\n"
                + "Paciente: " + getPaciente() + "\n"
                + "Descripción: " + getDescripcion() + "\n"
                + "Pieza dental: " + getPiezaDental() + "\n"
                + "Duración estimada por sesión: " + getDuracionMinutos() + " min\n"
                + "Aparato: " + tipoAparato + "\n"
                + "Duración del tratamiento: " + mesesTratamiento + " meses\n"
                + "Costo estimado: " + formatearPesos(calcularCosto()) + "\n"
                + "Cita de control: " + (requiereCitaControl() ? "Sí, controles mensuales" : "No");
    }
}
