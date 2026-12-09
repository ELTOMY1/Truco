package ar.edu.unlu.poo.truco.persistencia;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * CLASE Ranking: el ranking de jugadores: partidas ganadas por cada nombre y puntos hechos para desempatar.
 * Se guarda entero en datos/ranking.dat cada vez que termina una partida (por eso es Serializable).
 *
 * Relaciones en el diagrama: JuegoTruco tiene un Ranking; Ranking usa el Serializador (dependencia).
 */
public class Ranking implements Serializable {
    /** Versión de la clase para la serialización. */
    private static final long serialVersionUID = 1L;
    /** Ruta del archivo del ranking. */
    private static final String ARCHIVO = "datos/ranking.dat";
    /** Cuántos jugadores se muestran. */
    private static final int CANTIDAD_TOP = 5;

    /** Nombre del jugador -> cantidad de partidas ganadas. */
    private final HashMap<String, Integer> ganadas = new HashMap<>();
    /** Nombre del jugador -> puntos acumulados (para desempatar). */
    private final HashMap<String, Integer> puntos = new HashMap<>();

    /** Método de clase (static): lee el ranking del archivo, o empieza uno vacío si no hay archivo. */
    public static Ranking cargar() {
        Object leido = new Serializador(ARCHIVO).readFirstObject();
        if (leido == null) {
            return new Ranking();
        }
        return (Ranking) leido;
    }

    /** Suma una partida jugada por ese jugador (ganada o no) con los puntos que hizo, y guarda. */
    public void registrar(String nombre, int puntosHechos, boolean gano) {
        ganadas.put(nombre, ganadas.getOrDefault(nombre, 0) + (gano ? 1 : 0));
        puntos.put(nombre, puntos.getOrDefault(nombre, 0) + puntosHechos);
        new Serializador(ARCHIVO).writeOneObject(this);
    }

    /** Las 5 primeras líneas del ranking, listas para mostrar. */
    public ArrayList<String> getTop5() {
        ArrayList<String> nombres = new ArrayList<>(ganadas.keySet());
        nombres.sort((uno, otro) -> compararJugadores(uno, otro));
        ArrayList<String> lineas = new ArrayList<>();
        for (int i = 0; i < nombres.size() && i < CANTIDAD_TOP; i++) {
            String nombre = nombres.get(i);
            int cantidad = ganadas.get(nombre);
            lineas.add((i + 1) + ". " + nombre + ": " + cantidad + (cantidad == 1 ? " ganada, " : " ganadas, ")
                    + puntos.get(nombre) + " puntos");
        }
        return lineas;
    }

    /** Primero el que ganó más partidas; si empatan, el que hizo más puntos. */
    private int compararJugadores(String uno, String otro) {
        int porGanadas = ganadas.get(otro) - ganadas.get(uno);
        if (porGanadas != 0) {
            return porGanadas;
        }
        return puntos.get(otro) - puntos.get(uno);
    }
}
