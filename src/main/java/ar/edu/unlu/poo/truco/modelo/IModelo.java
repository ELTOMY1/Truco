package ar.edu.unlu.poo.truco.modelo;

import ar.edu.unlu.rmimvc.observer.IObservableRemoto;

import java.rmi.RemoteException;
import java.util.ArrayList;

/**
 * INTERFAZ IModelo: la interfaz remota del juego, es decir, lo que los controladores le pueden pedir
 * al servidor por RMI. Es el "contrato" entre el Controlador (cliente) y JuegoTruco (servidor).
 *
 * - Extiende IObservableRemoto (de la librería de la cátedra), así el modelo puede agregar
 *   observadores (controladores) y avisarles con notificarObservadores().
 * - El Controlador solo conoce esta interfaz, nunca a JuegoTruco directamente: eso permite que el
 *   objeto real viva en otra PC (RMI) y desacopla el controlador de la implementación.
 * - Todos los métodos declaran RemoteException porque cada llamada viaja por la red y puede fallar.
 *
 * Cada acción recibe el nombre del jugador que la hace. Si la acción no está permitida,
 * lanza JuegoException con el motivo.
 */
public interface IModelo extends IObservableRemoto {

    // ---------------------------------------------------------------- lobby

    /** Anota al jugador en el lobby. Falla si el nombre está vacío o usado, si ya hay cuatro o si se está jugando. */
    void conectarJugador(String nombre) throws RemoteException;

    /** Saca al jugador. Si estaba jugando, guarda la partida y avisa que quedó suspendida. */
    void desconectarJugador(String nombre) throws RemoteException;

    /** Los nombres de los jugadores conectados. */
    ArrayList<String> getJugadoresConectados() throws RemoteException;

    /**
     * Empieza una partida nueva entre los conectados: a 30 o a 15 puntos, 1 contra 1 (2 conectados)
     * o 2 contra 2 (4 conectados), con o sin flor.
     */
    void iniciarPartida(String nombre, int puntosParaGanar, int jugadoresPorEquipo, boolean conFlor)
            throws RemoteException;

    /** Las partidas guardadas en las que participó el jugador, numeradas desde 1. */
    ArrayList<String> getPartidasGuardadas(String nombre) throws RemoteException;

    /** Sigue la partida guardada con ese número (de la lista del jugador). */
    void cargarPartida(String nombre, int numero) throws RemoteException;

    /** Las 5 primeras líneas del ranking. */
    ArrayList<String> getRanking() throws RemoteException;

    // ---------------------------------------------------------------- acciones

    /** Tira una carta de la mano del jugador. */
    void jugarCarta(String nombre, Carta carta) throws RemoteException;

    /** Canta envido, real envido o falta envido (o sube el envido que le cantaron). */
    void cantarEnvido(String nombre, TipoEnvido tipo) throws RemoteException;

    /** Canta flor, contraflor o contraflor al resto (solo si se juega con flor y el jugador tiene flor). */
    void cantarFlor(String nombre, TipoFlor tipo) throws RemoteException;

    /** Canta el nivel de truco que sigue: truco, retruco o vale cuatro. */
    void cantarTruco(String nombre) throws RemoteException;

    /** Acepta el canto pendiente. */
    void responderQuiero(String nombre) throws RemoteException;

    /** Rechaza el canto pendiente. */
    void responderNoQuiero(String nombre) throws RemoteException;

    /** Abandona la ronda: el rival se lleva lo que vale. */
    void irseAlMazo(String nombre) throws RemoteException;

    /** Guarda la partida para seguirla después y la termina para los dos. */
    void guardarPartida(String nombre) throws RemoteException;

    // ---------------------------------------------------------------- consultas

    /** Los nombres de los jugadores de la partida, en el orden en que están sentados. */
    ArrayList<String> getJugadores() throws RemoteException;

    /** Los nombres del equipo de ese jugador (él incluido). */
    ArrayList<String> getEquipo(String nombre) throws RemoteException;

    /** Los puntos que lleva el equipo del jugador. */
    int getPuntos(String nombre) throws RemoteException;

    /** True si la partida se juega con flor. */
    boolean isConFlor() throws RemoteException;

    /** True si el equipo del jugador ya está en buenas (llegó a la mitad de los puntos para ganar). */
    boolean estaEnBuenas(String nombre) throws RemoteException;

    /** Las cartas que el jugador tiene en la mano (solo hay que pedir las propias). */
    ArrayList<Carta> getCartas(String nombre) throws RemoteException;

    /** Cuántas cartas le quedan en la mano al jugador (para mostrar las del rival boca abajo). */
    int getCantidadCartas(String nombre) throws RemoteException;

    /** Las bazas de la ronda actual. */
    ArrayList<Baza> getBazas() throws RemoteException;

    /** Quién tiene que actuar: el que tira, o el que tiene que responder un canto. */
    String getJugadorEnTurno() throws RemoteException;

    /** El mano de la ronda actual. */
    String getMano() throws RemoteException;

    /** El canto que espera respuesta (con quién lo cantó), o null si no hay. */
    Apuesta getCantoPendiente() throws RemoteException;

    /** El canto de truco que se puede hacer ahora (truco, retruco o vale cuatro), o null. */
    NivelTruco getProximoNivelTruco() throws RemoteException;

    /** Cuántos puntos vale la ronda en este momento. */
    int getValorRonda() throws RemoteException;

    /** Todo lo que pasó en la partida, una línea por cosa. */
    ArrayList<String> getHistorial() throws RemoteException;

    /** 30 o 15. */
    int getPuntosParaGanar() throws RemoteException;

    /** Cómo terminó la última ronda, por ejemplo "Ana ganó la ronda. Ana suma 2 puntos." */
    String getResultadoRonda() throws RemoteException;

    /** El equipo ganador de la partida (por ejemplo "Ana y Carla"), o null si todavía no hay. */
    String getGanador() throws RemoteException;

    /** El último aviso del servidor (partida guardada, suspendida o servidor apagado). */
    String getAviso() throws RemoteException;

    /** True si el jugador puede tirar una carta ahora. */
    boolean puedeJugarCarta(String nombre) throws RemoteException;

    /** True si el jugador puede cantar ese tipo de envido ahora. */
    boolean puedeCantarEnvido(String nombre, TipoEnvido tipo) throws RemoteException;

    /** True si el jugador puede cantar ese canto de la flor ahora. */
    boolean puedeCantarFlor(String nombre, TipoFlor tipo) throws RemoteException;

    /** True si el jugador puede cantar truco (o subirlo) ahora. */
    boolean puedeCantarTruco(String nombre) throws RemoteException;

    /** True si el jugador puede responder un canto (cualquiera del equipo al que le cantaron). */
    boolean puedeResponder(String nombre) throws RemoteException;

    /** True si el jugador puede irse al mazo ahora. */
    boolean puedeIrseAlMazo(String nombre) throws RemoteException;
}
