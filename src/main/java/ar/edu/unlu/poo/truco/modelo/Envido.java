package ar.edu.unlu.poo.truco.modelo;

import java.util.ArrayList;

/**
 * CLASE Envido (hereda de Apuesta): el envido con su cadena de cantos
 * (envido, envido, real envido, falta envido).
 * Querido, cada envido vale 2 y el real envido 3 (si hay falta envido, vale la falta).
 * No querido, el que cantó último se lleva lo que valía la cadena sin su canto, o 1.
 *
 * Hereda de Apuesta lo común (cantor, esperando respuesta, querida) e implementa los métodos
 * abstractos con las reglas propias del envido.
 * No repite "implements Serializable" ni hace falta: lo hereda de Apuesta.
 *
 * Relación en el diagrama: Envido es una Apuesta (herencia) y usa TipoEnvido (su cadena de cantos).
 */
public class Envido extends Apuesta {
    /** Versión de la clase para la serialización. */
    private static final long serialVersionUID = 1L;
    /** Como máximo se puede cantar "envido, envido" (dos veces seguidas). */
    private static final int MAXIMO_DE_ENVIDOS = 2;

    /** Los cantos que se hicieron en orden, por ejemplo [ENVIDO, ENVIDO, REAL_ENVIDO]. */
    private final ArrayList<TipoEnvido> cadena = new ArrayList<>();
    /** Lo que vale la falta envido, calculado por la Partida en el momento del primer canto. */
    private final int valorFalta;

    /** Crea el envido con el primer canto. Lo crea la Ronda (por eso no es public). */
    Envido(String cantor, TipoEnvido tipo, int valorFalta) {
        super(cantor);
        this.valorFalta = valorFalta;
        cadena.add(tipo);
    }

    /** Se puede subir siguiendo el orden, sin volver atrás y con hasta dos envidos. */
    public boolean puedeSubir(TipoEnvido tipo) {
        TipoEnvido ultimo = cadena.get(cadena.size() - 1);
        if (tipo == TipoEnvido.ENVIDO) {
            return ultimo == TipoEnvido.ENVIDO && cadena.size() < MAXIMO_DE_ENVIDOS;
        }
        return tipo.ordinal() > ultimo.ordinal();
    }

    /** Agrega un canto a la cadena y queda otra vez esperando respuesta (método heredado cantar). */
    void subir(String cantor, TipoEnvido tipo) {
        cadena.add(tipo);
        cantar(cantor);
    }

    /** Implementación del método abstracto: el nombre del último canto de la cadena. */
    @Override
    public String getNombre() {
        return cadena.get(cadena.size() - 1).getNombre();
    }

    /** Implementación del método abstracto: querido vale la suma de toda la cadena. */
    @Override
    public int getPuntosQuerida() {
        return sumarCantos(cadena.size());
    }

    /** Implementación del método abstracto: no querido vale la cadena sin el último canto, o 1. */
    @Override
    public int getPuntosNoQuerida() {
        if (cadena.size() == 1) {
            return 1;
        }
        return sumarCantos(cadena.size() - 1);
    }

    /** Implementación del método abstracto: el envido no querido NO termina la ronda. */
    @Override
    public boolean terminaLaRondaSiNoSeQuiere() {
        return false;
    }

    /** Suma los primeros cantos de la cadena; la falta envido (siempre la última) vale la falta. */
    private int sumarCantos(int cantidad) {
        int total = 0;
        for (int i = 0; i < cantidad; i++) {
            TipoEnvido tipo = cadena.get(i);
            if (tipo == TipoEnvido.FALTA_ENVIDO) {
                return valorFalta;
            }
            total += tipo.getPuntos();
        }
        return total;
    }
}
