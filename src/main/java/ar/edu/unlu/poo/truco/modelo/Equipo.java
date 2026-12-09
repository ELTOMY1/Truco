package ar.edu.unlu.poo.truco.modelo;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * CLASE Equipo: un equipo de la partida, con sus jugadores (uno en el 1 contra 1, dos en el
 * 2 contra 2) y los puntos que lleva. Los puntos son del equipo, no de cada jugador: así el
 * mismo código sirve para 1 contra 1 y para 2 contra 2.
 *
 * Relación en el diagrama: Partida tiene 2 Equipos; cada Equipo agrupa Jugadores (agregación:
 * los jugadores los crea la Partida y el equipo solo los referencia).
 */
public class Equipo implements Serializable {
    /** Versión de la clase para la serialización. */
    private static final long serialVersionUID = 1L;

    /** Los jugadores del equipo (1 o 2). Son los mismos objetos que están en la Partida. */
    private final ArrayList<Jugador> jugadores = new ArrayList<>();
    /** Puntos que lleva el equipo en la partida. */
    private int puntos;

    /** Suma un jugador al equipo (lo llama la Partida al armar los equipos). */
    void agregar(Jugador jugador) {
        jugadores.add(jugador);
    }

    /** Suma puntos al equipo (lo llama la Partida, que controla no pasarse del objetivo). */
    void sumarPuntos(int cantidad) {
        puntos += cantidad;
    }

    /** True si ese jugador pertenece a este equipo. */
    public boolean tieneA(Jugador jugador) {
        return jugadores.contains(jugador);
    }

    /** Los puntos que lleva el equipo. */
    public int getPuntos() {
        return puntos;
    }

    /** Los nombres de los jugadores del equipo (para mandar a las vistas sin mandar los Jugador). */
    public ArrayList<String> getNombresJugadores() {
        ArrayList<String> nombres = new ArrayList<>();
        for (Jugador jugador : jugadores) {
            nombres.add(jugador.getNombre());
        }
        return nombres;
    }

    /** Los nombres de sus jugadores, por ejemplo "Ana" o "Ana y Carla". */
    public String getNombre() {
        return String.join(" y ", getNombresJugadores());
    }
}
