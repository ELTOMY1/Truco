package ar.edu.unlu.poo.truco.modelo;

/**
 * ENUM Evento: lo que el modelo les avisa a los controladores en actualizar(), para que sepan qué pasó
 * (patrón Observer). El modelo (JuegoTruco) hace notificarObservadores(Evento.X) y cada Controlador,
 * según el evento, le pide a su vista que se redibuje de la forma que corresponda.
 * Los enum ya son Serializable por defecto, por eso pueden viajar por RMI.
 */
public enum Evento {
    /** Se conectó o desconectó alguien del lobby. */
    JUGADORES_ACTUALIZADOS,
    /** Empezó una partida (nueva o cargada). */
    PARTIDA_INICIADA,
    /** Se tiró una carta o se respondió algo y no hay canto pendiente. */
    MESA_ACTUALIZADA,
    /** Hay un canto esperando respuesta. */
    CANTO,
    /** Terminó una ronda y ya empezó la siguiente. */
    RONDA_TERMINADA,
    /** Un equipo llegó a los puntos para ganar. */
    PARTIDA_TERMINADA,
    /** Un jugador guardó la partida. */
    PARTIDA_GUARDADA,
    /** Un jugador se desconectó en medio de la partida (se guardó sola). */
    PARTIDA_SUSPENDIDA,
    /** Se apagó el servidor. */
    SERVIDOR_APAGADO
}
