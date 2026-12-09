package ar.edu.unlu.poo.truco.modelo;

/**
 * ENUM FaseRonda: en qué momento está la ronda: jugando cartas, esperando la respuesta a un canto
 * o terminada. La calcula la Ronda (getFase) y la usa JuegoTruco para elegir qué Evento avisar.
 */
public enum FaseRonda {
    /** Se están tirando cartas, no hay canto pendiente. */
    JUGANDO,
    /** Se cantó flor y el otro equipo (que también tiene flor) tiene que responder. */
    RESPONDIENDO_FLOR,
    /** Se cantó envido y falta la respuesta. */
    RESPONDIENDO_ENVIDO,
    /** Se cantó truco (o retruco o vale cuatro) y falta la respuesta. */
    RESPONDIENDO_TRUCO,
    /** La ronda ya tiene ganador. */
    TERMINADA
}
