package ar.edu.unlu.poo.truco.persistencia;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * CLASE Serializador: guarda un objeto en un archivo y lo vuelve a leer, como el Serializador de la cátedra.
 * Usa ObjectOutputStream / ObjectInputStream, que solo funcionan con objetos Serializable.
 * Si el archivo no existe o no se puede leer, devuelve null en vez de fallar.
 */
public class Serializador {
    /** Ruta del archivo con el que trabaja. */
    private final String nombreArchivo;

    /** Crea un serializador para ese archivo. */
    public Serializador(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    /** Escribe el objeto en el archivo (reemplaza lo que hubiera). Crea la carpeta si hace falta. */
    public boolean writeOneObject(Object objeto) {
        File archivo = new File(nombreArchivo);
        if (archivo.getParentFile() != null) {
            archivo.getParentFile().mkdirs();
        }
        try (ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(archivo))) {
            salida.writeObject(objeto);
            return true;
        } catch (IOException e) {
            System.out.println("No se pudo guardar " + nombreArchivo + ": " + e.getMessage());
            return false;
        }
    }

    /** Lee el objeto guardado, o devuelve null si no hay archivo o está dañado. */
    public Object readFirstObject() {
        File archivo = new File(nombreArchivo);
        if (!archivo.exists()) {
            return null;
        }
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(archivo))) {
            return entrada.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("No se pudo leer " + nombreArchivo + ", se empieza vacío.");
            return null;
        }
    }
}
