package cl.duoc.sonrisasur.model;

import cl.duoc.sonrisasur.exception.ValidacionException;

/** Tipos de aparato de ortodoncia. */
public enum TipoAparato {

    METALICO("Metálico"),
    ESTETICO("Estético"),
    ALINEADOR("Alineador");

    private final String nombre;

    TipoAparato(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public static TipoAparato desdeNombre(String nombre) {
        for (TipoAparato tipo : values()) {
            if (tipo.nombre.equals(nombre)) {
                return tipo;
            }
        }
        throw new ValidacionException("Tipo de aparato no válido: debe ser Metálico, Estético o Alineador.");
    }

    /**
     * Convierte el código almacenado en la base de datos (METALICO, ESTETICO o
     * ALINEADOR, sin tildes) en el tipo de aparato correspondiente.
     */
    public static TipoAparato desdeCodigo(String codigo) {
        for (TipoAparato tipo : values()) {
            if (tipo.name().equals(codigo)) {
                return tipo;
            }
        }
        throw new ValidacionException("Tipo de aparato no válido: " + codigo + ".");
    }

    @Override
    public String toString() {
        return nombre;
    }
}
