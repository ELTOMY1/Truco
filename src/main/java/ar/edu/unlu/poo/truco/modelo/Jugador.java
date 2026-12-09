package ar.edu.unlu.poo.truco.modelo;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * CLASE Jugador: un jugador de la partida, con su nombre y sus cartas. Guarda las 3 cartas que se le
 * repartieron (para calcular los tantos y la flor aunque ya las haya tirado) y las que todavía tiene
 * en la mano. Los puntos NO son del jugador sino de su Equipo.
 *
 * Es "experto" en sus cartas: sabe si tiene flor y cuántos tantos tiene para el envido.
 *
 * Relación en el diagrama: Jugador tiene Cartas (dos listas: repartidas y en mano). Lo crea la Partida,
 * lo agrupa el Equipo y lo usa la Ronda para el orden y el turno.
 */
public class Jugador implements Serializable {
    /** Versión de la clase para la serialización. */
    private static final long serialVersionUID = 1L;
    /** Dos cartas del mismo palo suman 20 más sus valores en el envido. */
    private static final int PUNTOS_DOS_DEL_MISMO_PALO = 20;

    /** Nombre del jugador (no cambia, por eso es final). */
    private final String nombre;
    /** Las 3 cartas que recibió en esta ronda (no se sacan al tirar: sirven para los tantos). */
    private ArrayList<Carta> cartasRepartidas = new ArrayList<>();
    /** Las cartas que todavía no tiró. */
    private ArrayList<Carta> cartasEnMano = new ArrayList<>();

    /** Crea el jugador con su nombre (lo crea la Partida). */
    Jugador(String nombre) {
        this.nombre = nombre;
    }

    /** Recibe las cartas nuevas de la ronda (las guarda como repartidas y como en mano). */
    void recibirCartas(ArrayList<Carta> cartas) {
        cartasRepartidas = new ArrayList<>(cartas);
        cartasEnMano = new ArrayList<>(cartas);
    }

    /** Saca la carta de la mano (funciona con una copia de la carta gracias a Carta.equals). */
    void tirarCarta(Carta carta) {
        cartasEnMano.remove(carta);
    }

    /** True si el jugador todavía tiene esa carta en la mano. */
    public boolean tieneCarta(Carta carta) {
        return cartasEnMano.contains(carta);
    }

    /** True si ya tiró al menos una carta en esta ronda (después no se puede cantar envido). */
    public boolean yaTiroAlgunaCarta() {
        return cartasEnMano.size() < cartasRepartidas.size();
    }

    /** Tiene flor si las tres cartas que le repartieron son del mismo palo. */
    public boolean tieneFlor() {
        for (Carta carta : cartasRepartidas) {
            if (carta.getPalo() != cartasRepartidas.get(0).getPalo()) {
                return false;
            }
        }
        return !cartasRepartidas.isEmpty();
    }

    /**
     * Los tantos del envido (y los puntos de la flor), con las 3 cartas repartidas: la mejor pareja
     * del mismo palo suma sus valores más 20; si no hay pareja, vale la carta más alta.
     */
    public int getTantos() {
        int mejor = 0;
        for (int i = 0; i < cartasRepartidas.size(); i++) {
            Carta primera = cartasRepartidas.get(i);
            mejor = Math.max(mejor, primera.getValorEnvido());
            for (int j = i + 1; j < cartasRepartidas.size(); j++) {
                Carta segunda = cartasRepartidas.get(j);
                if (primera.getPalo() == segunda.getPalo()) {
                    int pareja = PUNTOS_DOS_DEL_MISMO_PALO + primera.getValorEnvido() + segunda.getValorEnvido();
                    mejor = Math.max(mejor, pareja);
                }
            }
        }
        return mejor;
    }

    /** Nombre del jugador. */
    public String getNombre() {
        return nombre;
    }

    /** Copia de las cartas en la mano (copia para que nadie modifique la lista desde afuera). */
    public ArrayList<Carta> getCartasEnMano() {
        return new ArrayList<>(cartasEnMano);
    }

    /** Copia de las 3 cartas repartidas (se usa para mostrar la flor al final de la ronda). */
    public ArrayList<Carta> getCartasRepartidas() {
        return new ArrayList<>(cartasRepartidas);
    }
}
