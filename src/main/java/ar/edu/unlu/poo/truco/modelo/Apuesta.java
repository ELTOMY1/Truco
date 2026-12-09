package ar.edu.unlu.poo.truco.modelo;

import java.io.Serializable;

/**
 * CLASE ABSTRACTA Apuesta: representa cualquier canto que el rival tiene que responder con
 * "quiero" o "no quiero" (el Envido, la Flor y el Truco).
 *
 * Es abstracta porque "una apuesta" en general no existe en el juego: siempre es un envido, una flor
 * o un truco concreto. Acá se escribe UNA SOLA VEZ lo que tienen en común las tres (quién cantó, si se
 * está esperando respuesta y si fue querida), y cada subclase define lo que cambia (cuántos puntos vale,
 * cómo se llama el canto y si termina la ronda al no quererse).
 *
 * Gracias a esto la Ronda puede tratar a los tres cantos de la misma forma (polimorfismo): por ejemplo,
 * en responderNoQuiero() le pide a la Apuesta getPuntosNoQuerida() sin saber si es envido o truco.
 *
 * Implementa Serializable porque viaja por RMI a los clientes (getCantoPendiente) y porque se guarda
 * en el archivo junto con la Partida.
 */
public abstract class Apuesta implements Serializable {
    /** Número de versión de la clase para la serialización. */
    private static final long serialVersionUID = 1L;

    /** Nombre del jugador que hizo el último canto (o la última subida). */
    private String cantor;
    /** True mientras el canto no fue respondido (ni quiero ni no quiero). */
    private boolean esperandoRespuesta;
    /** True si el rival respondió "quiero". */
    private boolean querida;

    /**
     * Constructor protegido: solo lo pueden usar las subclases (no se puede hacer new Apuesta()).
     * Registra el primer canto.
     */
    protected Apuesta(String cantor) {
        cantar(cantor);
    }

    /**
     * Registra un canto nuevo (o una subida) que queda esperando respuesta.
     * Es final para que ninguna subclase cambie este comportamiento común.
     */
    protected final void cantar(String nuevoCantor) {
        cantor = nuevoCantor;
        esperandoRespuesta = true;
        querida = false;
    }

    /**
     * El rival respondió "quiero": deja de esperar respuesta y queda querida.
     * No es abstracto porque es igual para todos; el Truco lo sobrescribe para además
     * recordar quién tiene el quiero.
     */
    void aceptar(String quienAcepta) {
        esperandoRespuesta = false;
        querida = true;
    }

    /** El rival respondió "no quiero": deja de esperar respuesta (y no queda querida). */
    void rechazar() {
        esperandoRespuesta = false;
    }

    /**
     * MÉTODO ABSTRACTO: nombre del último canto, por ejemplo "real envido" o "retruco".
     * Cada subclase lo sabe a su manera (Envido mira su cadena, Truco mira su nivel).
     */
    public abstract String getNombre();

    /** MÉTODO ABSTRACTO: cuántos puntos vale la apuesta si se quiere. Cada canto calcula distinto. */
    public abstract int getPuntosQuerida();

    /** MÉTODO ABSTRACTO: cuántos puntos se lleva el que cantó si el rival no quiere. */
    public abstract int getPuntosNoQuerida();

    /**
     * MÉTODO ABSTRACTO: si es true, un "no quiero" termina la ronda (truco);
     * si es false, la ronda sigue (envido y flor).
     */
    public abstract boolean terminaLaRondaSiNoSeQuiere();

    /** Nombre del jugador que hizo el último canto. */
    public String getCantor() {
        return cantor;
    }

    /** True si el canto todavía no fue respondido. */
    public boolean isEsperandoRespuesta() {
        return esperandoRespuesta;
    }

    /** True si el canto fue aceptado con "quiero". */
    public boolean isQuerida() {
        return querida;
    }
}
