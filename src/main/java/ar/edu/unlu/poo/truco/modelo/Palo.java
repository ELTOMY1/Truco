package ar.edu.unlu.poo.truco.modelo;

/**
 * ENUM Palo: los cuatro palos de la baraja española. Lo usa Carta.
 */
public enum Palo {
    ESPADA, BASTO, ORO, COPA;

    /** Nombre en minúscula, como se usa en los textos y en las imágenes. */
    public String getNombre() {
        return name().toLowerCase();
    }
}
