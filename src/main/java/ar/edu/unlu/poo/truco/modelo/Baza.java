package ar.edu.unlu.poo.truco.modelo;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * CLASE Baza: una vuelta de la ronda (en una ronda hay hasta 3 bazas). Guarda la carta que tiró cada
 * jugador (2 o 4), en el orden en que se tiraron, y quién la ganó.
 *
 * Guarda los NOMBRES de los jugadores y no los objetos Jugador, así puede viajar a las vistas por RMI
 * sin mandar las cartas en la mano de nadie. Quién gana la baza lo decide la Ronda (no la Baza),
 * porque para saber si es parda hay que conocer los equipos.
 *
 * Relación en el diagrama: Ronda tiene una lista de Bazas, y cada Baza tiene una lista de Cartas.
 */
public class Baza implements Serializable {
    /** Versión de la clase para la serialización. */
    private static final long serialVersionUID = 1L;

    /** Nombres de los jugadores en el orden en que tiraron (la posición coincide con la de cartas). */
    private final ArrayList<String> jugadores = new ArrayList<>();
    /** Cartas tiradas, en el mismo orden que la lista de jugadores. */
    private final ArrayList<Carta> cartas = new ArrayList<>();
    /** True cuando ya tiraron todos y se decidió el ganador. */
    private boolean completa;
    /** Nombre del jugador que ganó la baza, o null si fue parda o todavía no terminó. */
    private String ganador;

    /** Agrega la carta que tiró un jugador (lo llama la Ronda en jugarCarta). */
    void agregar(String jugador, Carta carta) {
        jugadores.add(jugador);
        cartas.add(carta);
    }

    /** Cierra la baza con el jugador que la ganó, o null si fue parda. */
    void cerrar(String ganadorDeLaBaza) {
        ganador = ganadorDeLaBaza;
        completa = true;
    }

    /** True si ya tiraron todos los jugadores en esta baza. */
    public boolean estaCompleta() {
        return completa;
    }

    /** True si la baza terminó empatada entre los dos equipos (parda). */
    public boolean esParda() {
        return completa && ganador == null;
    }

    /** Nombre del jugador que ganó, o null si es parda o falta tirar. */
    public String getGanador() {
        return ganador;
    }

    /** Nombre del primer jugador que tiró en esta baza (si es parda, vuelve a empezar él). */
    public String getJugadorPrimero() {
        return jugadores.get(0);
    }

    /** Los jugadores en el orden en que tiraron (devuelve una copia para no exponer la lista interna). */
    public ArrayList<String> getJugadores() {
        return new ArrayList<>(jugadores);
    }

    /** Cuántas cartas se tiraron hasta ahora en esta baza. */
    public int getCantidadCartas() {
        return cartas.size();
    }

    /** La carta que tiró ese jugador en esta baza, o null si todavía no tiró. */
    public Carta getCartaDe(String nombre) {
        int posicion = jugadores.indexOf(nombre);
        return posicion < 0 ? null : cartas.get(posicion);
    }
}
