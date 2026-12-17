package cl.duoc.sonrisasur.model;

import cl.duoc.sonrisasur.exception.ValidacionException;

/**
 * Estados posibles de un tratamiento, en el orden en que ocurren.
 * Todo tratamiento se registra en el primero (Agendado).
 */
public enum EstadoTratamiento {

    AGENDADO("Agendado"),
    EN_CURSO("En curso"),
    FINALIZADO("Finalizado");

    private final String nombre;

    EstadoTratamiento(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    /** Convierte el texto almacenado o ingresado en el estado correspondiente. */
    public static EstadoTratamiento desdeNombre(String nombre) {
        for (EstadoTratamiento estado : values()) {
            if (estado.nombre.equals(nombre)) {
                return estado;
            }
        }
        throw new ValidacionException("Estado no válido: debe ser Agendado, En curso o Finalizado.");
    }

    @Override
    public String toString() {
        return nombre;
    }
}
