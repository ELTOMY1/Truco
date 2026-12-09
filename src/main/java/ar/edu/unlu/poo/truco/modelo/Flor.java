package ar.edu.unlu.poo.truco.modelo;

import java.util.ArrayList;

/**
 * CLASE Flor (hereda de Apuesta): la flor, cuando el otro equipo también tiene una y hay que
 * responderla. La cadena empieza con "flor" y se puede subir a contraflor o contraflor al resto
 * (sin volver atrás).
 * Querida: la flor sola vale 3 para cada equipo, la contraflor 6 y la contraflor al resto, el resto.
 * No querida ("con flor me achico"): el que cantó último se lleva 4, o 6 si había contraflor antes.
 *
 * Relación en el diagrama: Flor es una Apuesta (herencia) y usa TipoFlor (su cadena de cantos).
 */
public class Flor extends Apuesta {
    /** Versión de la clase para la serialización. */
    private static final long serialVersionUID = 1L;
    /** Puntos que se lleva el que cantó si el rival "se achica" (no quiere) la flor. */
    private static final int PUNTOS_ACHICARSE = 4;

    /** Los cantos de flor hechos en orden, por ejemplo [FLOR, CONTRAFLOR]. */
    private final ArrayList<TipoFlor> cadena = new ArrayList<>();
    /** Lo que vale la contraflor al resto (lo mismo que la falta envido), calculado por la Partida. */
    private final int valorResto;

    /** Crea la flor con el primer canto "flor". Lo crea la Ronda. */
    Flor(String cantor, int valorResto) {
        super(cantor);
        this.valorResto = valorResto;
        cadena.add(TipoFlor.FLOR);
    }

    /** Se puede subir siguiendo el orden: de flor a contraflor o al resto, y de contraflor al resto. */
    public boolean puedeSubir(TipoFlor tipo) {
        return tipo.ordinal() > getUltimo().ordinal();
    }

    /** Agrega un canto a la cadena y queda otra vez esperando respuesta. */
    void subir(String cantor, TipoFlor tipo) {
        cadena.add(tipo);
        cantar(cantor);
    }

    /** True si todavía nadie subió: querer es "flor contra flor". */
    public boolean esSoloFlor() {
        return cadena.size() == 1;
    }

    /** El último canto de la cadena. */
    private TipoFlor getUltimo() {
        return cadena.get(cadena.size() - 1);
    }

    /** Implementación del método abstracto: el nombre del último canto. */
    @Override
    public String getNombre() {
        return getUltimo().getNombre();
    }

    /** Implementación del método abstracto: lo que vale el último canto (o el resto). */
    @Override
    public int getPuntosQuerida() {
        return getUltimo() == TipoFlor.CONTRAFLOR_AL_RESTO ? valorResto : getUltimo().getPuntos();
    }

    /** Implementación del método abstracto: 4 si se achica, o lo que valía el canto anterior. */
    @Override
    public int getPuntosNoQuerida() {
        if (cadena.size() <= 2) {
            return PUNTOS_ACHICARSE;
        }
        return cadena.get(cadena.size() - 2).getPuntos();
    }

    /** Implementación del método abstracto: la flor no querida NO termina la ronda. */
    @Override
    public boolean terminaLaRondaSiNoSeQuiere() {
        return false;
    }
}
