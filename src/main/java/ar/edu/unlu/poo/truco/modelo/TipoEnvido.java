package ar.edu.unlu.poo.truco.modelo;

/**
 * ENUM TipoEnvido: los cantos del envido, en el orden en que se pueden cantar, con lo que vale cada
 * uno querido. La falta envido no tiene un valor fijo (por eso 0): lo calcula la partida.
 * El orden de las constantes importa: Envido.puedeSubir() usa ordinal() para no volver atrás.
 */
public enum TipoEnvido {
    ENVIDO("envido", 2),
    REAL_ENVIDO("real envido", 3),
    FALTA_ENVIDO("falta envido", 0);

    /** Nombre para mostrar. */
    private final String nombre;
    /** Puntos que suma querido. */
    private final int puntos;

    /** Constructor del enum: asigna nombre y puntos. */
    TipoEnvido(String nombre, int puntos) {
        this.nombre = nombre;
        this.puntos = puntos;
    }

    /** Nombre para mostrar. */
    public String getNombre() {
        return nombre;
    }

    /** Puntos que suma querido. */
    public int getPuntos() {
        return puntos;
    }
}
