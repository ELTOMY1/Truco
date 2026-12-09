package ar.edu.unlu.poo.truco.modelo;

import ar.edu.unlu.poo.truco.persistencia.PartidasGuardadas;
import ar.edu.unlu.poo.truco.persistencia.Ranking;
import ar.edu.unlu.rmimvc.observer.ObservableRemoto;

import java.rmi.RemoteException;
import java.util.ArrayList;

/**
 * CLASE JuegoTruco: el modelo remoto que vive en el servidor. Es la "puerta de entrada" (fachada)
 * a todo el modelo: maneja el lobby de jugadores, la partida actual, las partidas guardadas y el ranking.
 *
 * - Hereda de ObservableRemoto (librería de la cátedra): eso le da agregarObservador() y
 *   notificarObservadores(), o sea, el patrón Observer funcionando por RMI.
 * - Implementa IModelo: es la clase concreta que cumple el contrato que usan los controladores.
 * - Después de cada cambio avisa a los controladores con un Evento.
 * - No tiene reglas del truco: las delega en Partida (y Partida en Ronda). Acá solo se valida el lobby.
 *
 * Relaciones en el diagrama: tiene una Partida (la actual), un Ranking y unas PartidasGuardadas
 * (asociaciones), y usa Evento para avisar.
 */
public class JuegoTruco extends ObservableRemoto implements IModelo {
    /** Máximo de jugadores en el lobby (2 contra 2). */
    private static final int MAXIMO_JUGADORES = 4;

    /** Nombres de los jugadores conectados al lobby, en orden de llegada. */
    private final ArrayList<String> conectados = new ArrayList<>();
    /** El ranking, leído del archivo al arrancar el servidor. */
    private final Ranking ranking = Ranking.cargar();
    /** Las partidas guardadas, leídas del archivo al arrancar el servidor. */
    private final PartidasGuardadas partidasGuardadas = PartidasGuardadas.cargar();
    /** La partida que se está jugando (o la última que terminó), o null si no hay. */
    private Partida partida;
    /** Número de la última ronda que se avisó, para saber cuándo avisar RONDA_TERMINADA. */
    private int ultimaRondaAvisada;
    /** Último texto de aviso (partida guardada, suspendida o servidor apagado). */
    private String aviso = "";

    // ---------------------------------------------------------------- lobby

    /** Valida el nombre y lo agrega al lobby; avisa JUGADORES_ACTUALIZADOS. */
    @Override
    public void conectarJugador(String nombre) throws RemoteException {
        if (nombre == null || nombre.isBlank()) {
            throw new JuegoException("Escribí un nombre.");
        }
        if (conectados.contains(nombre)) {
            throw new JuegoException("Ya hay un jugador que se llama " + nombre + ".");
        }
        if (conectados.size() == MAXIMO_JUGADORES) {
            throw new JuegoException("Ya hay cuatro jugadores conectados.");
        }
        if (hayPartidaEnCurso()) {
            throw new JuegoException("Hay una partida en curso: esperá a que termine.");
        }
        conectados.add(nombre);
        notificarObservadores(Evento.JUGADORES_ACTUALIZADOS);
    }

    /** Saca al jugador del lobby; si estaba jugando, guarda y suspende la partida. */
    @Override
    public void desconectarJugador(String nombre) throws RemoteException {
        conectados.remove(nombre);
        if (hayPartidaEnCurso() && partida.participa(nombre)) {
            suspender("Partida suspendida: " + nombre + " se desconectó. "
                    + "La partida se guardó para seguirla después.", Evento.PARTIDA_SUSPENDIDA);
        } else {
            notificarObservadores(Evento.JUGADORES_ACTUALIZADOS);
        }
    }

    /** Devuelve una copia de la lista de conectados. */
    @Override
    public ArrayList<String> getJugadoresConectados() throws RemoteException {
        return new ArrayList<>(conectados);
    }

    /** Valida las opciones elegidas y crea una Partida nueva con los conectados. */
    @Override
    public void iniciarPartida(String nombre, int puntosParaGanar, int jugadoresPorEquipo, boolean conFlor)
            throws RemoteException {
        validarQueSePuedeEmpezar(nombre);
        if (puntosParaGanar != 15 && puntosParaGanar != 30) {
            throw new JuegoException("La partida se juega a 15 o a 30 puntos.");
        }
        if (jugadoresPorEquipo != 1 && jugadoresPorEquipo != 2) {
            throw new JuegoException("Se juega 1 contra 1 o 2 contra 2.");
        }
        int necesarios = jugadoresPorEquipo * 2;
        if (conectados.size() != necesarios) {
            throw new JuegoException("Para jugar " + jugadoresPorEquipo + " contra " + jugadoresPorEquipo
                    + " tienen que estar conectados " + necesarios + " jugadores (hay " + conectados.size() + ").");
        }
        empezar(new Partida(new ArrayList<>(conectados), puntosParaGanar, conFlor));
    }

    /** Delega en PartidasGuardadas: las descripciones de las partidas del jugador. */
    @Override
    public ArrayList<String> getPartidasGuardadas(String nombre) throws RemoteException {
        return partidasGuardadas.getDescripcionesDe(nombre);
    }

    /** Retoma una partida guardada si están conectados exactamente sus jugadores. */
    @Override
    public void cargarPartida(String nombre, int numero) throws RemoteException {
        validarQueSePuedeEmpezar(nombre);
        ArrayList<Partida> delJugador = partidasGuardadas.getPartidasDe(nombre);
        if (numero < 1 || numero > delJugador.size()) {
            throw new JuegoException("No hay ninguna partida guardada con el número " + numero + ".");
        }
        Partida guardada = delJugador.get(numero - 1);
        for (String jugador : guardada.getNombresJugadores()) {
            if (!conectados.contains(jugador)) {
                throw new JuegoException("Para seguir esta partida falta que se conecte " + jugador + ".");
            }
        }
        if (conectados.size() != guardada.getNombresJugadores().size()) {
            throw new JuegoException("Para seguir esta partida tienen que estar conectados solo sus jugadores.");
        }
        empezar(guardada);
    }

    /** Delega en Ranking: los 5 mejores. */
    @Override
    public ArrayList<String> getRanking() throws RemoteException {
        return ranking.getTop5();
    }

    /** Lanza JuegoException si el que pide no está conectado o si ya hay una partida en curso. */
    private void validarQueSePuedeEmpezar(String nombre) {
        if (!conectados.contains(nombre)) {
            throw new JuegoException("No estás conectado.");
        }
        if (hayPartidaEnCurso()) {
            throw new JuegoException("Ya hay una partida en curso.");
        }
    }

    /** Pone la partida como actual y avisa PARTIDA_INICIADA a todos. */
    private void empezar(Partida nueva) throws RemoteException {
        partida = nueva;
        ultimaRondaAvisada = partida.getNumeroRonda();
        notificarObservadores(Evento.PARTIDA_INICIADA);
    }

    // ---------------------------------------------------------------- acciones
    // Todas siguen el mismo esquema: delegan la acción en la Partida y después avisan qué pasó.

    /** Delega en la Partida tirar la carta y avisa. */
    @Override
    public void jugarCarta(String nombre, Carta carta) throws RemoteException {
        getPartida().jugarCarta(nombre, carta);
        avisarJugada();
    }

    /** Delega en la Partida cantar envido y avisa. */
    @Override
    public void cantarEnvido(String nombre, TipoEnvido tipo) throws RemoteException {
        getPartida().cantarEnvido(nombre, tipo);
        avisarJugada();
    }

    /** Delega en la Partida cantar flor y avisa. */
    @Override
    public void cantarFlor(String nombre, TipoFlor tipo) throws RemoteException {
        getPartida().cantarFlor(nombre, tipo);
        avisarJugada();
    }

    /** Delega en la Partida cantar truco y avisa. */
    @Override
    public void cantarTruco(String nombre) throws RemoteException {
        getPartida().cantarTruco(nombre);
        avisarJugada();
    }

    /** Delega en la Partida responder "quiero" y avisa. */
    @Override
    public void responderQuiero(String nombre) throws RemoteException {
        getPartida().responderQuiero(nombre);
        avisarJugada();
    }

    /** Delega en la Partida responder "no quiero" y avisa. */
    @Override
    public void responderNoQuiero(String nombre) throws RemoteException {
        getPartida().responderNoQuiero(nombre);
        avisarJugada();
    }

    /** Delega en la Partida irse al mazo y avisa. */
    @Override
    public void irseAlMazo(String nombre) throws RemoteException {
        getPartida().irseAlMazo(nombre);
        avisarJugada();
    }

    /** Guarda la partida en el archivo y la termina para todos (evento PARTIDA_GUARDADA). */
    @Override
    public void guardarPartida(String nombre) throws RemoteException {
        if (!hayPartidaEnCurso() || !getPartida().participa(nombre)) {
            throw new JuegoException("No estás jugando ninguna partida.");
        }
        suspender(nombre + " guardó la partida. La pueden seguir desde \"Cargar partida\".",
                Evento.PARTIDA_GUARDADA);
    }

    /** Elige el evento según cómo quedó la partida después de una jugada. */
    private void avisarJugada() throws RemoteException {
        if (partida.getGanador() != null) {
            terminarPartida();
        } else if (partida.getNumeroRonda() != ultimaRondaAvisada) {
            ultimaRondaAvisada = partida.getNumeroRonda();
            notificarObservadores(Evento.RONDA_TERMINADA);
        } else if (partida.getRonda().getFase() != FaseRonda.JUGANDO) {
            notificarObservadores(Evento.CANTO);
        } else {
            notificarObservadores(Evento.MESA_ACTUALIZADA);
        }
    }

    /** Registra a todos en el ranking y, si era una partida cargada, la borra de las guardadas. */
    private void terminarPartida() throws RemoteException {
        for (String nombre : partida.getNombresJugadores()) {
            ranking.registrar(nombre, partida.getPuntos(nombre), partida.esGanador(nombre));
        }
        partidasGuardadas.borrar(partida);
        notificarObservadores(Evento.PARTIDA_TERMINADA);
    }

    /** Guarda la partida en curso, la termina y avisa con el evento indicado. */
    private void suspender(String textoAviso, Evento evento) throws RemoteException {
        partida.actualizarFecha();
        partidasGuardadas.guardar(partida);
        partida = null;
        aviso = textoAviso;
        notificarObservadores(evento);
    }

    /**
     * Lo llama la aplicación del servidor al apagarse (no es parte de IModelo):
     * guarda la partida en curso y avisa a los clientes.
     */
    public void apagar() throws RemoteException {
        String textoAviso = "El servidor se apagó.";
        if (hayPartidaEnCurso()) {
            suspender(textoAviso + " La partida se guardó para seguirla después.", Evento.SERVIDOR_APAGADO);
        } else {
            aviso = textoAviso;
            notificarObservadores(Evento.SERVIDOR_APAGADO);
        }
    }

    // ---------------------------------------------------------------- consultas
    // Casi todas delegan en la Partida o en su Ronda y devuelven datos simples (String, int, listas)
    // para que las vistas no reciban nunca los objetos Jugador (con las cartas de todos).

    /** True si hay una partida que todavía no tiene ganador. */
    private boolean hayPartidaEnCurso() {
        return partida != null && partida.getGanador() == null;
    }

    /** Devuelve la partida actual o lanza JuegoException si no hay ninguna. */
    private Partida getPartida() {
        if (partida == null) {
            throw new JuegoException("No hay ninguna partida.");
        }
        return partida;
    }

    /** Nombres de los jugadores de la partida en el orden en que están sentados. */
    @Override
    public ArrayList<String> getJugadores() throws RemoteException {
        return getPartida().getNombresJugadores();
    }

    /** Nombres de los jugadores del equipo de ese jugador. */
    @Override
    public ArrayList<String> getEquipo(String nombre) throws RemoteException {
        Partida actual = getPartida();
        return actual.getEquipoDe(actual.getJugador(nombre)).getNombresJugadores();
    }

    /** Puntos del equipo del jugador. */
    @Override
    public int getPuntos(String nombre) throws RemoteException {
        return getPartida().getPuntos(nombre);
    }

    /** True si se juega con flor. */
    @Override
    public boolean isConFlor() throws RemoteException {
        return getPartida().isConFlor();
    }

    /** True si el equipo del jugador está en buenas. */
    @Override
    public boolean estaEnBuenas(String nombre) throws RemoteException {
        return getPartida().estaEnBuenas(nombre);
    }

    /** Las cartas en la mano de ese jugador. */
    @Override
    public ArrayList<Carta> getCartas(String nombre) throws RemoteException {
        return getPartida().getJugador(nombre).getCartasEnMano();
    }

    /** Cuántas cartas tiene en la mano ese jugador (para dibujar los dorsos del rival). */
    @Override
    public int getCantidadCartas(String nombre) throws RemoteException {
        return getPartida().getJugador(nombre).getCartasEnMano().size();
    }

    /** Las bazas de la ronda actual. */
    @Override
    public ArrayList<Baza> getBazas() throws RemoteException {
        return getPartida().getRonda().getBazas();
    }

    /** Nombre de quien tiene que actuar ahora. */
    @Override
    public String getJugadorEnTurno() throws RemoteException {
        return getPartida().getRonda().getJugadorEnTurno().getNombre();
    }

    /** Nombre del mano de la ronda actual. */
    @Override
    public String getMano() throws RemoteException {
        return getPartida().getRonda().getMano().getNombre();
    }

    /** El canto pendiente (Envido, Flor o Truco, visto como Apuesta), o null. */
    @Override
    public Apuesta getCantoPendiente() throws RemoteException {
        return getPartida().getRonda().getCantoPendiente();
    }

    /** El próximo nivel de truco que se podría cantar. */
    @Override
    public NivelTruco getProximoNivelTruco() throws RemoteException {
        return getPartida().getRonda().getProximoNivelTruco();
    }

    /** Lo que vale la ronda en este momento. */
    @Override
    public int getValorRonda() throws RemoteException {
        return getPartida().getRonda().getValorRonda();
    }

    /** El historial de la partida. */
    @Override
    public ArrayList<String> getHistorial() throws RemoteException {
        return getPartida().getHistorial();
    }

    /** A cuántos puntos se juega. */
    @Override
    public int getPuntosParaGanar() throws RemoteException {
        return getPartida().getPuntosParaGanar();
    }

    /** Texto con el resultado de la última ronda. */
    @Override
    public String getResultadoRonda() throws RemoteException {
        return getPartida().getResultadoRonda();
    }

    /** Nombre del equipo ganador, o null. */
    @Override
    public String getGanador() throws RemoteException {
        return getPartida().getGanador();
    }

    /** El último aviso del servidor. */
    @Override
    public String getAviso() throws RemoteException {
        return aviso;
    }

    // Los "puede..." le preguntan a la Ronda si la acción está permitida (la vista habilita botones con esto).

    /** True si el jugador puede tirar una carta ahora. */
    @Override
    public boolean puedeJugarCarta(String nombre) throws RemoteException {
        return hayPartidaEnCurso() && partida.getRonda().puedeJugarCarta(partida.getJugador(nombre));
    }

    /** True si el jugador puede cantar ese envido ahora. */
    @Override
    public boolean puedeCantarEnvido(String nombre, TipoEnvido tipo) throws RemoteException {
        return hayPartidaEnCurso() && partida.getRonda().puedeCantarEnvido(partida.getJugador(nombre), tipo);
    }

    /** True si el jugador puede cantar ese canto de flor ahora. */
    @Override
    public boolean puedeCantarFlor(String nombre, TipoFlor tipo) throws RemoteException {
        return hayPartidaEnCurso() && partida.getRonda().puedeCantarFlor(partida.getJugador(nombre), tipo);
    }

    /** True si el jugador puede cantar o subir el truco ahora. */
    @Override
    public boolean puedeCantarTruco(String nombre) throws RemoteException {
        return hayPartidaEnCurso() && partida.getRonda().puedeCantarTruco(partida.getJugador(nombre));
    }

    /** True si el jugador puede responder el canto pendiente. */
    @Override
    public boolean puedeResponder(String nombre) throws RemoteException {
        return hayPartidaEnCurso() && partida.getRonda().puedeResponder(partida.getJugador(nombre));
    }

    /** True si el jugador puede irse al mazo ahora. */
    @Override
    public boolean puedeIrseAlMazo(String nombre) throws RemoteException {
        return hayPartidaEnCurso() && partida.getRonda().puedeIrseAlMazo(partida.getJugador(nombre));
    }
}
