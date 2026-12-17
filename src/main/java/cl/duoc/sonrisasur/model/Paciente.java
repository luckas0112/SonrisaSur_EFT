package cl.duoc.sonrisasur.model;

import cl.duoc.sonrisasur.exception.ValidacionException;

import java.util.regex.Pattern;

/**
 * Paciente de la clínica. Un paciente puede tener varios tratamientos
 * asociados (cada tratamiento guarda la referencia a su paciente).
 * <p>
 * El identificador ({@code id}) lo genera la base de datos; vale 0 mientras
 * el paciente no ha sido almacenado.
 */
public class Paciente {

    private static final Pattern FORMATO_RUT = Pattern.compile("\\d{7,8}-[0-9K]");
    private static final Pattern FORMATO_TELEFONO = Pattern.compile("\\d{9}");

    private int id;
    private String rut;
    private String nombreCompleto;
    private String telefono;

    /** Constructor para un paciente nuevo (aún sin identificador). */
    public Paciente(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    /** Constructor para reconstruir un paciente leído desde la base de datos. */
    public Paciente(int id, String rut, String nombreCompleto, String telefono) {
        this(rut, nombreCompleto, telefono);
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    /**
     * Valida y guarda el RUT. Acepta puntos y guion; se almacena sin puntos,
     * con guion y con la K en mayúscula (por ejemplo, 12345678-5).
     */
    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new ValidacionException("RUT: no puede estar vacío.");
        }
        String limpio = rut.trim().replace(".", "").toUpperCase();
        if (!FORMATO_RUT.matcher(limpio).matches()) {
            throw new ValidacionException("RUT: debe tener el formato 12345678-5 (con guion y dígito verificador).");
        }
        String cuerpo = limpio.substring(0, limpio.indexOf('-'));
        char verificador = limpio.charAt(limpio.length() - 1);
        if (calcularDigitoVerificador(cuerpo) != verificador) {
            throw new ValidacionException("RUT: el dígito verificador no corresponde.");
        }
        this.rut = limpio;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new ValidacionException("Nombre del paciente: no puede estar vacío.");
        }
        if (nombreCompleto.trim().length() > 100) {
            throw new ValidacionException("Nombre del paciente: no puede superar los 100 caracteres.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new ValidacionException("Teléfono: no puede estar vacío.");
        }
        if (!FORMATO_TELEFONO.matcher(telefono.trim()).matches()) {
            throw new ValidacionException("Teléfono: debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }

    /** Calcula el dígito verificador de un RUT (algoritmo módulo 11). */
    private static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return (char) ('0' + resto);
    }

    /** Texto que se muestra en las listas desplegables. */
    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
