package ar.edu.unlu.poo.truco.modelo;

/**
 * ENUM NivelTruco: los niveles del truco, en orden, con los puntos que vale cada uno querido.
 * Se usa un enum porque son valores fijos y conocidos; además cada constante guarda su nombre y puntos.
 */
public enum NivelTruco {
    TRUCO("truco", 2),
    RETRUCO("retruco", 3),
    VALE_CUATRO("vale cuatro", 4);

    /** Nombre para mostrar, por ejemplo "retruco". */
    private final String nombre;
    /** Puntos que vale querido. */
    private final int puntos;

    /** Constructor del enum (siempre privado): asigna nombre y puntos a cada constante. */
    NivelTruco(String nombre, int puntos) {
        this.nombre = nombre;
        this.puntos = puntos;
    }

    /** El nivel que sigue, o null si ya es vale cuatro. */
    public NivelTruco getSiguiente() {
        int siguiente = ordinal() + 1;
        return siguiente < values().length ? values()[siguiente] : null;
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
