package ar.edu.unlu.poo.truco.modelo;

import java.util.ArrayList;
import java.util.Collections;

/**
 * CLASE Mazo: las 40 cartas del truco (baraja española sin 8 ni 9). Se arma mezclado y reparte.
 *
 * NO implementa Serializable porque no se guarda en ningún lado: la Ronda lo crea en su constructor
 * como variable local, reparte y lo descarta (por eso en el diagrama es una dependencia punteada
 * Ronda ---> Mazo y no una asociación).
 */
public class Mazo {
    /** Los números que tiene la baraja del truco (sin 8 ni 9). */
    private static final int[] NUMEROS = {1, 2, 3, 4, 5, 6, 7, 10, 11, 12};

    /** Las cartas que quedan en el mazo. */
    private final ArrayList<Carta> cartas = new ArrayList<>();

    /** Crea las 40 cartas (4 palos x 10 números) y las mezcla. */
    Mazo() {
        for (Palo palo : Palo.values()) {
            for (int numero : NUMEROS) {
                cartas.add(new Carta(palo, numero));
            }
        }
        Collections.shuffle(cartas);
    }

    /** Saca del mazo la cantidad de cartas pedida (de arriba) y las devuelve. */
    ArrayList<Carta> repartir(int cantidad) {
        ArrayList<Carta> repartidas = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            repartidas.add(cartas.remove(0));
        }
        return repartidas;
    }
}
