package ar.edu.unlu.poo.truco.vista;

import ar.edu.unlu.poo.truco.controlador.Controlador;
import ar.edu.unlu.poo.truco.modelo.Baza;
import ar.edu.unlu.poo.truco.modelo.Carta;
import ar.edu.unlu.poo.truco.modelo.Apuesta;
import ar.edu.unlu.poo.truco.modelo.NivelTruco;
import ar.edu.unlu.poo.truco.modelo.TipoEnvido;
import ar.edu.unlu.poo.truco.modelo.TipoFlor;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * La mesa gráfica: arriba los otros jugadores con sus cartas boca abajo; al centro el turno, el canto
 * pendiente y las bazas; abajo mis cartas (clic para tirarlas) y los botones; a la derecha el
 * tanteador y el historial. Sirve para 1 contra 1 y para 2 contra 2. Se redibuja entera en cada cambio.
 *
 * Hereda de BorderPane (JavaFX), así ES un panel que se puede poner como raíz de la escena.
 * No decide nada del juego: le pregunta todo al Controlador (incluso qué botones habilitar).
 * Relaciones en el diagrama: la crea y la contiene VistaGrafica; conoce al Controlador.
 */
public class PanelMesa extends BorderPane {
    /** Ancho en píxeles de mis cartas. */
    private static final double ANCHO_MIS_CARTAS = 80;
    /** Ancho de las cartas jugadas en las bazas. */
    private static final double ANCHO_CARTAS_BAZA = 54;
    /** Ancho de las cartas boca abajo de los otros jugadores. */
    private static final double ANCHO_DORSO = 44;
    /** Ancho de la columna derecha (tanteador e historial). */
    private static final double ANCHO_COSTADO = 290;
    /** Color de fondo del cartel del canto pendiente. */
    private static final Color COLOR_CANTO = Color.web("#9B1C1C");
    /** Color de fondo del cartel del turno. */
    private static final Color COLOR_CARTEL = Color.rgb(0, 0, 0, 0.45);

    /** El controlador al que se le piden los datos y se le pasan las acciones. */
    private final Controlador controlador;
    /** Caché de imágenes de cartas ya cargadas (código -> imagen). */
    private final HashMap<String, Image> imagenes = new HashMap<>();
    /** Zona de arriba: los otros jugadores con sus dorsos. */
    private final HBox otrosJugadores = new HBox(40);
    /** Cartel que dice de quién es el turno. */
    private final Label cartelTurno = crearCartel(28, COLOR_CARTEL);
    /** Cartel con el canto pendiente (se oculta si no hay). */
    private final Label cartelCanto = crearCartel(21, COLOR_CANTO);
    /** Zona del centro con las bazas jugadas. */
    private final HBox bazas = new HBox(30);
    /** Zona de abajo con mis cartas. */
    private final HBox misCartas = new HBox(14);
    /** Texto con los puntos de cada equipo, el mano y lo que vale la ronda. */
    private final Label tanteador = VistaGrafica.crearTexto("", 16);
    /** Área de texto con el historial de la partida. */
    private final TextArea historial = new TextArea();
    // Botones de las acciones del juego
    private final Button botonEnvido = crearBotonDeJuego("Envido");
    private final Button botonReal = crearBotonDeJuego("Real envido");
    private final Button botonFalta = crearBotonDeJuego("Falta envido");
    private final Button botonFlor = crearBotonDeJuego("Flor");
    private final Button botonContraflor = crearBotonDeJuego("Contraflor");
    private final Button botonAlResto = crearBotonDeJuego("Contraflor al resto");
    private final Button botonTruco = crearBotonDeJuego("Truco");
    private final Button botonQuiero = crearBotonDeJuego("Quiero");
    private final Button botonNoQuiero = crearBotonDeJuego("No quiero");
    private final Button botonMazo = crearBotonDeJuego("Irse al mazo");

    /** Arma las zonas de la mesa y conecta cada botón con la acción del controlador. */
    public PanelMesa(Controlador controlador, VistaGrafica vista) {
        this.controlador = controlador;
        // La columna de la derecha ocupa todo el alto; el juego (otros, centro y mis cartas) queda a la izquierda
        setCenter(new BorderPane(crearCentro(), otrosJugadores, null, crearZonaPropia(), null));
        setRight(crearCostado(vista));
        setPadding(new Insets(12));
        setBackground(VistaGrafica.crearFondo());
        otrosJugadores.setAlignment(Pos.CENTER);
        botonEnvido.setOnAction(evento -> controlador.cantarEnvido(TipoEnvido.ENVIDO));
        botonReal.setOnAction(evento -> controlador.cantarEnvido(TipoEnvido.REAL_ENVIDO));
        botonFalta.setOnAction(evento -> controlador.cantarEnvido(TipoEnvido.FALTA_ENVIDO));
        botonFlor.setOnAction(evento -> controlador.cantarFlor(TipoFlor.FLOR));
        botonContraflor.setOnAction(evento -> controlador.cantarFlor(TipoFlor.CONTRAFLOR));
        botonAlResto.setOnAction(evento -> controlador.cantarFlor(TipoFlor.CONTRAFLOR_AL_RESTO));
        botonTruco.setOnAction(evento -> controlador.cantarTruco());
        botonQuiero.setOnAction(evento -> controlador.responderQuiero());
        botonNoQuiero.setOnAction(evento -> controlador.responderNoQuiero());
        botonMazo.setOnAction(evento -> controlador.irseAlMazo());
    }

    // ---------------------------------------------------------------- armado de las zonas

    /** Zona del centro: los carteles de turno y canto, y debajo las bazas. */
    private VBox crearCentro() {
        bazas.setAlignment(Pos.CENTER);
        VBox centro = new VBox(12, VistaGrafica.fila(cartelTurno, cartelCanto), bazas);
        centro.setAlignment(Pos.CENTER);
        return centro;
    }

    /** Zona de abajo: mis cartas, la fila de cantos y la fila de respuestas. */
    private VBox crearZonaPropia() {
        misCartas.setAlignment(Pos.CENTER);
        HBox cantos = VistaGrafica.fila(botonEnvido, botonReal, botonFalta, botonFlor, botonContraflor, botonAlResto);
        HBox respuestas = VistaGrafica.fila(botonTruco, botonQuiero, botonNoQuiero, botonMazo);
        cantos.setSpacing(8);
        respuestas.setSpacing(8);
        VBox zona = new VBox(8, misCartas, cantos, respuestas);
        zona.setAlignment(Pos.CENTER);
        return zona;
    }

    /** Columna derecha: tanteador, historial y botones de guardar, reglas y cambiar a consola. */
    private VBox crearCostado(VistaGrafica vista) {
        Button botonGuardar = crearBotonDelCostado("Guardar partida");
        Button botonReglas = crearBotonDelCostado("Reglas");
        Button botonConsola = crearBotonDelCostado("Cambiar a consola");
        botonGuardar.setOnAction(evento -> controlador.guardarPartida());
        botonReglas.setOnAction(evento -> VistaGrafica.mostrarReglas());
        botonConsola.setOnAction(evento -> vista.pasarAConsola());
        historial.setEditable(false);
        historial.setWrapText(true);
        historial.setFont(Font.font(13));
        historial.setPrefRowCount(6);
        VBox.setVgrow(historial, Priority.ALWAYS);
        tanteador.setMinHeight(Region.USE_PREF_SIZE);
        Label tituloTanteador = VistaGrafica.crearTexto("TANTEADOR", 20);
        tituloTanteador.setTextFill(VistaGrafica.COLOR_DESTACADO);
        VBox costado = new VBox(10, tituloTanteador, tanteador, VistaGrafica.crearTexto("Historial", 17),
                historial, botonGuardar, botonReglas, botonConsola);
        costado.setPrefWidth(ANCHO_COSTADO);
        costado.setPadding(new Insets(0, 0, 0, 12));
        return costado;
    }

    // ---------------------------------------------------------------- dibujo

    /** Le pide al controlador el estado de la partida y redibuja toda la mesa. */
    public void actualizar() {
        try {
            ArrayList<String> otros = controlador.getOtrosJugadores();
            dibujarOtros(otros);
            dibujarCarteles(otros.size() > 1);
            dibujarBazas(otros.size() + 1);
            dibujarMisCartas();
            dibujarTanteador(otros);
            historial.setText("");
            historial.appendText(String.join("\n", controlador.getHistorial()));
            habilitarBotones();
        } catch (RemoteException e) {
            controlador.conexionPerdida();
        }
    }

    /** Cada uno de los otros jugadores, en el orden en que juegan después de mí, con sus cartas boca abajo. */
    private void dibujarOtros(ArrayList<String> otros) throws RemoteException {
        otrosJugadores.getChildren().clear();
        for (String otro : otros) {
            HBox dorsos = new HBox(6);
            dorsos.setAlignment(Pos.CENTER);
            for (int i = 0; i < controlador.getCantidadCartas(otro); i++) {
                dorsos.getChildren().add(crearImagen("dorso", ANCHO_DORSO));
            }
            Label nombre = VistaGrafica.crearTexto(otro + (controlador.esCompanero(otro) ? " (tu equipo)" : ""), 19);
            if (controlador.esCompanero(otro)) {
                nombre.setTextFill(VistaGrafica.COLOR_DESTACADO);
            }
            VBox lugar = new VBox(4, nombre, dorsos);
            lugar.setAlignment(Pos.CENTER);
            otrosJugadores.getChildren().add(lugar);
        }
    }

    /** Actualiza el cartel del turno y el del canto pendiente. */
    private void dibujarCarteles(boolean enEquipo) throws RemoteException {
        if (controlador.puedeResponder()) {
            cartelTurno.setText("Te toca responder");
        } else {
            cartelTurno.setText(controlador.esMiTurno() ? "Tu turno" : "Turno de " + controlador.getJugadorEnTurno());
        }
        boolean meToca = controlador.puedeResponder() || controlador.esMiTurno();
        cartelTurno.setTextFill(meToca ? VistaGrafica.COLOR_DESTACADO : VistaGrafica.COLOR_TEXTO);
        // Se pide una sola vez: con 4 jugadores, el canto puede cambiar entre dos preguntas al servidor
        Apuesta canto = controlador.getCantoPendiente();
        cartelCanto.setVisible(canto != null);
        if (canto != null) {
            cartelCanto.setText(VistaGrafica.describirCanto(controlador, canto, enEquipo));
        }
    }

    /** Cada baza en una columna con las cartas en el orden en que se tiraron, y quién la ganó. */
    private void dibujarBazas(int cantidadJugadores) throws RemoteException {
        bazas.getChildren().clear();
        ArrayList<Baza> jugadas = controlador.getBazas();
        if (jugadas.isEmpty()) {
            bazas.getChildren().add(VistaGrafica.crearTexto("Todavía no se tiró ninguna carta en esta ronda.", 18));
        }
        for (int i = 0; i < jugadas.size(); i++) {
            Baza baza = jugadas.get(i);
            TilePane cartas = new TilePane(8, 4);
            cartas.setPrefColumns(cantidadJugadores > 2 ? 2 : 1);
            for (String jugador : baza.getJugadores()) {
                cartas.getChildren().add(crearCartaJugada(baza.getCartaDe(jugador), jugador));
            }
            String resultado = "";
            if (baza.estaCompleta()) {
                resultado = baza.esParda() ? "Parda" : "Gana " + baza.getGanador();
            }
            VBox columna = new VBox(6, VistaGrafica.crearTexto("Baza " + (i + 1), 15), cartas,
                    VistaGrafica.crearTexto(resultado, 15));
            columna.setAlignment(Pos.TOP_CENTER);
            bazas.getChildren().add(columna);
        }
    }

    /** Mis cartas: si puedo jugar, tienen un marco dorado y se tiran con un clic. */
    private void dibujarMisCartas() throws RemoteException {
        misCartas.getChildren().clear();
        boolean puedoJugar = controlador.puedeJugarCarta();
        for (Carta carta : controlador.getCartas()) {
            StackPane marco = new StackPane(crearImagen(carta.getCodigo(), ANCHO_MIS_CARTAS));
            marco.setPadding(new Insets(4));
            if (puedoJugar) {
                marco.setBackground(new Background(new BackgroundFill(VistaGrafica.COLOR_DESTACADO,
                        new CornerRadii(10), Insets.EMPTY)));
                marco.setCursor(Cursor.HAND);
                marco.setOnMouseClicked(evento -> controlador.jugarCarta(carta));
            }
            misCartas.getChildren().add(marco);
        }
    }

    /** Escribe el tanteador: objetivo, flor, puntos de cada equipo, el mano y lo que vale la ronda. */
    private void dibujarTanteador(ArrayList<String> otros) throws RemoteException {
        String yo = controlador.getNombre();
        String rival = controlador.getUnRival();
        boolean enEquipo = otros.size() > 1;
        String nosotros = enEquipo ? "Nosotros (" + controlador.getNombreEquipo(yo) + ")" : "Vos (" + yo + ")";
        String ellos = enEquipo ? "Ellos (" + controlador.getNombreEquipo(rival) + ")" : rival;
        tanteador.setText("Se juega a " + controlador.getPuntosParaGanar() + " puntos, "
                + (controlador.isConFlor() ? "con" : "sin") + " flor\n"
                + describirPuntos(yo, nosotros) + describirPuntos(rival, ellos)
                + "Es mano: " + controlador.getMano()
                + "\nLa ronda vale: " + controlador.getValorRonda());
    }

    /** Una línea del tanteador: etiqueta, puntos y si está en buenas o en malas. */
    private String describirPuntos(String jugador, String etiqueta) throws RemoteException {
        String estado = controlador.estaEnBuenas(jugador) ? "en buenas" : "en malas";
        return etiqueta + ": " + controlador.getPuntos(jugador) + " (" + estado + ")\n";
    }

    /** Los botones se habilitan con lo que el modelo dice que se puede hacer ahora. */
    private void habilitarBotones() throws RemoteException {
        botonEnvido.setDisable(!controlador.puedeCantarEnvido(TipoEnvido.ENVIDO));
        botonReal.setDisable(!controlador.puedeCantarEnvido(TipoEnvido.REAL_ENVIDO));
        botonFalta.setDisable(!controlador.puedeCantarEnvido(TipoEnvido.FALTA_ENVIDO));
        boolean conFlor = controlador.isConFlor();
        habilitarFlor(botonFlor, TipoFlor.FLOR, conFlor);
        habilitarFlor(botonContraflor, TipoFlor.CONTRAFLOR, conFlor);
        habilitarFlor(botonAlResto, TipoFlor.CONTRAFLOR_AL_RESTO, conFlor);
        NivelTruco nivel = controlador.getProximoNivelTruco();
        botonTruco.setText(nivel == null ? "Vale cuatro" : capitalizar(nivel.getNombre()));
        botonTruco.setDisable(!controlador.puedeCantarTruco());
        boolean puedoResponder = controlador.puedeResponder();
        botonQuiero.setDisable(!puedoResponder);
        botonNoQuiero.setDisable(!puedoResponder);
        botonMazo.setDisable(!controlador.puedeIrseAlMazo());
    }

    /** Los botones de la flor solo aparecen si la partida se juega con flor. */
    private void habilitarFlor(Button boton, TipoFlor tipo, boolean conFlor) throws RemoteException {
        boton.setVisible(conFlor);
        boton.setManaged(conFlor);
        boton.setDisable(!conFlor || !controlador.puedeCantarFlor(tipo));
    }

    // ---------------------------------------------------------------- ayudas

    /** Una carta jugada con el nombre de quien la tiró ("vos" si es mía). */
    private VBox crearCartaJugada(Carta carta, String jugador) {
        String quien = jugador.equals(controlador.getNombre()) ? "vos" : jugador;
        VBox lugar = new VBox(2, crearImagen(carta.getCodigo(), ANCHO_CARTAS_BAZA), VistaGrafica.crearTexto(quien, 13));
        lugar.setAlignment(Pos.CENTER);
        return lugar;
    }

    /** La imagen de una carta (o del dorso) desde el classpath; cada imagen se carga una sola vez. */
    private ImageView crearImagen(String codigo, double ancho) {
        Image imagen = imagenes.get(codigo);
        if (imagen == null) {
            imagen = new Image(getClass().getResourceAsStream("/cartas/" + codigo + ".png"));
            imagenes.put(codigo, imagen);
        }
        ImageView imagenCarta = new ImageView(imagen);
        imagenCarta.setFitWidth(ancho);
        imagenCarta.setPreserveRatio(true);
        return imagenCarta;
    }

    /** Devuelve el texto con la primera letra en mayúscula ("retruco" -> "Retruco"). */
    private static String capitalizar(String texto) {
        return texto.substring(0, 1).toUpperCase() + texto.substring(1);
    }

    /** Crea un cartel (Label) con fondo redondeado del color indicado. */
    private static Label crearCartel(int tamanio, Color fondo) {
        Label cartel = VistaGrafica.crearTexto("", tamanio);
        cartel.setBackground(new Background(new BackgroundFill(fondo, new CornerRadii(12), Insets.EMPTY)));
        cartel.setPadding(new Insets(6, 18, 6, 18));
        return cartel;
    }

    /** Crea un botón de acción del juego con el estilo de la mesa. */
    private static Button crearBotonDeJuego(String texto) {
        Button boton = VistaGrafica.crearBoton(texto);
        boton.setFont(Font.font("System", FontWeight.BOLD, 15));
        boton.setMinWidth(118);
        boton.setPrefHeight(38);
        return boton;
    }

    /** Crea un botón de la columna derecha que ocupa todo el ancho. */
    private static Button crearBotonDelCostado(String texto) {
        Button boton = VistaGrafica.crearBoton(texto);
        boton.setMaxWidth(Double.MAX_VALUE);
        return boton;
    }
}
