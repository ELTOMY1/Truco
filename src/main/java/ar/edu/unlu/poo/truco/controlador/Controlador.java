package ar.edu.unlu.poo.truco.controlador;

import ar.edu.unlu.poo.truco.modelo.Apuesta;
import ar.edu.unlu.poo.truco.modelo.Baza;
import ar.edu.unlu.poo.truco.modelo.Carta;
import ar.edu.unlu.poo.truco.modelo.Evento;
import ar.edu.unlu.poo.truco.modelo.IModelo;
import ar.edu.unlu.poo.truco.modelo.JuegoException;
import ar.edu.unlu.poo.truco.modelo.NivelTruco;
import ar.edu.unlu.poo.truco.modelo.TipoEnvido;
import ar.edu.unlu.poo.truco.modelo.TipoFlor;
import ar.edu.unlu.poo.truco.vista.IVista;
import ar.edu.unlu.rmimvc.cliente.IControladorRemoto;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;

import java.rmi.RemoteException;
import java.util.ArrayList;

/**
 * CLASE Controlador: el controlador de UN jugador (hay uno por cliente). Es el intermediario del MVC:
 * - Vista -> Modelo: pasa las acciones de la vista al modelo remoto (agregando el nombre del jugador).
 * - Modelo -> Vista: cuando el modelo avisa un Evento (actualizar), le dice a la vista qué mostrar.
 * No tiene ninguna regla del juego.
 *
 * Implementa IControladorRemoto (librería de la cátedra): eso lo convierte en OBSERVADOR remoto del
 * modelo. La librería llama a setModeloRemoto() al conectarse y a actualizar() en cada aviso.
 *
 * Relaciones en el diagrama: conoce a IModelo y a IVista (asociaciones a INTERFACES, no a clases
 * concretas: así funciona igual con VistaGrafica o VistaConsola, y con el modelo remoto por RMI).
 */
public class Controlador implements IControladorRemoto {
    /** Mensaje que se muestra si se cae la conexión con el servidor. */
    private static final String CONEXION_PERDIDA = "Se perdió la conexión con el servidor.";

    /** El modelo remoto (en realidad un stub de RMI que habla con JuegoTruco en el servidor). */
    private IModelo modelo;
    /** La vista que está usando el jugador (gráfica o consola; se puede cambiar en la partida). */
    private IVista vista;
    /** El nombre del jugador de este cliente (null hasta que entra al lobby). */
    private String nombre;

    /** Asigna (o cambia) la vista con la que trabaja el controlador. */
    public void setVista(IVista vista) {
        this.vista = vista;
    }

    /** El nombre del jugador de este cliente. */
    public String getNombre() {
        return nombre;
    }

    /** Lo llama la librería RMI al conectarse: recibe el modelo remoto y lo guarda como IModelo. */
    @Override
    public <T extends IObservableRemoto> void setModeloRemoto(T modeloRemoto) throws RemoteException {
        this.modelo = (IModelo) modeloRemoto;
    }

    /** Patrón Observer: el modelo avisa qué pasó (un Evento) y la vista se encarga de mostrarlo. */
    @Override
    public void actualizar(IObservableRemoto modeloRemoto, Object evento) throws RemoteException {
        if (nombre == null) {
            return; // todavía no entró al lobby: los avisos no son para este cliente
        }
        if (evento == Evento.JUGADORES_ACTUALIZADOS) {
            vista.actualizarLobby();
        } else if (evento == Evento.PARTIDA_INICIADA) {
            vista.iniciarPartida();
        } else if (evento == Evento.MESA_ACTUALIZADA || evento == Evento.CANTO) {
            vista.actualizarMesa();
        } else if (evento == Evento.RONDA_TERMINADA) {
            vista.mostrarFinDeRonda();
        } else if (evento == Evento.PARTIDA_TERMINADA) {
            vista.mostrarFinDePartida();
        } else if (evento == Evento.PARTIDA_GUARDADA || evento == Evento.PARTIDA_SUSPENDIDA) {
            vista.mostrarAviso(modelo.getAviso());
        } else if (evento == Evento.SERVIDOR_APAGADO) {
            vista.cerrarAplicacion(modelo.getAviso());
        }
    }

    // ---------------------------------------------------------------- conexión

    /** Entra al lobby con ese nombre. Si no se puede, la vista muestra el motivo y devuelve false. */
    public boolean conectar(String nombreElegido) {
        try {
            modelo.conectarJugador(nombreElegido);
            nombre = nombreElegido;
            return true;
        } catch (JuegoException e) {
            vista.mostrarError(e.getMessage());
        } catch (RemoteException e) {
            conexionPerdida();
        }
        return false;
    }

    /** El jugador cerró la ventana: primero deja de escuchar al modelo y después se desconecta. */
    public void salir() {
        try {
            modelo.removerObservador(this);
            if (nombre != null) {
                modelo.desconectarJugador(nombre);
            }
        } catch (RemoteException e) {
            System.out.println("El servidor ya no responde: " + e.getMessage());
        }
    }

    /** Se cayó la conexión: le pide a la vista que muestre el motivo y cierre el programa. */
    public void conexionPerdida() {
        vista.cerrarAplicacion(CONEXION_PERDIDA);
    }

    // ---------------------------------------------------------------- acciones del jugador
    // Todas siguen el mismo esquema: llaman al modelo con el nombre del jugador; si el modelo lanza
    // JuegoException (jugada no permitida) la vista muestra el error; si falla la red, se cierra.

    /** Pide al modelo empezar una partida con las opciones elegidas en el lobby. */
    public void iniciarPartida(int puntosParaGanar, int jugadoresPorEquipo, boolean conFlor) {
        try {
            modelo.iniciarPartida(nombre, puntosParaGanar, jugadoresPorEquipo, conFlor);
        } catch (JuegoException e) {
            vista.mostrarError(e.getMessage());
        } catch (RemoteException e) {
            conexionPerdida();
        }
    }

    /** Pide al modelo seguir la partida guardada con ese número. */
    public void cargarPartida(int numero) {
        try {
            modelo.cargarPartida(nombre, numero);
        } catch (JuegoException e) {
            vista.mostrarError(e.getMessage());
        } catch (RemoteException e) {
            conexionPerdida();
        }
    }

    /** Tira una carta. */
    public void jugarCarta(Carta carta) {
        try {
            modelo.jugarCarta(nombre, carta);
        } catch (JuegoException e) {
            vista.mostrarError(e.getMessage());
        } catch (RemoteException e) {
            conexionPerdida();
        }
    }

    /** Canta (o sube) el envido. */
    public void cantarEnvido(TipoEnvido tipo) {
        try {
            modelo.cantarEnvido(nombre, tipo);
        } catch (JuegoException e) {
            vista.mostrarError(e.getMessage());
        } catch (RemoteException e) {
            conexionPerdida();
        }
    }

    /** Canta (o sube) la flor. */
    public void cantarFlor(TipoFlor tipo) {
        try {
            modelo.cantarFlor(nombre, tipo);
        } catch (JuegoException e) {
            vista.mostrarError(e.getMessage());
        } catch (RemoteException e) {
            conexionPerdida();
        }
    }

    /** Canta (o sube) el truco. */
    public void cantarTruco() {
        try {
            modelo.cantarTruco(nombre);
        } catch (JuegoException e) {
            vista.mostrarError(e.getMessage());
        } catch (RemoteException e) {
            conexionPerdida();
        }
    }

    /** Responde "quiero". */
    public void responderQuiero() {
        try {
            modelo.responderQuiero(nombre);
        } catch (JuegoException e) {
            vista.mostrarError(e.getMessage());
        } catch (RemoteException e) {
            conexionPerdida();
        }
    }

    /** Responde "no quiero". */
    public void responderNoQuiero() {
        try {
            modelo.responderNoQuiero(nombre);
        } catch (JuegoException e) {
            vista.mostrarError(e.getMessage());
        } catch (RemoteException e) {
            conexionPerdida();
        }
    }

    /** Se va al mazo. */
    public void irseAlMazo() {
        try {
            modelo.irseAlMazo(nombre);
        } catch (JuegoException e) {
            vista.mostrarError(e.getMessage());
        } catch (RemoteException e) {
            conexionPerdida();
        }
    }

    /** Guarda la partida para seguirla después. */
    public void guardarPartida() {
        try {
            modelo.guardarPartida(nombre);
        } catch (JuegoException e) {
            vista.mostrarError(e.getMessage());
        } catch (RemoteException e) {
            conexionPerdida();
        }
    }

    // ---------------------------------------------------------------- consultas para la vista
    // Si falla la conexión, la vista atrapa la RemoteException y llama a conexionPerdida().
    // La mayoría solo reenvía la pregunta al modelo agregando el nombre de este jugador.

    /** Nombres de los conectados al lobby. */
    public ArrayList<String> getJugadoresConectados() throws RemoteException {
        return modelo.getJugadoresConectados();
    }

    /** Descripciones de las partidas guardadas de este jugador. */
    public ArrayList<String> getPartidasGuardadas() throws RemoteException {
        return modelo.getPartidasGuardadas(nombre);
    }

    /** Las líneas del ranking. */
    public ArrayList<String> getRanking() throws RemoteException {
        return modelo.getRanking();
    }

    /** Los demás jugadores en el orden en que juegan después de mí (compañero y rivales). */
    public ArrayList<String> getOtrosJugadores() throws RemoteException {
        ArrayList<String> jugadores = modelo.getJugadores();
        ArrayList<String> otros = new ArrayList<>();
        int yo = jugadores.indexOf(nombre);
        for (int i = 1; i < jugadores.size(); i++) {
            otros.add(jugadores.get((yo + i) % jugadores.size()));
        }
        return otros;
    }

    /** True si ese jugador es de mi equipo. */
    public boolean esCompanero(String jugador) throws RemoteException {
        return modelo.getEquipo(nombre).contains(jugador);
    }

    /** Uno de los rivales (para mostrar los puntos del otro equipo). */
    public String getUnRival() throws RemoteException {
        return getOtrosJugadores().get(0);
    }

    /** Los nombres de un equipo, por ejemplo "Ana y Carla". */
    public String getNombreEquipo(String jugador) throws RemoteException {
        return String.join(" y ", modelo.getEquipo(jugador));
    }

    /** True si se juega con flor. */
    public boolean isConFlor() throws RemoteException {
        return modelo.isConFlor();
    }

    /** Puntos del equipo de ese jugador. */
    public int getPuntos(String jugador) throws RemoteException {
        return modelo.getPuntos(jugador);
    }

    /** True si el equipo de ese jugador está en buenas. */
    public boolean estaEnBuenas(String jugador) throws RemoteException {
        return modelo.estaEnBuenas(jugador);
    }

    /** A cuántos puntos se juega. */
    public int getPuntosParaGanar() throws RemoteException {
        return modelo.getPuntosParaGanar();
    }

    /** Mis cartas en la mano. */
    public ArrayList<Carta> getCartas() throws RemoteException {
        return modelo.getCartas(nombre);
    }

    /** Cuántas cartas tiene otro jugador (para dibujar los dorsos). */
    public int getCantidadCartas(String jugador) throws RemoteException {
        return modelo.getCantidadCartas(jugador);
    }

    /** Las bazas de la ronda actual. */
    public ArrayList<Baza> getBazas() throws RemoteException {
        return modelo.getBazas();
    }

    /** True si el jugador en turno soy yo. */
    public boolean esMiTurno() throws RemoteException {
        return nombre.equals(modelo.getJugadorEnTurno());
    }

    /** Nombre del jugador en turno. */
    public String getJugadorEnTurno() throws RemoteException {
        return modelo.getJugadorEnTurno();
    }

    /** Nombre del mano. */
    public String getMano() throws RemoteException {
        return modelo.getMano();
    }

    /** El canto pendiente, o null. */
    public Apuesta getCantoPendiente() throws RemoteException {
        return modelo.getCantoPendiente();
    }

    /** El próximo nivel de truco. */
    public NivelTruco getProximoNivelTruco() throws RemoteException {
        return modelo.getProximoNivelTruco();
    }

    /** Lo que vale la ronda. */
    public int getValorRonda() throws RemoteException {
        return modelo.getValorRonda();
    }

    /** El historial de la partida. */
    public ArrayList<String> getHistorial() throws RemoteException {
        return modelo.getHistorial();
    }

    /** El resultado de la última ronda. */
    public String getResultadoRonda() throws RemoteException {
        return modelo.getResultadoRonda();
    }

    /** El equipo ganador, o null. */
    public String getGanador() throws RemoteException {
        return modelo.getGanador();
    }

    /** True si puedo tirar carta. */
    public boolean puedeJugarCarta() throws RemoteException {
        return modelo.puedeJugarCarta(nombre);
    }

    /** True si puedo cantar ese envido. */
    public boolean puedeCantarEnvido(TipoEnvido tipo) throws RemoteException {
        return modelo.puedeCantarEnvido(nombre, tipo);
    }

    /** True si puedo cantar ese canto de flor. */
    public boolean puedeCantarFlor(TipoFlor tipo) throws RemoteException {
        return modelo.puedeCantarFlor(nombre, tipo);
    }

    /** True si puedo cantar o subir el truco. */
    public boolean puedeCantarTruco() throws RemoteException {
        return modelo.puedeCantarTruco(nombre);
    }

    /** True si puedo responder el canto pendiente. */
    public boolean puedeResponder() throws RemoteException {
        return modelo.puedeResponder(nombre);
    }

    /** True si puedo irme al mazo. */
    public boolean puedeIrseAlMazo() throws RemoteException {
        return modelo.puedeIrseAlMazo(nombre);
    }
}
