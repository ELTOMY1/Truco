package ar.edu.unlu.poo.truco.persistencia;

import ar.edu.unlu.poo.truco.modelo.Equipo;
import ar.edu.unlu.poo.truco.modelo.Partida;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

/**
 * CLASE PartidasGuardadas: la lista de partidas guardadas para seguirlas después, en datos/partidas.dat.
 * Cada jugador ve solo las partidas en las que participó, numeradas desde 1.
 *
 * Se guarda la lista ENTERA como un solo objeto (por eso es Serializable): al serializarla, Java
 * guarda también cada Partida con todo lo que contiene (jugadores, equipos, ronda, cartas...).
 *
 * Relaciones en el diagrama: tiene una lista de Partidas y usa el Serializador (dependencia).
 */
public class PartidasGuardadas implements Serializable {
    /** Versión de la clase para la serialización. */
    private static final long serialVersionUID = 1L;
    /** Ruta del archivo donde se guardan las partidas. */
    private static final String ARCHIVO = "datos/partidas.dat";

    /** Las partidas guardadas. */
    private final ArrayList<Partida> partidas = new ArrayList<>();

    /** Método de clase (static): lee las partidas del archivo, o empieza una lista vacía si no hay archivo. */
    public static PartidasGuardadas cargar() {
        Object leido = new Serializador(ARCHIVO).readFirstObject();
        if (leido == null) {
            return new PartidasGuardadas();
        }
        return (PartidasGuardadas) leido;
    }

    /** Guarda la partida. Si ya estaba en la lista (porque se había cargado), no se duplica. */
    public void guardar(Partida partida) {
        if (!partidas.contains(partida)) {
            partidas.add(partida);
        }
        escribir();
    }

    /** Saca la partida de la lista, si estaba (por ejemplo, una partida cargada que terminó). */
    public void borrar(Partida partida) {
        if (partidas.remove(partida)) {
            escribir();
        }
    }

    /** Las partidas en las que participó el jugador, en el orden en que se muestran. */
    public ArrayList<Partida> getPartidasDe(String nombre) {
        ArrayList<Partida> delJugador = new ArrayList<>();
        for (Partida partida : partidas) {
            if (partida.participa(nombre)) {
                delJugador.add(partida);
            }
        }
        return delJugador;
    }

    /** Una línea por partida del jugador: número, equipos con sus puntos, objetivo, flor y fecha. */
    public ArrayList<String> getDescripcionesDe(String nombre) {
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        ArrayList<String> lineas = new ArrayList<>();
        ArrayList<Partida> delJugador = getPartidasDe(nombre);
        for (int i = 0; i < delJugador.size(); i++) {
            Partida partida = delJugador.get(i);
            ArrayList<Equipo> equipos = partida.getEquipos();
            lineas.add((i + 1) + ". " + describirPuntos(equipos.get(0)) + " vs " + describirPuntos(equipos.get(1))
                    + " (a " + partida.getPuntosParaGanar() + (partida.isConFlor() ? ", con flor" : ", sin flor")
                    + "), " + formato.format(partida.getFecha()));
        }
        return lineas;
    }

    /** Texto "nombre del equipo + puntos". */
    private String describirPuntos(Equipo equipo) {
        return equipo.getNombre() + " " + equipo.getPuntos();
    }

    /** Escribe esta lista completa en el archivo. */
    private void escribir() {
        new Serializador(ARCHIVO).writeOneObject(this);
    }
}
