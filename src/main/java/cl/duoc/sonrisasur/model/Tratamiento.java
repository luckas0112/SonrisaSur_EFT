package cl.duoc.sonrisasur.model;

import cl.duoc.sonrisasur.exception.ValidacionException;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Representa cualquier tratamiento dental de la clínica SonrisaSur.
 * Define los datos comunes y delega en cada tipo de tratamiento el cálculo
 * de su costo estimado.
 * <p>
 * El código (formato TR-0000) se define al crear el tratamiento y no puede
 * modificarse después: por eso no existe un método para cambiarlo.
 */
public abstract class Tratamiento {

    private static final Pattern FORMATO_CODIGO = Pattern.compile("TR-\\d{4}");
    private static final NumberFormat FORMATO_PESOS =
            NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));

    private final String codigo;
    private final Paciente paciente;
    private String descripcion;
    private int piezaDental;
    private int duracionMinutos;
    private EstadoTratamiento estado;

    /**
     * Crea un tratamiento nuevo. Siempre parte en el estado Agendado.
     *
     * @throws ValidacionException si algún dato no es válido
     */
    protected Tratamiento(String codigo, String descripcion, int piezaDental,
                          int duracionMinutos, Paciente paciente) {
        this.codigo = validarCodigo(codigo);
        if (paciente == null) {
            throw new ValidacionException("Paciente: debe seleccionar o registrar un paciente.");
        }
        this.paciente = paciente;
        setDescripcion(descripcion);
        setPiezaDental(piezaDental);
        setDuracionMinutos(duracionMinutos);
        this.estado = EstadoTratamiento.AGENDADO;
    }

    // ----------------------------------------------------------------------
    // Acceso a los datos
    // ----------------------------------------------------------------------

    public String getCodigo() {
        return codigo;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = validarDescripcion(descripcion);
    }

    /**
     * Valida una descripción y la devuelve sin espacios sobrantes.
     *
     * @throws ValidacionException si está vacía o supera los 200 caracteres
     */
    public static String validarDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new ValidacionException("Descripción: no puede estar vacía.");
        }
        if (descripcion.trim().length() > 200) {
            throw new ValidacionException("Descripción: no puede superar los 200 caracteres.");
        }
        return descripcion.trim();
    }

    public int getPiezaDental() {
        return piezaDental;
    }

    public void setPiezaDental(int piezaDental) {
        validarRango("Pieza dental", piezaDental, 1, 32);
        this.piezaDental = piezaDental;
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(int duracionMinutos) {
        validarRango("Duración estimada (minutos)", duracionMinutos, 15, 180);
        this.duracionMinutos = duracionMinutos;
    }

    public EstadoTratamiento getEstado() {
        return estado;
    }

    public void setEstado(EstadoTratamiento estado) {
        if (estado == null) {
            throw new ValidacionException("Estado: debe seleccionar un estado.");
        }
        this.estado = estado;
    }

    /** Un tratamiento está activo mientras no se encuentra Finalizado. */
    public boolean estaActivo() {
        return estado != EstadoTratamiento.FINALIZADO;
    }

    // ----------------------------------------------------------------------
    // Comportamiento propio de cada tipo (polimorfismo)
    // ----------------------------------------------------------------------

    /**
     * Calcula el costo estimado según las reglas propias de cada tipo.
     *
     * @return costo estimado en pesos
     */
    public abstract double calcularCosto();

    /**
     * Retorna el nombre del tipo de tratamiento (Ortodoncia o Endodoncia).
     *
     * @return tipo de tratamiento
     */
    public abstract String getTipo();

    // ----------------------------------------------------------------------
    // Búsqueda (sobrecarga de métodos)
    // ----------------------------------------------------------------------

    /**
     * Indica si el tratamiento coincide con el texto buscado, comparando el
     * código y los datos del paciente (nombre y RUT).
     */
    public boolean coincide(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase().replace(".", "");
        return codigo.toLowerCase().contains(buscado)
                || paciente.getNombreCompleto().toLowerCase().contains(buscado)
                || paciente.getRut().toLowerCase().contains(buscado);
    }

    /**
     * Indica si el tratamiento coincide con el texto buscado y con el tipo
     * seleccionado. El tipo "Todos" (o vacío) no restringe el resultado.
     */
    public boolean coincide(String texto, String tipo) {
        boolean cumpleTipo = tipo == null || tipo.equals("Todos") || tipo.equals(getTipo());
        return cumpleTipo && coincide(texto);
    }

    // ----------------------------------------------------------------------
    // Utilidades para las clases derivadas
    // ----------------------------------------------------------------------

    /** Valida que un número esté dentro de un rango; si no, explica qué corregir. */
    protected static void validarRango(String campo, int valor, int minimo, int maximo) {
        if (valor < minimo || valor > maximo) {
            throw new ValidacionException(campo + ": debe estar entre " + minimo + " y " + maximo + ".");
        }
    }

    /** Da formato de pesos chilenos a un monto (por ejemplo, $120.000). */
    protected static String formatearPesos(double monto) {
        return "$" + FORMATO_PESOS.format(monto);
    }

    /**
     * Valida el formato del código (TR- seguido de 4 dígitos) y lo devuelve
     * normalizado en mayúsculas.
     *
     * @throws ValidacionException si está vacío o no respeta el formato
     */
    public static String validarCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new ValidacionException("Código: no puede estar vacío.");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!FORMATO_CODIGO.matcher(limpio).matches()) {
            throw new ValidacionException("Código: debe tener el formato TR- seguido de 4 dígitos, por ejemplo TR-0001.");
        }
        return limpio;
    }

    @Override
    public String toString() {
        return codigo + " | " + getTipo() + " | " + paciente.getNombreCompleto();
    }
}
