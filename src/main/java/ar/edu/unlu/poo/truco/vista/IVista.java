package ar.edu.unlu.poo.truco.vista;

/**
 * INTERFAZ IVista: lo que el controlador le puede pedir a cualquier vista (gráfica o consola).
 * El Controlador solo conoce esta interfaz, así se puede cambiar de VistaGrafica a VistaConsola en
 * plena partida sin tocar el controlador (polimorfismo por interfaz).
 * Todos los métodos son abstractos (es una interfaz): cada vista los implementa a su manera.
 * Los avisos llegan desde el hilo de RMI, por eso cada vista los atiende dentro de Platform.runLater.
 */
public interface IVista {

    /** Muestra la ventana de la vista. */
    void mostrar();

    /** Cierra la ventana sin desconectar al jugador (se usa al cambiar de vista). */
    void cerrar();

    /** Cambió la lista de jugadores conectados. */
    void actualizarLobby();

    /** Empezó una partida (nueva o cargada). */
    void iniciarPartida();

    /** Cambió algo en la mesa: se tiró una carta, se cantó o se respondió. */
    void actualizarMesa();

    /** Terminó una ronda: hay que mostrar el resultado y la ronda nueva. */
    void mostrarFinDeRonda();

    /** Terminó la partida: hay que mostrar el ganador y volver al lobby. */
    void mostrarFinDePartida();

    /** La partida se guardó o se suspendió: se muestra el aviso y se vuelve al lobby. */
    void mostrarAviso(String texto);

    /** Una acción no se pudo hacer: se muestra el motivo. */
    void mostrarError(String texto);

    /** El servidor se apagó o se perdió la conexión: se muestra el motivo y se cierra el programa. */
    void cerrarAplicacion(String motivo);
}
