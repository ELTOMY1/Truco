package ar.edu.unlu.poo.truco.modelo;

/**
 * CLASE JuegoException: la única excepción del juego. Se lanza ante cualquier acción que las reglas
 * no permiten (no es tu turno, no tenés flor, etc.), con un mensaje en español para mostrarle al jugador.
 *
 * Hereda de RuntimeException (excepción NO chequeada), así no hace falta declararla con "throws"
 * en todos los métodos. Viaja por RMI hasta el Controlador, que la atrapa y le pide a la vista
 * que muestre el mensaje (vista.mostrarError).
 */
public class JuegoException extends RuntimeException {
    /** Versión de la clase: las excepciones también son Serializable (Throwable lo implementa). */
    private static final long serialVersionUID = 1L;

    /** Crea la excepción con el motivo que se le va a mostrar al jugador. */
    public JuegoException(String mensaje) {
        super(mensaje);
    }
}
