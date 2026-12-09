package ar.edu.unlu.poo.truco.modelo;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * CLASE Ronda: un reparto de 3 cartas a cada jugador (2 o 4). Es la clase con MÁS reglas del juego:
 * lleva las bazas, el turno, el envido, la flor y el truco, no deja hacer nada que las reglas no
 * permitan (lanza JuegoException) y decide qué equipo gana la ronda (con las pardas).
 * Los puntos no los suma ella: se los pide sumar a la Partida.
 *
 * Relaciones en el diagrama:
 * - Conoce a su Partida (asociación bidireccional) para sumar puntos, anotar en el historial y
 *   saber los equipos.
 * - Tiene una lista ordenada de Jugadores (el orden de juego) y una lista de Bazas (composición:
 *   las Bazas las crea la Ronda).
 * - Tiene como mucho un Envido, una Flor y un Truco (las crea cuando alguien canta). Las trata a
 *   las tres como Apuesta cuando le conviene (polimorfismo en responderQuiero/responderNoQuiero).
 * - Usa Mazo solo en el constructor (dependencia) y FaseRonda para informar su estado.
 */
public class Ronda implements Serializable {
    /** Versión de la clase para la serialización. */
    private static final long serialVersionUID = 1L;
    /** Cada jugador recibe 3 cartas (también es la cantidad máxima de bazas). */
    private static final int CARTAS_POR_JUGADOR = 3;
    /** Con 2 bazas ganadas se gana la ronda. */
    private static final int BAZAS_PARA_GANAR = 2;
    /** Irse al mazo sin cantos y sin haber tirado vale 2 para el rival. */
    private static final int PUNTOS_MAZO_SIN_CANTOS = 2;

    /** La partida a la que pertenece esta ronda. */
    private final Partida partida;
    /** Los jugadores en el orden en que juegan: primero el mano, último el que reparte. */
    private final ArrayList<Jugador> orden;
    /** Las bazas jugadas (la última puede estar incompleta). */
    private final ArrayList<Baza> bazas = new ArrayList<>();
    /** Los jugadores que cantaron flor (la muestran al final de la ronda). */
    private final ArrayList<Jugador> cantaronFlor = new ArrayList<>();
    /** El jugador al que le toca tirar. */
    private Jugador turno;
    /** El envido de esta ronda, o null si no se cantó. */
    private Envido envido;
    /** La flor de esta ronda, o null si no se cantó. */
    private Flor flor;
    /** El truco de esta ronda, o null si no se cantó. */
    private Truco truco;
    /** El equipo que ganó la ronda, o null si sigue. */
    private Equipo ganador;
    /** Texto con cómo terminó la ronda. */
    private String resultado = "";

    /**
     * Crea la ronda: arranca el turno en el mano, crea un Mazo mezclado y reparte 3 cartas a cada uno.
     * Los jugadores llegan en el orden en que juegan: primero el mano, último el que reparte.
     */
    Ronda(Partida partida, ArrayList<Jugador> orden) {
        this.partida = partida;
        this.orden = orden;
        this.turno = orden.get(0);
        Mazo mazo = new Mazo();
        for (Jugador jugador : orden) {
            jugador.recibirCartas(mazo.repartir(CARTAS_POR_JUGADOR));
        }
    }

    // ---------------------------------------------------------------- acciones
    // Cada acción primero valida (si no se puede, lanza JuegoException) y después hace el cambio.

    /** Tira la carta en la baza abierta (o abre una nueva); si ya tiraron todos, cierra la baza. */
    void jugarCarta(Jugador jugador, Carta carta) {
        validar(errorJugarCarta(jugador, carta));
        jugador.tirarCarta(carta);
        partida.anotar(jugador.getNombre() + " tiró el " + carta + ".");
        Baza baza = getBazaAbierta();
        if (baza == null) {
            baza = new Baza();
            bazas.add(baza);
        }
        baza.agregar(jugador.getNombre(), carta);
        if (baza.getCantidadCartas() < orden.size()) {
            turno = siguienteDe(jugador);
        } else {
            terminarBaza(baza);
        }
    }

    /** Crea el Envido si es el primer canto, o lo sube si ya estaba cantado. */
    void cantarEnvido(Jugador jugador, TipoEnvido tipo) {
        validar(errorEnvido(jugador, tipo));
        if (envido == null) {
            envido = new Envido(jugador.getNombre(), tipo, partida.calcularValorFalta());
        } else {
            envido.subir(jugador.getNombre(), tipo);
        }
        partida.anotar(jugador.getNombre() + " cantó " + tipo.getNombre() + ".");
    }

    /** Canta flor, o la sube. Responder "flor" a una flor es lo mismo que querer (flor contra flor). */
    void cantarFlor(Jugador jugador, TipoFlor tipo) {
        validar(errorFlor(jugador, tipo));
        if (!cantaronFlor.contains(jugador)) {
            cantaronFlor.add(jugador);
        }
        partida.anotar(jugador.getNombre() + " cantó " + tipo.getNombre() + ".");
        if (flor == null) {
            empezarFlor(jugador);
        } else if (tipo == TipoFlor.FLOR) {
            responderQuiero(jugador);
        } else {
            flor.subir(jugador.getNombre(), tipo);
        }
    }

    /** Crea el Truco si es el primer canto, o lo sube al nivel siguiente. */
    void cantarTruco(Jugador jugador) {
        validar(errorTruco(jugador));
        if (truco == null) {
            truco = new Truco(jugador.getNombre());
        } else {
            truco.subir(jugador.getNombre());
        }
        partida.anotar(jugador.getNombre() + " cantó " + truco.getNombre() + ".");
    }

    /**
     * El quiero se resuelve igual para los tres cantos (se los trata como Apuesta: polimorfismo);
     * el envido y la flor queridos se juegan enseguida.
     */
    void responderQuiero(Jugador jugador) {
        validar(errorRespuesta(jugador));
        Apuesta canto = getCantoPendiente();
        canto.aceptar(jugador.getNombre());
        partida.anotar(jugador.getNombre() + ": quiero.");
        if (canto == envido) {
            resolverEnvido();
        } else if (canto == flor) {
            resolverFlor();
        }
    }

    /**
     * El equipo que cantó se lleva los puntos del canto no querido; si era truco, termina la ronda.
     * Acá se ve el polimorfismo: getPuntosNoQuerida() y terminaLaRondaSiNoSeQuiere() se ejecutan
     * con la versión de la subclase que corresponda (Envido, Flor o Truco).
     */
    void responderNoQuiero(Jugador jugador) {
        validar(errorRespuesta(jugador));
        Apuesta canto = getCantoPendiente();
        canto.rechazar();
        partida.anotar(jugador.getNombre() + ": no quiero.");
        Equipo equipoCantor = equipoDe(buscar(canto.getCantor()));
        String motivo = jugador.getNombre() + " no aceptó: " + canto.getNombre();
        if (canto.terminaLaRondaSiNoSeQuiere()) {
            terminar(equipoCantor, canto.getPuntosNoQuerida(), motivo);
        } else {
            cobrar(equipoCantor, canto.getPuntosNoQuerida(), motivo);
        }
    }

    /** Se va todo el equipo. Con un truco sin responder es lo mismo que "no quiero". */
    void irseAlMazo(Jugador jugador) {
        validar(errorMazo(jugador));
        if (estaEsperando(truco)) {
            responderNoQuiero(jugador);
            return;
        }
        boolean sinCantos = envido == null && flor == null && truco == null;
        int puntos = sinCantos && !jugador.yaTiroAlgunaCarta() ? PUNTOS_MAZO_SIN_CANTOS : getValorRonda();
        terminar(partida.getEquipoRival(equipoDe(jugador)), puntos, jugador.getNombre() + " se fue al mazo");
    }

    // ---------------------------------------------------------------- bazas, cantos y puntos

    /** Decide la baza, la anota y se fija si ya hay ganador de la ronda; si no, pasa el turno. */
    private void terminarBaza(Baza baza) {
        decidirBaza(baza);
        partida.anotar(baza.esParda() ? "La baza es parda." : "Gana la baza " + baza.getGanador() + ".");
        Equipo ganadorRonda = calcularGanadorRonda();
        if (ganadorRonda != null) {
            terminar(ganadorRonda, getValorRonda(), "La ronda es para " + ganadorRonda.getNombre());
        } else if (baza.esParda()) {
            turno = buscar(baza.getJugadorPrimero());
        } else {
            turno = buscar(baza.getGanador());
        }
    }

    /**
     * Gana la carta más alta. Si las más altas son de los dos equipos, es parda; si son de dos
     * compañeros, gana el que la tiró primero.
     */
    private void decidirBaza(Baza baza) {
        Jugador mejor = null;
        boolean parda = false;
        for (String nombre : baza.getJugadores()) {
            Jugador jugador = buscar(nombre);
            int valor = baza.getCartaDe(nombre).getValorTruco();
            if (mejor == null || valor > baza.getCartaDe(mejor.getNombre()).getValorTruco()) {
                mejor = jugador;
                parda = false;
            } else if (valor == baza.getCartaDe(mejor.getNombre()).getValorTruco()
                    && equipoDe(jugador) != equipoDe(mejor)) {
                parda = true;
            }
        }
        baza.cerrar(parda ? null : mejor.getNombre());
    }

    /** Aplica las reglas de las pardas. Devuelve null si la ronda todavía no está decidida. */
    private Equipo calcularGanadorRonda() {
        Equipo delMano = equipoDe(getMano());
        Equipo otro = partida.getEquipoRival(delMano);
        int delManoGanadas = contarBazasGanadas(delMano);
        int otroGanadas = contarBazasGanadas(otro);
        boolean hayParda = hayBazaParda();
        if (delManoGanadas >= BAZAS_PARA_GANAR || (hayParda && delManoGanadas > otroGanadas)) {
            return delMano;
        }
        if (otroGanadas >= BAZAS_PARA_GANAR || (hayParda && otroGanadas > delManoGanadas)) {
            return otro;
        }
        if (bazas.size() < CARTAS_POR_JUGADOR) {
            return null;
        }
        // Se jugaron las tres: gana el que ganó la primera que no fue parda, o el mano si fueron todas pardas
        for (Baza baza : bazas) {
            if (!baza.esParda()) {
                return equipoDe(buscar(baza.getGanador()));
            }
        }
        return delMano;
    }

    /** Cuántas bazas ganó ese equipo en esta ronda. */
    private int contarBazasGanadas(Equipo equipo) {
        int ganadas = 0;
        for (Baza baza : bazas) {
            if (baza.getGanador() != null && equipo.tieneA(buscar(baza.getGanador()))) {
                ganadas++;
            }
        }
        return ganadas;
    }

    /** True si alguna baza de la ronda fue parda. */
    private boolean hayBazaParda() {
        for (Baza baza : bazas) {
            if (baza.esParda()) {
                return true;
            }
        }
        return false;
    }

    /** Si el otro equipo no tiene flor, se cobra enseguida. Si tiene, le toca responder. La flor anula el envido. */
    private void empezarFlor(Jugador jugador) {
        if (estaEsperando(envido)) {
            envido.rechazar();
            partida.anotar("La flor anula el envido.");
        }
        flor = new Flor(jugador.getNombre(), partida.calcularValorFalta());
        if (!rivalTieneFlor(jugador)) {
            flor.rechazar();
            cobrar(equipoDe(jugador), TipoFlor.FLOR.getPuntos(), jugador.getNombre() + " tiene flor");
        }
    }

    /** True si algún jugador del equipo contrario tiene flor. */
    private boolean rivalTieneFlor(Jugador jugador) {
        for (Jugador otro : orden) {
            if (!equipoDe(jugador).tieneA(otro) && otro.tieneFlor()) {
                return true;
            }
        }
        return false;
    }

    /** Envido querido: gana el que tiene más tantos y su equipo cobra los puntos. */
    private void resolverEnvido() {
        Jugador mejor = buscarMejorEnTantos(false);
        String motivo = mejor.getNombre() + " gana el envido con " + mejor.getTantos();
        cobrar(equipoDe(mejor), envido.getPuntosQuerida(), motivo);
    }

    /** Flor contra flor: cada equipo se anota la suya. Con contraflor, gana la mejor flor. */
    private void resolverFlor() {
        if (flor.esSoloFlor()) {
            for (Equipo equipo : partida.getEquipos()) {
                cobrar(equipo, TipoFlor.FLOR.getPuntos(), "Flor contra flor");
            }
            return;
        }
        Jugador mejor = buscarMejorEnTantos(true);
        String motivo = mejor.getNombre() + " gana la flor con " + mejor.getTantos();
        cobrar(equipoDe(mejor), flor.getPuntosQuerida(), motivo);
    }

    /** El que tiene más tantos (si empatan, el más mano). Con soloConFlor, cuentan solo los que tienen flor. */
    private Jugador buscarMejorEnTantos(boolean soloConFlor) {
        Jugador mejor = null;
        for (Jugador jugador : orden) {
            boolean cuenta = !soloConFlor || jugador.tieneFlor();
            if (cuenta && (mejor == null || jugador.getTantos() > mejor.getTantos())) {
                mejor = jugador;
            }
        }
        return mejor;
    }

    /** Termina la ronda: cobra los puntos y los que cantaron flor la muestran. */
    private void terminar(Equipo ganadorRonda, int puntos, String motivo) {
        ganador = ganadorRonda;
        resultado = cobrar(ganadorRonda, puntos, motivo);
        for (Jugador jugador : cantaronFlor) {
            partida.anotar(jugador.getNombre() + " muestra su flor: " + describirCartas(jugador.getCartasRepartidas()) + ".");
        }
    }

    /** Le pide a la partida que sume los puntos y anota el motivo en el historial. */
    private String cobrar(Equipo equipo, int puntos, String motivo) {
        int sumados = partida.sumarPuntos(equipo, puntos);
        String texto = motivo + ". Puntos para " + equipo.getNombre() + ": " + sumados + ".";
        partida.anotar(texto);
        return texto;
    }

    /** Arma un texto con las cartas separadas por coma (para mostrar la flor). */
    private String describirCartas(ArrayList<Carta> cartas) {
        ArrayList<String> textos = new ArrayList<>();
        for (Carta carta : cartas) {
            textos.add(carta.toString());
        }
        return String.join(", ", textos);
    }

    /** Lo que vale la ronda ahora: 1 sin truco, o lo que vale el truco (querido o no). */
    public int getValorRonda() {
        if (truco == null) {
            return 1;
        }
        return truco.isQuerida() ? truco.getPuntosQuerida() : truco.getPuntosNoQuerida();
    }

    // ---------------------------------------------------------------- validaciones
    // Cada método devuelve el motivo por el que no se puede hacer la acción, o null si se puede.
    // Así la misma regla sirve para dos cosas: para lanzar la excepción (validar) y para que la
    // vista sepa qué botones habilitar (los métodos puede...).

    /** Si hay un error, lanza JuegoException con ese mensaje; si es null, no hace nada. */
    private void validar(String error) {
        if (error != null) {
            throw new JuegoException(error);
        }
    }

    /** Error si hay un canto sin responder o si no es el turno de ese jugador. */
    private String errorTurnoLibre(Jugador jugador) {
        if (getCantoPendiente() != null) {
            return "Hay un canto sin responder.";
        }
        if (jugador != turno) {
            return "No es tu turno: le toca a " + turno.getNombre() + ".";
        }
        return null;
    }

    /** Responde un canto cualquiera de los jugadores del otro equipo. */
    private String errorRespuesta(Jugador jugador) {
        Apuesta canto = getCantoPendiente();
        if (canto == null) {
            return "No hay ningún canto para responder.";
        }
        Equipo responde = partida.getEquipoRival(equipoDe(buscar(canto.getCantor())));
        if (!responde.tieneA(jugador)) {
            return "Le toca responder a " + responde.getNombre() + ".";
        }
        return null;
    }

    /** Error si no tiene la carta o si no es su turno libre. */
    private String errorJugarCarta(Jugador jugador, Carta carta) {
        if (!jugador.tieneCarta(carta)) {
            return "No tenés esa carta.";
        }
        return errorTurnoLibre(jugador);
    }

    /** Todas las reglas de cuándo se puede cantar (o subir) el envido. */
    private String errorEnvido(Jugador jugador, TipoEnvido tipo) {
        if (estaEsperando(envido)) {
            if (!envido.puedeSubir(tipo)) {
                return "No se puede cantar " + tipo.getNombre() + " después de " + envido.getNombre() + ".";
            }
            return errorRespuesta(jugador);
        }
        if (flor != null) {
            return "Con flor ya no se juega el envido.";
        }
        if (envido != null) {
            return "El envido ya se jugó en esta ronda.";
        }
        if (partida.isConFlor() && jugador.tieneFlor()) {
            return "Tenés flor: cantá flor en vez de envido.";
        }
        return errorPrimeraParte(jugador, "envido");
    }

    /** Todas las reglas de cuándo se puede cantar (o subir) la flor. */
    private String errorFlor(Jugador jugador, TipoFlor tipo) {
        if (!partida.isConFlor()) {
            return "Esta partida se juega sin flor.";
        }
        if (!jugador.tieneFlor()) {
            return "No tenés flor.";
        }
        if (estaEsperando(flor)) {
            boolean valeComoQuiero = tipo == TipoFlor.FLOR && flor.esSoloFlor();
            if (!valeComoQuiero && !flor.puedeSubir(tipo)) {
                return "No se puede cantar " + tipo.getNombre() + " después de " + flor.getNombre() + ".";
            }
            return errorRespuesta(jugador);
        }
        if (flor != null) {
            return "La flor ya se cantó en esta ronda.";
        }
        if (tipo != TipoFlor.FLOR) {
            return "Primero hay que cantar flor.";
        }
        if (envido != null && !estaEsperando(envido)) {
            return "El envido ya se jugó: la flor se canta antes.";
        }
        // Con un envido sin responder, la flor se puede cantar como respuesta y lo anula
        return estaEsperando(envido) ? errorRespuesta(jugador) : errorPrimeraParte(jugador, "flor");
    }

    /** El envido y la flor: antes de tirar tu primera carta, sin truco querido, en tu turno o respondiendo al truco. */
    private String errorPrimeraParte(Jugador jugador, String canto) {
        if (truco != null && truco.fueQuerido()) {
            return "Con el truco querido ya no se puede cantar " + canto + ".";
        }
        if (jugador.yaTiroAlgunaCarta()) {
            return "Hay que cantar " + canto + " antes de tirar tu primera carta.";
        }
        // "El envido está primero": se puede cantar como respuesta al truco
        return estaEsperando(truco) ? errorRespuesta(jugador) : errorTurnoLibre(jugador);
    }

    /** Todas las reglas de cuándo se puede cantar o subir el truco. */
    private String errorTruco(Jugador jugador) {
        if (estaEsperando(envido) || estaEsperando(flor)) {
            return "Primero hay que responder el " + getCantoPendiente().getNombre() + ".";
        }
        if (truco == null) {
            return errorTurnoLibre(jugador);
        }
        if (truco.getNivel().getSiguiente() == null) {
            return "Ya se cantó vale cuatro.";
        }
        if (estaEsperando(truco)) {
            return errorRespuesta(jugador);
        }
        if (!equipoDe(jugador).tieneA(buscar(truco.getTieneElQuiero()))) {
            return "Solo puede subir el truco el equipo que tiene el quiero.";
        }
        return errorTurnoLibre(jugador);
    }

    /** Reglas para irse al mazo. */
    private String errorMazo(Jugador jugador) {
        if (estaEsperando(envido) || estaEsperando(flor)) {
            return "Primero hay que responder el " + getCantoPendiente().getNombre() + ".";
        }
        return estaEsperando(truco) ? errorRespuesta(jugador) : errorTurnoLibre(jugador);
    }

    /** True si el jugador puede tirar una carta ahora. */
    public boolean puedeJugarCarta(Jugador jugador) {
        return errorTurnoLibre(jugador) == null;
    }

    /** True si el jugador puede cantar ese envido ahora. */
    public boolean puedeCantarEnvido(Jugador jugador, TipoEnvido tipo) {
        return errorEnvido(jugador, tipo) == null;
    }

    /** True si el jugador puede cantar ese canto de flor ahora. */
    public boolean puedeCantarFlor(Jugador jugador, TipoFlor tipo) {
        return errorFlor(jugador, tipo) == null;
    }

    /** True si el jugador puede cantar o subir el truco ahora. */
    public boolean puedeCantarTruco(Jugador jugador) {
        return errorTruco(jugador) == null;
    }

    /** True si el jugador puede responder el canto pendiente. */
    public boolean puedeResponder(Jugador jugador) {
        return errorRespuesta(jugador) == null;
    }

    /** True si el jugador puede irse al mazo ahora. */
    public boolean puedeIrseAlMazo(Jugador jugador) {
        return errorMazo(jugador) == null;
    }

    // ---------------------------------------------------------------- consultas

    /** True si la apuesta existe y está esperando respuesta (recibe Apuesta: sirve para los tres cantos). */
    private boolean estaEsperando(Apuesta apuesta) {
        return apuesta != null && apuesta.isEsperandoRespuesta();
    }

    /** La última baza si todavía no se completó, o null si hay que abrir una nueva. */
    private Baza getBazaAbierta() {
        if (bazas.isEmpty() || bazas.get(bazas.size() - 1).estaCompleta()) {
            return null;
        }
        return bazas.get(bazas.size() - 1);
    }

    /** Atajo para pedirle a la partida el equipo de un jugador. */
    private Equipo equipoDe(Jugador jugador) {
        return partida.getEquipoDe(jugador);
    }

    /** El jugador que juega después de ese (en ronda, vuelve al primero). */
    private Jugador siguienteDe(Jugador jugador) {
        return orden.get((orden.indexOf(jugador) + 1) % orden.size());
    }

    /** Busca un jugador de la ronda por su nombre, o null si no está. */
    private Jugador buscar(String nombre) {
        for (Jugador jugador : orden) {
            if (jugador.getNombre().equals(nombre)) {
                return jugador;
            }
        }
        return null;
    }

    /** El canto que espera respuesta (la flor y el envido primero), o null si no hay ninguno. */
    public Apuesta getCantoPendiente() {
        if (estaEsperando(flor)) {
            return flor;
        }
        if (estaEsperando(envido)) {
            return envido;
        }
        if (estaEsperando(truco)) {
            return truco;
        }
        return null;
    }

    /** Quién tiene que actuar: el que tira, o si hay un canto pendiente, el siguiente del que cantó. */
    public Jugador getJugadorEnTurno() {
        Apuesta canto = getCantoPendiente();
        if (canto == null) {
            return turno;
        }
        return siguienteDe(buscar(canto.getCantor()));
    }

    /** En qué momento está la ronda (lo usa JuegoTruco para elegir el Evento). */
    public FaseRonda getFase() {
        if (ganador != null) {
            return FaseRonda.TERMINADA;
        }
        if (estaEsperando(flor)) {
            return FaseRonda.RESPONDIENDO_FLOR;
        }
        if (estaEsperando(envido)) {
            return FaseRonda.RESPONDIENDO_ENVIDO;
        }
        if (estaEsperando(truco)) {
            return FaseRonda.RESPONDIENDO_TRUCO;
        }
        return FaseRonda.JUGANDO;
    }

    /** El próximo canto de truco (truco, retruco o vale cuatro), o null si ya no se puede subir. */
    public NivelTruco getProximoNivelTruco() {
        return truco == null ? NivelTruco.TRUCO : truco.getNivel().getSiguiente();
    }

    /** True si la ronda ya tiene un equipo ganador. */
    public boolean estaTerminada() {
        return ganador != null;
    }

    /** Copia de la lista de bazas. */
    public ArrayList<Baza> getBazas() {
        return new ArrayList<>(bazas);
    }

    /** El mano de la ronda (el primero del orden). */
    public Jugador getMano() {
        return orden.get(0);
    }

    /** Texto con cómo terminó la ronda. */
    public String getResultado() {
        return resultado;
    }
}
