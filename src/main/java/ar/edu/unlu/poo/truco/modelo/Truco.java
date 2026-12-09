package ar.edu.unlu.poo.truco.modelo;

/**
 * CLASE Truco (hereda de Apuesta): el truco con su nivel (truco, retruco o vale cuatro) y quién tiene
 * el quiero, que es el único que puede subirlo. Querido vale 2, 3 o 4; no querido, uno menos.
 *
 * Es la única Apuesta que, si no se quiere, termina la ronda (terminaLaRondaSiNoSeQuiere = true).
 *
 * Relación en el diagrama: Truco es una Apuesta (herencia) y tiene un NivelTruco.
 */
public class Truco extends Apuesta {
    /** Versión de la clase para la serialización. */
    private static final long serialVersionUID = 1L;

    /** Nivel actual del canto: empieza en TRUCO. */
    private NivelTruco nivel = NivelTruco.TRUCO;
    /** Nombre del jugador que aceptó el último nivel: su equipo es el único que puede subir. */
    private String tieneElQuiero;

    /** Crea el truco con el primer canto. Lo crea la Ronda. */
    Truco(String cantor) {
        super(cantor);
    }

    /** Subir al nivel siguiente (si estaba esperando respuesta, eso significa que se quiso). */
    void subir(String cantor) {
        nivel = nivel.getSiguiente();
        cantar(cantor);
    }

    /**
     * Sobrescribe aceptar() de Apuesta: hace lo mismo (super.aceptar) y además recuerda quién
     * tiene el quiero. Ejemplo de redefinición de un método heredado que NO es abstracto.
     */
    @Override
    void aceptar(String quienAcepta) {
        super.aceptar(quienAcepta);
        tieneElQuiero = quienAcepta;
    }

    /** True si alguno de los niveles ya se quiso: desde ahí no se puede cantar envido. */
    public boolean fueQuerido() {
        return isQuerida() || nivel != NivelTruco.TRUCO;
    }

    /** Implementación del método abstracto: el nombre del nivel actual. */
    @Override
    public String getNombre() {
        return nivel.getNombre();
    }

    /** Implementación del método abstracto: los puntos del nivel actual. */
    @Override
    public int getPuntosQuerida() {
        return nivel.getPuntos();
    }

    /** Implementación del método abstracto: no querido vale un punto menos que el nivel. */
    @Override
    public int getPuntosNoQuerida() {
        return nivel.getPuntos() - 1;
    }

    /** Implementación del método abstracto: el truco no querido SÍ termina la ronda. */
    @Override
    public boolean terminaLaRondaSiNoSeQuiere() {
        return true;
    }

    /** El nivel actual del truco. */
    public NivelTruco getNivel() {
        return nivel;
    }

    /** Nombre del jugador que tiene el quiero (o null si nadie quiso todavía). */
    public String getTieneElQuiero() {
        return tieneElQuiero;
    }
}
