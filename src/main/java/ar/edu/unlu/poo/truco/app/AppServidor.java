package ar.edu.unlu.poo.truco.app;

import ar.edu.unlu.poo.truco.modelo.JuegoTruco;
import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.Util;
import ar.edu.unlu.rmimvc.servidor.Servidor;

import javax.swing.JOptionPane;
import java.rmi.RemoteException;
import java.util.ArrayList;

/**
 * CLASE AppServidor: arranca el servidor. Pide la IP y el puerto con diálogos, crea el modelo
 * (JuegoTruco), lo publica por RMI con el Servidor de la librería y espera en un mensaje con el
 * botón "Apagar servidor". Al apagar, le avisa al modelo para que guarde y avise a los clientes.
 */
public class AppServidor {
    /** Título de los diálogos. */
    private static final String TITULO = "Servidor de truco";
    /** Puerto que se propone por defecto. */
    private static final int PUERTO_POR_DEFECTO = 8888;

    /** Punto de entrada del servidor. */
    public static void main(String[] args) {
        String ip = elegirIp();
        if (ip == null) {
            return;
        }
        int puerto = pedirPuerto();
        if (puerto < 0) {
            return;
        }
        // Esta variable mantiene vivo al modelo: la librería no guarda ninguna referencia
        JuegoTruco modelo = new JuegoTruco();
        try {
            new Servidor(ip, puerto).iniciar(modelo);
        } catch (RemoteException | RMIMVCException e) {
            JOptionPane.showMessageDialog(null, "No se pudo iniciar el servidor: " + e.getMessage(),
                    TITULO, JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        esperarHastaApagar(ip, puerto);
        try {
            modelo.apagar();
        } catch (RemoteException e) {
            System.out.println("No se pudo avisar a los clientes: " + e.getMessage());
        }
        System.exit(0);
    }

    /** Muestra las IP de la PC para elegir una. Devuelve null si se cancela. */
    private static String elegirIp() {
        ArrayList<String> ips = Util.getIpDisponibles();
        String mensaje = "Elegí la IP del servidor.\n"
                + "Para jugar en una sola PC sirve cualquiera (la que empieza con 127 es esta misma PC).\n"
                + "Para jugar entre PCs elegí la IP de la placa de red (por ejemplo 192.168.x.x).";
        return (String) JOptionPane.showInputDialog(null, mensaje, TITULO, JOptionPane.QUESTION_MESSAGE,
                null, ips.toArray(), ips.get(0));
    }

    /** Pide el puerto hasta que sea un número. Devuelve -1 si se cancela. */
    private static int pedirPuerto() {
        String texto = String.valueOf(PUERTO_POR_DEFECTO);
        while (true) {
            texto = JOptionPane.showInputDialog(null, "Puerto del servidor:", texto);
            if (texto == null) {
                return -1;
            }
            try {
                return Integer.parseInt(texto.trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "El puerto tiene que ser un número.", TITULO,
                        JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    /** El programa se queda acá hasta que se cierra el mensaje. */
    private static void esperarHastaApagar(String ip, int puerto) {
        Object[] opciones = {"Apagar servidor"};
        JOptionPane.showOptionDialog(null,
                "Servidor iniciado en " + ip + ":" + puerto + ".\nCerrá este mensaje para apagarlo.",
                TITULO, JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opciones, opciones[0]);
    }
}
