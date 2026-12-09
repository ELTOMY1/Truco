package ar.edu.unlu.poo.truco.modelo;

/**
 * ENUM TipoFlor: los cantos de la flor, en orden, con lo que vale cada uno querido.
 * La contraflor al resto no tiene un valor fijo (por eso 0): vale lo mismo que la falta envido.
 * El orden de las constantes importa: Flor.puedeSubir() usa ordinal() para no volver atrás.
 */
public enum TipoFlor {
    FLOR("flor", 3),
    CONTRAFLOR("contraflor", 6),
    CONTRAFLOR_AL_RESTO("contraflor al resto", 0);

    /** Nombre para mostrar. */
    private final String nombre;
    /** Puntos que vale querido. */
    private final int puntos;

    /** Constructor del enum: asigna nombre y puntos. */
    TipoFlor(String nombre, int puntos) {
        this.nombre = nombre;
        this.puntos = puntos;
    }

    /** Nombre para mostrar. */
    public String getNombre() {
        return nombre;
    }

    /** Puntos que vale querido. */
    public int getPuntos() {
        return puntos;
    }
}
