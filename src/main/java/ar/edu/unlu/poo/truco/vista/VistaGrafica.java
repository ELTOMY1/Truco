package ar.edu.unlu.poo.truco.vista;

import ar.edu.unlu.poo.truco.controlador.Controlador;
import ar.edu.unlu.poo.truco.modelo.Apuesta;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.rmi.RemoteException;
import java.util.ArrayList;

/**
 * La ventana gráfica del jugador: el lobby (jugadores, puntos para ganar, interfaz elegida y botones)
 * y, durante la partida, la mesa. Los avisos se muestran con Alert y ChoiceDialog.
 *
 * Implementa IVista: el Controlador la maneja solo a través de esa interfaz.
 * Relaciones en el diagrama: conoce al Controlador, contiene un PanelMesa, y puede crear una
 * VistaConsola si el jugador elige jugar por consola.
 * También tiene métodos static de ayuda (crearTexto, crearBoton, mostrarAlerta...) que reusan
 * PanelMesa y VistaConsola para no repetir código.
 */
public class VistaGrafica implements IVista {
    /** Color del texto (lo usan también PanelMesa y VistaConsola). */
    static final Color COLOR_TEXTO = Color.WHITE;
    /** Color para resaltar (mi turno, mi compañero, títulos). */
    static final Color COLOR_DESTACADO = Color.GOLD;
    /** Verde de fondo si no se encuentra la imagen fondo.png. */
    private static final Color COLOR_FONDO = Color.web("#0b4d2c");
    /** Título de la ventana y de los diálogos. */
    private static final String TITULO = "Truco argentino";
    /** Texto si no se encuentra reglas.txt. */
    private static final String SIN_REGLAS = "No se encontró el archivo de reglas.";
    /** Tamaño de la ventana. */
    private static final int ANCHO_VENTANA = 1320;
    private static final int ALTO_VENTANA = 690;

    /** El controlador al que se le pasan las acciones y se le piden los datos. */
    private final Controlador controlador;
    /** La ventana (Stage de JavaFX). */
    private final Stage ventana = new Stage();
    /** La escena: se le cambia la raíz para pasar del lobby a la mesa. */
    private final Scene escena;
    /** El panel del lobby. */
    private final VBox lobby;
    /** El panel de la mesa de juego. */
    private final PanelMesa mesa;
    /** "Hola, nombre". */
    private final Label saludo = crearTexto("", 26);
    /** Lista de jugadores conectados. */
    private final Label textoJugadores = crearTexto("", 20);
    // Opciones del lobby (de a pares, solo se puede elegir una de cada par)
    private final RadioButton aTreinta = crearOpcion("30 puntos");
    private final RadioButton aQuince = crearOpcion("15 puntos");
    private final RadioButton unoContraUno = crearOpcion("1 contra 1");
    private final RadioButton dosContraDos = crearOpcion("2 contra 2");
    private final RadioButton sinFlor = crearOpcion("Sin flor");
    private final RadioButton conFlor = crearOpcion("Con flor");
    private final RadioButton conGrafica = crearOpcion("Interfaz gráfica");
    private final RadioButton conConsola = crearOpcion("Interfaz de consola");
    /** Botón para empezar la partida (se habilita con 2 o más conectados). */
    private final Button botonIniciar = crearBoton("Iniciar partida");

    /** Crea la ventana con el lobby y la mesa; al cerrarla el jugador sale del juego. */
    public VistaGrafica(Controlador controlador) {
        this.controlador = controlador;
        lobby = crearLobby();
        mesa = new PanelMesa(controlador, this);
        escena = new Scene(lobby, ANCHO_VENTANA, ALTO_VENTANA);
        ventana.setScene(escena);
        ventana.setTitle(TITULO);
        ventana.setOnCloseRequest(evento -> salirDelJuego(controlador));
    }

    /** Arma el panel del lobby: opciones, botones y su acción en el controlador. */
    private VBox crearLobby() {
        Label titulo = crearTexto(TITULO, 44);
        titulo.setTextFill(COLOR_DESTACADO);
        agrupar(aTreinta, aQuince);
        agrupar(unoContraUno, dosContraDos);
        agrupar(sinFlor, conFlor);
        agrupar(conGrafica, conConsola);
        Button botonCargar = crearBoton("Cargar partida");
        Button botonRanking = crearBoton("Ranking");
        Button botonReglas = crearBoton("Reglas");
        botonIniciar.setOnAction(evento -> controlador.iniciarPartida(aQuince.isSelected() ? 15 : 30,
                dosContraDos.isSelected() ? 2 : 1, conFlor.isSelected()));
        botonCargar.setOnAction(evento -> cargarPartida());
        botonRanking.setOnAction(evento -> mostrarRanking());
        botonReglas.setOnAction(evento -> mostrarReglas());
        Label ayuda = crearTexto("1 contra 1 se juega con 2 conectados y 2 contra 2 con 4: juntos el 1° y el 3°"
                + " de la lista contra el 2° y el 4°.\nLa partida empieza cuando cualquiera toca \"Iniciar partida\"."
                + " Cada jugador juega con la interfaz que eligió.", 16);
        VBox caja = new VBox(20, titulo, saludo, textoJugadores,
                fila(crearTexto("Jugadores:", 20), unoContraUno, dosContraDos),
                fila(crearTexto("Puntos para ganar:", 20), aTreinta, aQuince),
                fila(crearTexto("Flor:", 20), sinFlor, conFlor),
                fila(crearTexto("Jugar con:", 20), conGrafica, conConsola),
                fila(botonIniciar, botonCargar, botonRanking, botonReglas), ayuda);
        caja.setAlignment(Pos.CENTER);
        caja.setPadding(new Insets(40));
        caja.setBackground(crearFondo());
        return caja;
    }

    // ---------------------------------------------------------------- lobby

    /** Muestra el lobby con los jugadores conectados. */
    public void mostrarLobby() {
        escena.setRoot(lobby);
        dibujarLobby();
        ventana.show();
    }

    /** Pide los conectados al controlador y actualiza el texto del lobby. */
    private void dibujarLobby() {
        try {
            ArrayList<String> conectados = controlador.getJugadoresConectados();
            saludo.setText("Hola, " + controlador.getNombre());
            String texto = "Jugadores conectados (" + conectados.size() + " de 4):";
            for (int i = 0; i < conectados.size(); i++) {
                texto += "  " + (i + 1) + ". " + conectados.get(i);
            }
            if (conectados.size() < 2) {
                texto += "\nEsperando a que se conecten más jugadores...";
            }
            textoJugadores.setText(texto);
            botonIniciar.setDisable(conectados.size() < 2);
        } catch (RemoteException e) {
            controlador.conexionPerdida();
        }
    }

    /** Muestra las partidas guardadas del jugador para elegir una y pedir cargarla. */
    private void cargarPartida() {
        try {
            ArrayList<String> partidas = controlador.getPartidasGuardadas();
            if (partidas.isEmpty()) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "No tenés partidas guardadas.");
                return;
            }
            ChoiceDialog<String> dialogo = new ChoiceDialog<>(partidas.get(0), partidas);
            dialogo.setTitle(TITULO);
            dialogo.setHeaderText("Elegí la partida que querés seguir.\nTienen que estar conectados los jugadores de esa partida.");
            dialogo.showAndWait();
            if (dialogo.getResult() != null) {
                controlador.cargarPartida(partidas.indexOf(dialogo.getResult()) + 1);
            }
        } catch (RemoteException e) {
            controlador.conexionPerdida();
        }
    }

    /** Muestra el top 5 del ranking en un Alert. */
    private void mostrarRanking() {
        try {
            ArrayList<String> lineas = controlador.getRanking();
            String texto = lineas.isEmpty() ? "Todavía no terminó ninguna partida." : String.join("\n", lineas);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Ranking: los 5 mejores\n\n" + texto);
        } catch (RemoteException e) {
            controlador.conexionPerdida();
        }
    }

    /** Si eligió consola, abre la VistaConsola, se la pasa al controlador y recién después se cierra. */
    void pasarAConsola() {
        VistaConsola consola = new VistaConsola(controlador);
        controlador.setVista(consola);
        consola.mostrar();
        cerrar();
    }

    /** Muestra la mesa gráfica de la partida. */
    public void mostrarMesa() {
        escena.setRoot(mesa);
        mesa.actualizar();
        ventana.show();
    }

    // ---------------------------------------------------------------- IVista
    // Implementación de los métodos de la interfaz. Los que llegan desde el modelo usan
    // Platform.runLater porque JavaFX solo deja tocar la pantalla desde su propio hilo.

    /** Muestra la ventana. */
    @Override
    public void mostrar() {
        ventana.show();
    }

    /** Cierra la ventana (sin desconectar). */
    @Override
    public void cerrar() {
        ventana.close();
    }

    /** Redibuja el lobby. */
    @Override
    public void actualizarLobby() {
        Platform.runLater(() -> dibujarLobby());
    }

    /** Empezó la partida: muestra la mesa o pasa a la consola según lo que eligió el jugador. */
    @Override
    public void iniciarPartida() {
        Platform.runLater(() -> {
            if (conConsola.isSelected()) {
                pasarAConsola();
            } else {
                mostrarMesa();
            }
        });
    }

    /** Redibuja la mesa. */
    @Override
    public void actualizarMesa() {
        Platform.runLater(() -> mesa.actualizar());
    }

    /** Redibuja la mesa y muestra cómo terminó la ronda. */
    @Override
    public void mostrarFinDeRonda() {
        Platform.runLater(() -> {
            mesa.actualizar();
            try {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Terminó la ronda.\n" + controlador.getResultadoRonda());
            } catch (RemoteException e) {
                controlador.conexionPerdida();
            }
        });
    }

    /** Muestra el ganador y vuelve al lobby (salvo que, mientras tanto, el otro ya empezó otra partida). */
    @Override
    public void mostrarFinDePartida() {
        Platform.runLater(() -> {
            try {
                mesa.actualizar();
                String rival = controlador.getUnRival();
                String yo = controlador.getNombre();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Terminó la partida. Partida ganada por " + controlador.getGanador()
                        + ".\n\n" + controlador.getNombreEquipo(yo) + ": " + controlador.getPuntos(yo) + " puntos\n"
                        + controlador.getNombreEquipo(rival) + ": " + controlador.getPuntos(rival) + " puntos");
                if (controlador.getGanador() != null) {
                    mostrarLobby();
                }
            } catch (RemoteException e) {
                controlador.conexionPerdida();
            }
        });
    }

    /** Muestra el aviso (partida guardada o suspendida) y vuelve al lobby. */
    @Override
    public void mostrarAviso(String texto) {
        Platform.runLater(() -> {
            mostrarAlerta(Alert.AlertType.INFORMATION, texto);
            mostrarLobby();
        });
    }

    /** Muestra el motivo de una jugada no permitida. */
    @Override
    public void mostrarError(String texto) {
        Platform.runLater(() -> mostrarAlerta(Alert.AlertType.WARNING, texto));
    }

    /** Muestra el motivo y cierra el programa. */
    @Override
    public void cerrarAplicacion(String motivo) {
        Platform.runLater(() -> terminarConAviso(motivo));
    }

    // ---------------------------------------------------------------- ayudas que usan las dos vistas

    /** El jugador cerró la ventana: se desconecta del servidor y termina el programa. */
    static void salirDelJuego(Controlador controlador) {
        controlador.salir();
        Platform.exit();
        System.exit(0);
    }

    /** Muestra el motivo y termina el programa (sin desconectarse: el servidor ya no está). */
    static void terminarConAviso(String motivo) {
        mostrarAlerta(Alert.AlertType.ERROR, motivo);
        Platform.exit();
        System.exit(0);
    }

    /** Muestra un mensaje en una ventanita (Alert) y espera a que se cierre. */
    static void mostrarAlerta(Alert.AlertType tipo, String texto) {
        Alert alerta = new Alert(tipo, texto);
        alerta.setTitle(TITULO);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }

    /** El texto de las reglas, leído de reglas.txt desde el classpath. */
    static String leerReglas() {
        try (InputStream entrada = VistaGrafica.class.getResourceAsStream("/reglas.txt")) {
            if (entrada == null) {
                return SIN_REGLAS;
            }
            return new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return SIN_REGLAS;
        }
    }

    /** El texto del canto pendiente, visto por este jugador (lo usan la mesa y la consola). */
    static String describirCanto(Controlador controlador, Apuesta canto, boolean enEquipo) throws RemoteException {
        String nombreCanto = canto.getNombre().toUpperCase();
        String cantor = canto.getCantor();
        if (cantor.equals(controlador.getNombre())) {
            return "Cantaste " + nombreCanto + ". Esperando la respuesta.";
        }
        if (controlador.esCompanero(cantor)) {
            return cantor + " cantó " + nombreCanto + ". Esperando la respuesta.";
        }
        return enEquipo ? cantor + " les cantó " + nombreCanto + ". ¿Quieren?"
                : cantor + " te cantó " + nombreCanto + ". ¿Querés?";
    }

    /** Abre una ventana aparte con las reglas. */
    static void mostrarReglas() {
        TextArea texto = new TextArea(leerReglas());
        texto.setEditable(false);
        texto.setWrapText(true);
        texto.setFont(Font.font(16));
        Stage ventanaReglas = new Stage();
        ventanaReglas.setTitle("Reglas del truco");
        ventanaReglas.setScene(new Scene(texto, 780, 640));
        ventanaReglas.show();
    }

    /** El fondo de las ventanas: la imagen fondo.png estirada (o un verde liso si no está). */
    static Background crearFondo() {
        InputStream entrada = VistaGrafica.class.getResourceAsStream("/fondo.png");
        if (entrada == null) {
            return Background.fill(COLOR_FONDO);
        }
        BackgroundSize cubrirTodo = new BackgroundSize(1, 1, true, true, false, true);
        return new Background(new BackgroundImage(new Image(entrada), BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, cubrirTodo));
    }

    /** Crea un texto (Label) blanco en negrita del tamaño indicado. */
    static Label crearTexto(String texto, int tamanio) {
        Label etiqueta = new Label(texto);
        etiqueta.setFont(Font.font("System", FontWeight.BOLD, tamanio));
        etiqueta.setTextFill(COLOR_TEXTO);
        return etiqueta;
    }

    /** Crea un botón con el estilo común de la aplicación. */
    static Button crearBoton(String texto) {
        Button boton = new Button(texto);
        boton.setFont(Font.font("System", FontWeight.BOLD, 16));
        boton.setPrefHeight(42);
        boton.setMinWidth(150);
        return boton;
    }

    /** Pone los nodos uno al lado del otro, centrados. */
    static HBox fila(Node... nodos) {
        HBox fila = new HBox(18, nodos);
        fila.setAlignment(Pos.CENTER);
        return fila;
    }

    /** Crea una opción (RadioButton) con el estilo del lobby. */
    private static RadioButton crearOpcion(String texto) {
        RadioButton opcion = new RadioButton(texto);
        opcion.setFont(Font.font(19));
        opcion.setTextFill(COLOR_TEXTO);
        return opcion;
    }

    /** Une las dos opciones para que solo se pueda elegir una, y deja elegida la primera. */
    private static void agrupar(RadioButton primera, RadioButton segunda) {
        ToggleGroup grupo = new ToggleGroup();
        primera.setToggleGroup(grupo);
        segunda.setToggleGroup(grupo);
        primera.setSelected(true);
    }
}
