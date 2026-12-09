package ar.edu.unlu.poo.truco.vista;

import ar.edu.unlu.poo.truco.controlador.Controlador;
import ar.edu.unlu.poo.truco.modelo.Baza;
import ar.edu.unlu.poo.truco.modelo.Carta;
import ar.edu.unlu.poo.truco.modelo.Apuesta;
import ar.edu.unlu.poo.truco.modelo.NivelTruco;
import ar.edu.unlu.poo.truco.modelo.TipoEnvido;
import ar.edu.unlu.poo.truco.modelo.TipoFlor;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.rmi.RemoteException;
import java.util.ArrayList;

/**
 * La interfaz de consola para jugar la partida: una ventana con un área de texto de solo lectura
 * y un campo donde se escriben los comandos. Las cartas se eligen por su posición (1, 2 o 3).
 *
 * Implementa IVista igual que VistaGrafica: el Controlador no nota la diferencia entre las dos.
 * Relaciones en el diagrama: conoce al Controlador y usa VistaGrafica (sus métodos static de ayuda
 * y para volver a la interfaz gráfica).
 */
public class VistaConsola implements IVista {
    /** Ancho de las líneas separadoras. */
    private static final int ANCHO = 66;
    /** Línea de "=" para encabezados. */
    private static final String LINEA = "=".repeat(ANCHO);
    /** Línea de "-" para separar secciones. */
    private static final String SEPARADOR = "-".repeat(ANCHO);
    /** Cuántas líneas nuevas del historial se muestran como máximo cada vez. */
    private static final int MAXIMO_NOVEDADES = 12;
    /** Mensaje para volver al lobby. */
    private static final String VOLVER = "Presioná Enter para volver al lobby.";
    /** Texto de ayuda con todos los comandos. */
    private static final String AYUDA = String.join("\n",
            "COMANDOS",
            "  j <pos>    tirar la carta de esa posición     ej: j 2",
            "  envido     cantar envido (o subir con envido)",
            "  real       cantar real envido",
            "  falta      cantar falta envido",
            "  flor       cantar flor (si se juega con flor y la tenés)",
            "  contraflor cantar contraflor",
            "  resto      cantar contraflor al resto",
            "  truco      cantar truco, o retruco o vale cuatro si te toca subir",
            "  quiero     aceptar el canto",
            "  noquiero   rechazar el canto",
            "  mazo       irse al mazo",
            "  guardar    guardar la partida para seguirla después",
            "  reglas     ver las reglas del truco",
            "  grafica    pasar a la interfaz gráfica",
            "  ayuda      ver esta lista");

    /** El controlador al que se le pasan los comandos. */
    private final Controlador controlador;
    /** La ventana de la consola. */
    private final Stage ventana = new Stage();
    /** Área de texto donde se escribe todo (solo lectura). */
    private final TextArea salida = new TextArea();
    /** Campo donde el jugador escribe los comandos. */
    private final TextField entrada = new TextField();
    /** Cuántas líneas del historial ya se mostraron (para mostrar solo las nuevas). */
    private int historialMostrado;
    /** True si el próximo Enter tiene que volver al lobby (terminó o se guardó la partida). */
    private boolean volverConEnter;

    /** Arma la ventana de consola; cada Enter en el campo de texto procesa un comando. */
    public VistaConsola(Controlador controlador) {
        this.controlador = controlador;
        Font letra = Font.font("Monospaced", 15);
        salida.setEditable(false);
        salida.setFont(letra);
        entrada.setFont(letra);
        entrada.setOnAction(evento -> procesar(entrada.getText()));
        Label prompt = new Label(">");
        prompt.setFont(letra);
        prompt.setTextFill(VistaGrafica.COLOR_TEXTO);
        HBox.setHgrow(entrada, Priority.ALWAYS);
        HBox filaEntrada = new HBox(8, prompt, entrada);
        filaEntrada.setPadding(new Insets(8, 0, 0, 0));
        BorderPane raiz = new BorderPane(salida, null, null, filaEntrada, null);
        raiz.setPadding(new Insets(10));
        raiz.setBackground(VistaGrafica.crearFondo());
        ventana.setScene(new Scene(raiz, 900, 700));
        ventana.setTitle("Truco (consola): " + controlador.getNombre());
        ventana.setOnCloseRequest(evento -> VistaGrafica.salirDelJuego(controlador));
    }

    // ---------------------------------------------------------------- comandos

    /** Interpreta el comando escrito y llama al método del controlador que corresponde. */
    private void procesar(String texto) {
        entrada.clear();
        if (volverConEnter) {
            volverAlLobby();
            return;
        }
        String[] partes = texto.trim().toLowerCase().split("\\s+");
        String comando = partes[0];
        if (comando.isEmpty()) {
            return;
        }
        escribir("> " + texto.trim());
        if (comando.equals("j")) {
            jugarCarta(partes);
        } else if (comando.equals("envido")) {
            controlador.cantarEnvido(TipoEnvido.ENVIDO);
        } else if (comando.equals("real")) {
            controlador.cantarEnvido(TipoEnvido.REAL_ENVIDO);
        } else if (comando.equals("falta")) {
            controlador.cantarEnvido(TipoEnvido.FALTA_ENVIDO);
        } else if (comando.equals("flor")) {
            controlador.cantarFlor(TipoFlor.FLOR);
        } else if (comando.equals("contraflor")) {
            controlador.cantarFlor(TipoFlor.CONTRAFLOR);
        } else if (comando.equals("resto")) {
            controlador.cantarFlor(TipoFlor.CONTRAFLOR_AL_RESTO);
        } else if (comando.equals("truco")) {
            controlador.cantarTruco();
        } else if (comando.equals("quiero")) {
            controlador.responderQuiero();
        } else if (comando.equals("noquiero")) {
            controlador.responderNoQuiero();
        } else if (comando.equals("mazo")) {
            controlador.irseAlMazo();
        } else if (comando.equals("guardar")) {
            controlador.guardarPartida();
        } else if (comando.equals("reglas")) {
            escribir(VistaGrafica.leerReglas());
        } else if (comando.equals("grafica") || comando.equals("gráfica")) {
            pasarAGrafica().mostrarMesa();
            cerrar();
        } else if (comando.equals("ayuda")) {
            escribir(AYUDA);
        } else {
            escribir("No conozco el comando \"" + comando + "\". Escribí ayuda para ver la lista.");
        }
    }

    /** Traduce la posición que escribió el jugador (1, 2 o 3) a la carta de su mano. */
    private void jugarCarta(String[] partes) {
        try {
            ArrayList<Carta> cartas = controlador.getCartas();
            int posicion = partes.length > 1 ? leerNumero(partes[1]) : 0;
            if (posicion < 1 || posicion > cartas.size()) {
                escribir("Elegí una carta del 1 al " + cartas.size() + ", por ejemplo: j 1");
                return;
            }
            controlador.jugarCarta(cartas.get(posicion - 1));
        } catch (RemoteException e) {
            controlador.conexionPerdida();
        }
    }

    /** Convierte el texto a número, o devuelve 0 si no es un número. */
    private int leerNumero(String texto) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Crea la vista gráfica y se la pasa al controlador; el que llama decide qué muestra. */
    private VistaGrafica pasarAGrafica() {
        VistaGrafica grafica = new VistaGrafica(controlador);
        controlador.setVista(grafica);
        return grafica;
    }

    /** Vuelve al lobby gráfico y cierra la consola. */
    private void volverAlLobby() {
        pasarAGrafica().mostrarLobby();
        cerrar();
    }

    // ---------------------------------------------------------------- dibujo

    /** Agrega una línea al área de texto. */
    private void escribir(String texto) {
        salida.appendText(texto + "\n");
    }

    /** Escribe las novedades y el estado completo de la mesa (tanteador, bazas, cartas y turno). */
    private void dibujarMesa() {
        try {
            imprimirNovedades();
            ArrayList<String> otros = controlador.getOtrosJugadores();
            boolean enEquipo = otros.size() > 1;
            escribir(LINEA + "\n"
                    + describirTanteador(enEquipo) + SEPARADOR + "\n"
                    + describirBazas() + describirCartas(otros) + SEPARADOR + "\n"
                    + describirTurno(enEquipo) + LINEA);
        } catch (RemoteException e) {
            controlador.conexionPerdida();
        }
    }

    /** Escribe lo que pasó desde la última vez (las últimas líneas del historial). */
    private void imprimirNovedades() throws RemoteException {
        ArrayList<String> historial = controlador.getHistorial();
        int desde = Math.max(historialMostrado, historial.size() - MAXIMO_NOVEDADES);
        for (int i = desde; i < historial.size(); i++) {
            escribir("  * " + historial.get(i));
        }
        historialMostrado = historial.size();
    }

    /** Texto del tanteador: objetivo, flor, puntos de cada equipo, el mano y lo que vale la ronda. */
    private String describirTanteador(boolean enEquipo) throws RemoteException {
        String yo = controlador.getNombre();
        String rival = controlador.getUnRival();
        String nosotros = controlador.getNombreEquipo(yo) + (enEquipo ? " (tu equipo)" : " (vos)");
        return " TANTEADOR (a " + controlador.getPuntosParaGanar() + " puntos, "
                + (controlador.isConFlor() ? "con" : "sin") + " flor)\n"
                + describirPuntos(yo, nosotros) + describirPuntos(rival, controlador.getNombreEquipo(rival))
                + " Es mano " + controlador.getMano() + ". La ronda vale " + controlador.getValorRonda() + ".\n";
    }

    /** Una línea del tanteador con formato de columnas. */
    private String describirPuntos(String jugador, String etiqueta) throws RemoteException {
        String estado = controlador.estaEnBuenas(jugador) ? "en buenas" : "en malas";
        return String.format("   %-30s %3d   %s%n", etiqueta, controlador.getPuntos(jugador), estado);
    }

    /** Una línea por baza, con las cartas en el orden en que se tiraron. */
    private String describirBazas() throws RemoteException {
        ArrayList<Baza> bazas = controlador.getBazas();
        if (bazas.isEmpty()) {
            return " Todavía no se tiró ninguna carta en esta ronda.\n";
        }
        String yo = controlador.getNombre();
        StringBuilder texto = new StringBuilder(" BAZAS\n");
        for (int i = 0; i < bazas.size(); i++) {
            Baza baza = bazas.get(i);
            ArrayList<String> cartas = new ArrayList<>();
            for (String jugador : baza.getJugadores()) {
                cartas.add((jugador.equals(yo) ? "vos" : jugador) + ": " + baza.getCartaDe(jugador));
            }
            texto.append("   ").append(i + 1).append(") ").append(String.join(" | ", cartas))
                    .append(" ").append(describirGanador(baza)).append("\n");
        }
        return texto.toString();
    }

    /** "-> parda" o "-> gana X" si la baza terminó; vacío si no. */
    private String describirGanador(Baza baza) {
        if (!baza.estaCompleta()) {
            return "";
        }
        return baza.esParda() ? "-> parda" : "-> gana " + baza.getGanador();
    }

    /** Mis cartas numeradas y cuántas cartas tiene cada uno de los otros. */
    private String describirCartas(ArrayList<String> otros) throws RemoteException {
        ArrayList<Carta> cartas = controlador.getCartas();
        StringBuilder texto = new StringBuilder(" TUS CARTAS: ");
        for (int i = 0; i < cartas.size(); i++) {
            texto.append("[").append(i + 1).append("] ").append(cartas.get(i)).append("   ");
        }
        if (cartas.isEmpty()) {
            texto.append("no te quedan cartas");
        }
        texto.append("\n");
        for (String otro : otros) {
            String companero = controlador.esCompanero(otro) ? " (tu equipo)" : "";
            texto.append(" ").append(otro).append(companero).append(" tiene ")
                    .append(controlador.getCantidadCartas(otro)).append(" carta(s) en la mano.\n");
        }
        return texto.toString();
    }

    /** El canto pendiente (si hay) y lo que puedo hacer, o de quién es el turno. */
    private String describirTurno(boolean enEquipo) throws RemoteException {
        String texto = "";
        Apuesta canto = controlador.getCantoPendiente();
        if (canto != null) {
            texto += " >> " + VistaGrafica.describirCanto(controlador, canto, enEquipo) + "\n";
        }
        String acciones = describirAcciones();
        if (!acciones.isEmpty()) {
            return texto + " >> TE TOCA. Podés: " + acciones + "\n";
        }
        return texto + " Turno de " + controlador.getJugadorEnTurno() + ". Esperá su jugada.\n";
    }

    /** Las acciones que el modelo permite ahora, con el comando para hacerlas. */
    private String describirAcciones() throws RemoteException {
        ArrayList<String> acciones = new ArrayList<>();
        if (controlador.puedeJugarCarta()) {
            acciones.add("j <1-" + controlador.getCartas().size() + ">");
        }
        if (controlador.puedeResponder()) {
            acciones.add("quiero");
            acciones.add("noquiero");
        }
        agregarSiSePuede(acciones, controlador.puedeCantarEnvido(TipoEnvido.ENVIDO), "envido");
        agregarSiSePuede(acciones, controlador.puedeCantarEnvido(TipoEnvido.REAL_ENVIDO), "real");
        agregarSiSePuede(acciones, controlador.puedeCantarEnvido(TipoEnvido.FALTA_ENVIDO), "falta");
        agregarSiSePuede(acciones, controlador.puedeCantarFlor(TipoFlor.FLOR), "flor");
        agregarSiSePuede(acciones, controlador.puedeCantarFlor(TipoFlor.CONTRAFLOR), "contraflor");
        agregarSiSePuede(acciones, controlador.puedeCantarFlor(TipoFlor.CONTRAFLOR_AL_RESTO), "resto");
        if (controlador.puedeCantarTruco()) {
            NivelTruco nivel = controlador.getProximoNivelTruco();
            acciones.add(nivel == NivelTruco.TRUCO ? "truco" : "truco (canta " + nivel.getNombre() + ")");
        }
        agregarSiSePuede(acciones, controlador.puedeIrseAlMazo(), "mazo");
        return String.join(", ", acciones);
    }

    /** Agrega el comando a la lista solo si la acción está permitida. */
    private void agregarSiSePuede(ArrayList<String> acciones, boolean sePuede, String comando) {
        if (sePuede) {
            acciones.add(comando);
        }
    }

    /** Arma un título enmarcado entre dos líneas. */
    private String titulo(String texto) {
        return "\n" + LINEA + "\n   " + texto + "\n" + LINEA;
    }

    // ---------------------------------------------------------------- IVista
    // Implementación de la interfaz; lo que llega desde el modelo se ejecuta con Platform.runLater.

    /** Muestra la ventana, el título y la mesa. */
    @Override
    public void mostrar() {
        ventana.show();
        entrada.requestFocus();
        escribir(titulo("TRUCO ARGENTINO: interfaz de consola"));
        escribir("Escribí ayuda para ver los comandos y grafica para pasar a la interfaz gráfica.\n");
        dibujarMesa();
    }

    /** Cierra la ventana (sin desconectar). */
    @Override
    public void cerrar() {
        ventana.close();
    }

    /** La consola no muestra el lobby: eso siempre es gráfico. */
    @Override
    public void actualizarLobby() {
    }

    /** Empezó otra partida mientras la consola esperaba volver al lobby: se sigue jugando acá. */
    @Override
    public void iniciarPartida() {
        Platform.runLater(() -> {
            volverConEnter = false;
            historialMostrado = 0;
            escribir(titulo("EMPIEZA UNA PARTIDA NUEVA"));
            dibujarMesa();
        });
    }

    /** Vuelve a escribir la mesa. */
    @Override
    public void actualizarMesa() {
        Platform.runLater(() -> dibujarMesa());
    }

    /** Escribe cómo terminó la ronda y la mesa de la ronda nueva. */
    @Override
    public void mostrarFinDeRonda() {
        Platform.runLater(() -> {
            try {
                imprimirNovedades();
                escribir(titulo("TERMINÓ LA RONDA: " + controlador.getResultadoRonda()));
                dibujarMesa();
            } catch (RemoteException e) {
                controlador.conexionPerdida();
            }
        });
    }

    /** Escribe el ganador y el tanteador final; el próximo Enter vuelve al lobby. */
    @Override
    public void mostrarFinDePartida() {
        Platform.runLater(() -> {
            try {
                imprimirNovedades();
                boolean enEquipo = controlador.getOtrosJugadores().size() > 1;
                escribir(titulo("FIN DE LA PARTIDA: ganada por " + controlador.getGanador()));
                escribir(describirTanteador(enEquipo) + LINEA + "\n" + VOLVER);
                volverConEnter = true;
            } catch (RemoteException e) {
                controlador.conexionPerdida();
            }
        });
    }

    /** Escribe el aviso (guardada o suspendida); el próximo Enter vuelve al lobby. */
    @Override
    public void mostrarAviso(String texto) {
        Platform.runLater(() -> {
            escribir(titulo(texto));
            escribir(VOLVER);
            volverConEnter = true;
        });
    }

    /** Escribe el motivo de una jugada no permitida. */
    @Override
    public void mostrarError(String texto) {
        Platform.runLater(() -> escribir("  ! " + texto));
    }

    /** Escribe el motivo y cierra el programa. */
    @Override
    public void cerrarAplicacion(String motivo) {
        Platform.runLater(() -> {
            escribir(titulo(motivo));
            VistaGrafica.terminarConAviso(motivo);
        });
    }
}
