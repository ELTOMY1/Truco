package ar.edu.unlu.poo.truco.app;

import javafx.application.Application;

/**
 * CLASE Launcher: punto de entrada del cliente. Hace falta porque, sin module-info, Java no deja
 * arrancar directamente una clase que extiende Application. Solo lanza AppCliente.
 */
public class Launcher {

    /** Lanza la aplicación JavaFX AppCliente. */
    public static void main(String[] args) {
        Application.launch(AppCliente.class, args);
    }
}
