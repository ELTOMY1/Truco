package ar.edu.unlu.poo.truco.app;

import ar.edu.unlu.poo.truco.controlador.Controlador;
import ar.edu.unlu.poo.truco.vista.VistaGrafica;
import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.Util;
import ar.edu.unlu.rmimvc.cliente.Cliente;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.ServerSocket;
import java.rmi.RemoteException;
import java.util.ArrayList;

/**
 * CLASE AppCliente: arranca un cliente. Pide con diálogos la IP y los puertos, crea el Controlador y la
 * VistaGrafica, los conecta entre sí, se conecta al servidor (Cliente de la librería RMI), pide el
 * nombre y abre el lobby gráfico. El tipo de interfaz para jugar se elige después, en el lobby.
 *
 * Hereda de Application (JavaFX): JavaFX llama a start() cuando la aplicación arranca.
 * Es la clase que "arma" el MVC del lado del cliente.
 */
public class AppCliente extends Application {
    /** Título de los diálogos. */
    private static final String TITULO = "Truco: conexión";
    /** Puerto por defecto del servidor. */
    private static final int PUERTO_SERVIDOR = 8888;
    /** Primer puerto que se prueba para el cliente. */
    private static final int PRIMER_PUERTO_CLIENTE = 9999;

    /** Punto de arranque de JavaFX: pide los datos de conexión, arma el MVC y muestra el lobby. */
    @Override
    public void start(Stage ventanaPrincipal) {
        // Mientras se piden los datos no hay ninguna ventana abierta: sin esto JavaFX terminaría
        Platform.setImplicitExit(false);
        String ipCliente = elegir("Elegí la IP de esta PC.\n"
                + "Para jugar entre PCs usá la IP de la placa de red (por ejemplo 192.168.x.x).",
                Util.getIpDisponibles());
        int puertoCliente = pedirNumero("Puerto de este cliente:", buscarPuertoLibre());
        String ipServidor = pedirTexto("IP del servidor (la que eligió el servidor al iniciar):", ipCliente);
        int puertoServidor = pedirNumero("Puerto del servidor:", PUERTO_SERVIDOR);

        // La vista se crea antes de conectarse, así los avisos del servidor ya tienen dónde mostrarse
        Controlador controlador = new Controlador();
        VistaGrafica vista = new VistaGrafica(controlador);
        controlador.setVista(vista);
        try {
            new Cliente(ipCliente, puertoCliente, ipServidor, puertoServidor).iniciar(controlador);
        } catch (RemoteException | RMIMVCException e) {
            vista.cerrarAplicacion("No se pudo conectar al servidor en " + ipServidor + ":" + puertoServidor
                    + ". Revisá que esté iniciado y que la IP sea la correcta.");
            return;
        }
        pedirNombre(controlador);
        vista.mostrarLobby();
        Platform.setImplicitExit(true);
    }

    /** Pide el nombre hasta que el servidor lo acepte. Si se cancela, sale del programa. */
    private void pedirNombre(Controlador controlador) {
        boolean conectado = false;
        while (!conectado) {
            String nombre = pedirTexto("Tu nombre:", "");
            conectado = controlador.conectar(nombre.trim());
        }
    }

    /** Muestra un diálogo con una lista de opciones y devuelve la elegida. */
    private String elegir(String mensaje, ArrayList<String> opciones) {
        ChoiceDialog<String> dialogo = new ChoiceDialog<>(opciones.get(0), opciones);
        dialogo.setTitle(TITULO);
        dialogo.setHeaderText(mensaje);
        dialogo.showAndWait();
        return seguirSiHayRespuesta(dialogo.getResult());
    }

    /** Muestra un diálogo para escribir un texto y lo devuelve. */
    private String pedirTexto(String mensaje, String valorInicial) {
        TextInputDialog dialogo = new TextInputDialog(valorInicial);
        dialogo.setTitle(TITULO);
        dialogo.setHeaderText(mensaje);
        dialogo.showAndWait();
        return seguirSiHayRespuesta(dialogo.getResult());
    }

    /** Pide un número hasta que lo que se escriba lo sea. */
    private int pedirNumero(String mensaje, int valorInicial) {
        String texto = pedirTexto(mensaje, String.valueOf(valorInicial));
        while (true) {
            try {
                return Integer.parseInt(texto.trim());
            } catch (NumberFormatException e) {
                texto = pedirTexto("Tiene que ser un número. " + mensaje, texto);
            }
        }
    }

    /** Si el jugador cerró o canceló el diálogo, el programa termina. */
    private String seguirSiHayRespuesta(String respuesta) {
        if (respuesta == null) {
            Platform.exit();
            System.exit(0);
        }
        return respuesta;
    }

    /** El primer puerto libre desde 9999, así dos clientes en la misma PC no chocan. */
    private int buscarPuertoLibre() {
        for (int puerto = PRIMER_PUERTO_CLIENTE; puerto < PRIMER_PUERTO_CLIENTE + 100; puerto++) {
            try (ServerSocket prueba = new ServerSocket(puerto)) {
                return puerto;
            } catch (IOException e) {
                System.out.println("El puerto " + puerto + " está ocupado, pruebo el siguiente.");
            }
        }
        return PRIMER_PUERTO_CLIENTE;
    }
}
