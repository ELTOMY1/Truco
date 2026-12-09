package ar.edu.unlu.poo.truco.modelo;

import java.io.Serializable;
import java.util.Objects;

/**
 * CLASE Carta: una carta de la baraja española (palo + número). Es "experta" en su propio valor:
 * sabe cuánto vale para el truco y para el envido, así ninguna otra clase tiene que conocer la
 * jerarquía de las cartas.
 *
 * Es inmutable (sus atributos son final): una vez creada no cambia.
 * Cada carta existe una sola vez en el mazo, por eso dos cartas son iguales (equals) si tienen
 * el mismo palo y el mismo número. Esto es importante porque la carta viaja por RMI y llega al
 * servidor como OTRO objeto (una copia): con equals el Jugador la puede encontrar en su mano.
 *
 * Relación en el diagrama: Carta tiene un Palo (asociación con el enum).
 */
public class Carta implements Serializable {
    /** Versión de la clase para la serialización. */
    private static final long serialVersionUID = 1L;

    /** Palo de la carta (espada, basto, oro o copa). */
    private final Palo palo;
    /** Número de la carta: 1 a 7, 10, 11 o 12. */
    private final int numero;

    /** Crea una carta con su palo y su número (lo usa el Mazo al armarse). */
    public Carta(Palo palo, int numero) {
        this.palo = palo;
        this.numero = numero;
    }

    /**
     * Lugar de la carta en la jerarquía del truco: 14 es el 1 de espada y 1 son los 4.
     * Las cartas del mismo renglón de la jerarquía dan el mismo valor (por eso puede haber parda).
     */
    public int getValorTruco() {
        if (numero == 1 && palo == Palo.ESPADA) {
            return 14;
        }
        if (numero == 1 && palo == Palo.BASTO) {
            return 13;
        }
        if (numero == 7 && palo == Palo.ESPADA) {
            return 12;
        }
        if (numero == 7 && palo == Palo.ORO) {
            return 11;
        }
        if (numero == 3) {
            return 10;
        }
        if (numero == 2) {
            return 9;
        }
        if (numero == 1) {
            return 8;
        }
        if (numero >= 10) {
            return numero - 5; // 12 vale 7, 11 vale 6 y 10 vale 5
        }
        if (numero == 7) {
            return 4;
        }
        return numero - 3; // 6 vale 3, 5 vale 2 y 4 vale 1
    }

    /** Valor para los tantos: del 1 al 7 su número; el 10, el 11 y el 12 valen 0. */
    public int getValorEnvido() {
        return numero <= 7 ? numero : 0;
    }

    /** Nombre de la imagen de la carta, por ejemplo "espada_1" (la vista busca espada_1.png). */
    public String getCodigo() {
        return palo.getNombre() + "_" + numero;
    }

    /** Devuelve el palo (lo usa el Jugador para ver si tiene flor o pareja para el envido). */
    public Palo getPalo() {
        return palo;
    }

    /** Texto para mostrar, por ejemplo "1 de espada". */
    @Override
    public String toString() {
        return numero + " de " + palo.getNombre();
    }

    /** Dos cartas son iguales si tienen el mismo palo y el mismo número. */
    @Override
    public boolean equals(Object otro) {
        if (otro == null || getClass() != otro.getClass()) {
            return false;
        }
        Carta carta = (Carta) otro;
        return palo == carta.palo && numero == carta.numero;
    }

    /** Se redefine junto con equals (regla de Java: objetos iguales deben dar el mismo hashCode). */
    @Override
    public int hashCode() {
        return Objects.hash(palo, numero);
    }
}
