package cl.duoc.sonrisasur.model;

import cl.duoc.sonrisasur.exception.ValidacionException;

/** Niveles de complejidad de una endodoncia. */
public enum NivelComplejidad {

    BAJA("Baja"),
    MEDIA("Media"),
    ALTA("Alta");

    private final String nombre;

    NivelComplejidad(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public static NivelComplejidad desdeNombre(String nombre) {
        for (NivelComplejidad nivel : values()) {
            if (nivel.nombre.equals(nombre)) {
                return nivel;
            }
        }
        throw new ValidacionException("Complejidad no válida: debe ser Baja, Media o Alta.");
    }

    /**
     * Convierte el código almacenado en la base de datos (BAJA, MEDIA o ALTA)
     * en el nivel de complejidad correspondiente.
     */
    public static NivelComplejidad desdeCodigo(String codigo) {
        for (NivelComplejidad nivel : values()) {
            if (nivel.name().equals(codigo)) {
                return nivel;
            }
        }
        throw new ValidacionException("Complejidad no válida: " + codigo + ".");
    }

    @Override
    public String toString() {
        return nombre;
    }
}
