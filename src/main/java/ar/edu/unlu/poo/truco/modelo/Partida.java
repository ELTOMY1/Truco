package ar.edu.unlu.poo.truco.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.Random;

/**
 * CLASE Partida: la partida entera, de principio a fin. Tiene los jugadores (2 o 4) sentados en ronda,
 * los dos equipos con sus puntos, el objetivo (30 o 15), si se juega con flor, el repartidor, la ronda
 * actual, el historial y el equipo ganador.
 *
 * Responsabilidades: suma los puntos (sin pasarse), decide quién gana la partida, pasa el reparto al
 * siguiente y arranca sola cada ronda nueva. Las reglas de cada mano (bazas, cantos, turnos) NO están
 * acá: las delega en la Ronda.
 *
 * Es Serializable porque la Partida completa (con sus jugadores, equipos y ronda) se guarda en el
 * archivo para poder seguirla después.
 *
 * Relaciones en el diagrama:
 * - COMPOSICIÓN con Jugador y Equipo: la Partida los crea en su constructor y viven mientras vive ella.
 * - Asociación bidireccional con Ronda: la Partida tiene la ronda actual, y la Ronda conoce a su
 *   Partida para pedirle que sume puntos y anote en el historial.
 */
public class Partida implements Serializable {
    /** Versión de la clase para la serialización. */
    private static final long serialVersionUID = 1L;

    /** Los jugadores en el orden en que están sentados. */
    private final ArrayList<Jugador> jugadores = new ArrayList<>();
    /** Los dos equipos (posición 0 y 1). */
    private final ArrayList<Equipo> equipos = new ArrayList<>();
    /** A cuántos puntos se juega: 15 o 30. */
    private final int puntosParaGanar;
    /** True si se juega con flor. */
    private final boolean conFlor;
    /** Todo lo que pasó en la partida, una línea por cosa. */
    private final ArrayList<String> historial = new ArrayList<>();
    /** Posición (en jugadores) del que reparte en la ronda actual. */
    private int repartidor;
    /** La ronda que se está jugando. */
    private Ronda ronda;
    /** Número de la ronda actual (empieza en 1). */
    private int numeroRonda;
    /** Texto con cómo terminó la última ronda. */
    private String resultadoRonda = "";
    /** El equipo que ganó la partida, o null si todavía se juega. */
    private Equipo ganador;
    /** Fecha de creación o de la última vez que se guardó (se muestra en "Cargar partida"). */
    private Date fecha = new Date();

    /**
     * Crea la partida: arma los dos equipos, crea los jugadores, sortea el repartidor y arranca la
     * primera ronda. Se sientan en el orden de la lista y los equipos quedan salteados:
     * 1° y 3° contra 2° y 4°.
     */
    Partida(ArrayList<String> nombres, int puntosParaGanar, boolean conFlor) {
        this.puntosParaGanar = puntosParaGanar;
        this.conFlor = conFlor;
        equipos.add(new Equipo());
        equipos.add(new Equipo());
        for (int i = 0; i < nombres.size(); i++) {
            Jugador jugador = new Jugador(nombres.get(i));
            jugadores.add(jugador);
            equipos.get(i % equipos.size()).agregar(jugador);
        }
        repartidor = new Random().nextInt(jugadores.size());
        anotar("Partida a " + puntosParaGanar + " puntos, " + (conFlor ? "con" : "sin") + " flor: "
                + equipos.get(0).getNombre() + " contra " + equipos.get(1).getNombre() + ".");
        iniciarRonda();
    }

    /**
     * Crea una Ronda nueva con el orden de juego.
     * Juega primero el que está a la derecha del que reparte, y el que reparte juega último.
     */
    private void iniciarRonda() {
        numeroRonda++;
        ArrayList<Jugador> orden = new ArrayList<>();
        for (int i = 1; i <= jugadores.size(); i++) {
            orden.add(jugadores.get((repartidor + i) % jugadores.size()));
        }
        ronda = new Ronda(this, orden);
        anotar("Ronda " + numeroRonda + ": reparte " + jugadores.get(repartidor).getNombre()
                + " y es mano " + orden.get(0).getNombre() + ".");
    }

    // ---------------------------------------------------------------- acciones de los jugadores
    // Todas buscan al Jugador por su nombre, le pasan la acción a la Ronda y después llaman a
    // seguirJugando() para ver si terminó la ronda o la partida.

    /** Tirar una carta. */
    void jugarCarta(String nombre, Carta carta) {
        ronda.jugarCarta(getJugadorEnJuego(nombre), carta);
        seguirJugando();
    }

    /** Cantar (o subir) el envido. */
    void cantarEnvido(String nombre, TipoEnvido tipo) {
        ronda.cantarEnvido(getJugadorEnJuego(nombre), tipo);
        seguirJugando();
    }

    /** Cantar (o subir) la flor. */
    void cantarFlor(String nombre, TipoFlor tipo) {
        ronda.cantarFlor(getJugadorEnJuego(nombre), tipo);
        seguirJugando();
    }

    /** Cantar (o subir) el truco. */
    void cantarTruco(String nombre) {
        ronda.cantarTruco(getJugadorEnJuego(nombre));
        seguirJugando();
    }

    /** Responder "quiero" al canto pendiente. */
    void responderQuiero(String nombre) {
        ronda.responderQuiero(getJugadorEnJuego(nombre));
        seguirJugando();
    }

    /** Responder "no quiero" al canto pendiente. */
    void responderNoQuiero(String nombre) {
        ronda.responderNoQuiero(getJugadorEnJuego(nombre));
        seguirJugando();
    }

    /** Irse al mazo. */
    void irseAlMazo(String nombre) {
        ronda.irseAlMazo(getJugadorEnJuego(nombre));
        seguirJugando();
    }

    /** Después de cada acción: si un equipo ganó, se anota; si terminó la ronda, reparte el siguiente. */
    private void seguirJugando() {
        if (ronda.estaTerminada()) {
            resultadoRonda = ronda.getResultado();
        }
        if (ganador != null) {
            anotar("Partida ganada por " + ganador.getNombre() + " (" + puntosParaGanar + " puntos).");
        } else if (ronda.estaTerminada()) {
            repartidor = (repartidor + 1) % jugadores.size();
            iniciarRonda();
        }
    }

    // ---------------------------------------------------------------- puntos

    /** Suma los puntos sin pasarse del objetivo y devuelve cuántos sumó. Si llega, el equipo gana. */
    int sumarPuntos(Equipo equipo, int puntos) {
        if (ganador != null) {
            return 0;
        }
        int sumados = Math.min(puntos, puntosParaGanar - equipo.getPuntos());
        equipo.sumarPuntos(sumados);
        if (equipo.getPuntos() >= puntosParaGanar) {
            ganador = equipo;
        }
        return sumados;
    }

    /**
     * Lo que vale la falta envido (y la contraflor al resto): si los dos equipos están en malas,
     * alcanza para ganar la partida; si no, lo que le falta al que va ganando para llegar.
     */
    int calcularValorFalta() {
        int maximo = Math.max(equipos.get(0).getPuntos(), equipos.get(1).getPuntos());
        if (maximo < getPuntosDeBuenas()) {
            return puntosParaGanar;
        }
        return puntosParaGanar - maximo;
    }

    /** Desde cuántos puntos se está en buenas: la mitad del objetivo (15 a 30, 8 a 15). */
    public int getPuntosDeBuenas() {
        return (puntosParaGanar + 1) / 2;
    }

    /** True si el equipo de ese jugador ya está en buenas. */
    public boolean estaEnBuenas(String nombre) {
        return getPuntos(nombre) >= getPuntosDeBuenas();
    }

    /** Los puntos del equipo de ese jugador. */
    public int getPuntos(String nombre) {
        return getEquipoDe(getJugador(nombre)).getPuntos();
    }

    // ---------------------------------------------------------------- consultas

    /** Agrega una línea al historial (lo usa mucho la Ronda). */
    void anotar(String texto) {
        historial.add(texto);
    }

    /** Pone la fecha actual (se llama al guardar la partida). */
    void actualizarFecha() {
        fecha = new Date();
    }

    /** Busca al jugador, pero falla si la partida ya terminó (no se puede seguir jugando). */
    private Jugador getJugadorEnJuego(String nombre) {
        if (ganador != null) {
            throw new JuegoException("La partida ya terminó.");
        }
        return getJugador(nombre);
    }

    /** Busca un jugador por su nombre; lanza JuegoException si no juega en esta partida. */
    public Jugador getJugador(String nombre) {
        for (Jugador jugador : jugadores) {
            if (jugador.getNombre().equals(nombre)) {
                return jugador;
            }
        }
        throw new JuegoException(nombre + " no juega en esta partida.");
    }

    /** El equipo al que pertenece ese jugador. */
    public Equipo getEquipoDe(Jugador jugador) {
        return equipos.get(0).tieneA(jugador) ? equipos.get(0) : equipos.get(1);
    }

    /** El equipo contrario al que se pasa. */
    public Equipo getEquipoRival(Equipo equipo) {
        return equipo == equipos.get(0) ? equipos.get(1) : equipos.get(0);
    }

    /** Copia de la lista de los dos equipos. */
    public ArrayList<Equipo> getEquipos() {
        return new ArrayList<>(equipos);
    }

    /** True si ese nombre juega en esta partida. */
    public boolean participa(String nombre) {
        return getNombresJugadores().contains(nombre);
    }

    /** Si ese jugador es del equipo que ganó la partida. */
    public boolean esGanador(String nombre) {
        return ganador != null && ganador.tieneA(getJugador(nombre));
    }

    /** Los nombres en el orden en que están sentados. */
    public ArrayList<String> getNombresJugadores() {
        ArrayList<String> nombres = new ArrayList<>();
        for (Jugador jugador : jugadores) {
            nombres.add(jugador.getNombre());
        }
        return nombres;
    }

    /** La ronda actual. */
    public Ronda getRonda() {
        return ronda;
    }

    /** A cuántos puntos se juega. */
    public int getPuntosParaGanar() {
        return puntosParaGanar;
    }

    /** True si se juega con flor. */
    public boolean isConFlor() {
        return conFlor;
    }

    /** Número de la ronda actual. */
    public int getNumeroRonda() {
        return numeroRonda;
    }

    /** Copia del historial. */
    public ArrayList<String> getHistorial() {
        return new ArrayList<>(historial);
    }

    /** Texto con el resultado de la última ronda. */
    public String getResultadoRonda() {
        return resultadoRonda;
    }

    /** Los nombres del equipo ganador (por ejemplo "Ana y Carla"), o null si la partida sigue. */
    public String getGanador() {
        return ganador == null ? null : ganador.getNombre();
    }

    /** Fecha de creación o del último guardado. */
    public Date getFecha() {
        return fecha;
    }
}
