# Truco argentino en red

Trabajo final de Programación Orientada a Objetos (11076), Universidad Nacional de Luján.

- **Apellido y Nombre: Roldan Tomás**
- **Legajo: 200924**

## Qué es

Una versión en red del truco argentino para dos jugadores (uno contra uno) o cuatro (dos contra dos, en
equipos). Hay un servidor que tiene el modelo del juego y un cliente por jugador. Está hecho con MVC y Observer usando la librería de la cátedra
(LibreriaRMIMVC, sobre RMI).

- Cada jugador elige en el lobby si juega con la **interfaz gráfica** (una mesa con las cartas) o con la
  **interfaz de consola** (una ventana con texto y comandos). En una misma partida puede haber uno en cada
  una, y durante la partida se puede cambiar de una a la otra. Las dos usan exactamente el mismo modelo.
- Antes de empezar se elige: 1 contra 1 o 2 contra 2, a 30 puntos (15 malas y 15 buenas) o a 15, y con
  flor o sin flor.
- Se pueden **guardar partidas** para seguirlas después (cada jugador ve la lista de las suyas) y hay un
  **ranking** con los 5 mejores jugadores.
- Las reglas completas están en el juego (botón "Reglas" o comando `reglas`), en `src/main/resources/reglas.txt`.

## Reglas implementadas para situaciones específicas

Estas son las decisiones para los casos que el reglamento deja abiertos:

1. **Con flor o sin flor.** Es una variante que se acuerda antes de jugar: la elige en el lobby quien
   inicia la partida y queda guardada con ella. Sin flor, con tres cartas del mismo palo se cantan los
   tantos de las dos que más valen. Con flor, ver el punto 13.
2. **Los tantos se calculan solos.** Nadie dice sus tantos: el juego anuncia quién ganó el envido y con
   cuánto ("Ana gana el envido con 27"). El que pierde no muestra los suyos, como cuando se dice "son
   buenas". No se puede mentir en los tantos, pero sí cantar envido o truco con cartas malas.
3. **El envido se cobra enseguida.** Querido o no querido, sus puntos se suman en el momento. Si con eso
   alguien llega a los puntos para ganar, gana la partida ahí mismo, sin esperar al truco.
4. **Cuándo se puede cantar.**
   - Envido: solo en la primera baza, en tu turno y antes de tirar tu primera carta, o como respuesta a un
     truco ("el envido está primero"). Una sola vez por ronda: toda la cadena de subidas cuenta como un
     solo envido. Una vez querido el truco ya no se puede cantar envido.
   - Truco: en tu turno, antes de tirar la carta de esa baza. Retruco y vale cuatro solo si tenés el
     quiero (en tu turno) o como respuesta al canto.
   - Mientras hay un canto sin responder no se puede tirar cartas ni cantar otra cosa (salvo el envido
     primero). Cuando se responde, el turno vuelve a quien estaba jugando.
5. **Irse al mazo.** Se puede en tu turno o cuando te toca responder un truco; en ese caso es exactamente
   lo mismo que decir "no quiero". Con un envido sin responder no se puede: primero se responde. Si te
   vas antes de tirar tu primera carta y sin que nadie haya cantado nada, el otro se lleva 2 puntos.
6. **No hay cartas tapadas.** Todas se tiran boca arriba.
7. **Malas y buenas.** Un jugador está en malas mientras tiene menos de la mitad de los puntos para ganar
   (menos de 15 a 30; menos de 8 a 15) y en buenas desde ahí. Falta envido querida: si los dos equipos están en
   malas, el que la gana gana la partida; si alguno está en buenas, suma lo que le falta al que va
   ganando para llegar a los puntos para ganar.
8. **Puntos para ganar.** Quien inicia la partida elige 30 (por defecto) o 15. El objetivo se guarda con
   la partida y se ve en la mesa. Nadie pasa del objetivo: el que llega queda justo ahí.
9. **Jugadores.** Hasta 4 conectados, con nombres distintos. 1 contra 1 se juega con exactamente 2
   conectados y 2 contra 2 con exactamente 4. Mientras se juega una partida no entra nadie más. La
   partida empieza cuando cualquiera de los conectados toca "Iniciar partida".
10. **Guardar partida.** Se puede en cualquier momento, aunque haya una ronda a medias o un canto sin
    responder. Guardar termina la partida para todos (vuelven al lobby) y después se sigue desde
    "Cargar partida". Solo se puede cargar si están conectados exactamente sus jugadores. Una partida
    cargada que se vuelve a guardar no se duplica, y cuando termina se borra de la lista.
11. **Desconexiones.** Si un jugador cierra su ventana en plena partida, la partida se guarda y a los demás
    les aparece "Partida suspendida: X se desconectó. La partida se guardó para seguirla después." Solo se
    contempla el cierre de la ventana, no que el programa se corte solo. Si se apaga el servidor, la
    partida en curso también se guarda.
12. **Ranking.** Al terminar una partida se anotan todos los jugadores: una partida ganada para cada
    jugador del equipo ganador, y los puntos que hizo su equipo. El TOP 5 se ordena por partidas ganadas
    y, si empatan, por puntos.
13. **La flor (si se juega con flor).**
    - Tiene flor el que tiene sus tres cartas del mismo palo. Se canta antes de tirar la primera carta
      propia: en tu turno, o como respuesta a un envido (y lo anula) o a un truco. Con flor ya no se juega
      el envido, y el que tiene flor no puede cantar envido: canta flor. La canta el que la tiene.
    - Si el otro equipo no tiene flor, no se responde: el que la cantó se anota 3 en el momento.
    - Si el otro equipo también tiene flor, responde: "flor" o "quiero" (flor contra flor: 3 para cada
      equipo), "no quiero" ("con flor me achico": 4 para el que cantó), "contraflor" (querida vale 6) o
      "contraflor al resto" (querida vale lo mismo que la falta envido). Se puede saltear la contraflor,
      pero no volver atrás. Querida la contraflor, gana la mejor flor (se cuenta como los tantos; si
      empatan, el más mano). No querida, el que cantó último se anota 4, o 6 si antes hubo contraflor.
    - Como el envido, la flor se cobra enseguida. El juego verifica que la tengas, así que no se puede
      mentir. Al terminar la ronda, el que cantó flor la muestra (sus cartas quedan en el historial).
14. **2 contra 2.**
    - Juegan juntos el 1° y el 3° de la lista del lobby contra el 2° y el 4°, y se sientan salteados.
      Reparte uno distinto cada ronda (el siguiente) y es mano el de su derecha.
    - En una baza, si las cartas más altas son de los dos equipos es parda; si son de dos compañeros, gana
      su equipo. Después de una parda empieza el que había empezado esa baza.
    - Un canto lo responde cualquiera de los dos del equipo al que le cantaron (el primero que lo hace).
      El quiero del truco es del equipo: puede subir cualquiera de los dos, en su turno.
    - El envido lo gana el equipo del jugador con más tantos; si empatan, el más mano.
    - Irse al mazo es de todo el equipo. Los puntos, las malas y buenas y la falta envido son por equipo.

## Cómo correrlo desde IntelliJ

Requisitos: JDK 21 (el proyecto se probó con Microsoft OpenJDK 21.0.12). No hace falta instalar Maven: el
proyecto trae el Maven Wrapper (`mvnw`). La librería de la cátedra está en la carpeta `repo/`, que es un
repositorio Maven dentro del proyecto: no hay que instalar nada.

1. Abrir la carpeta del proyecto en IntelliJ (detecta el `pom.xml`) y elegir el JDK 21 como SDK del proyecto.
2. Correr la configuración **Servidor**.
   - Elegir la IP del servidor de la lista.
   - Aceptar el puerto 8888 (o elegir otro).
   - Queda abierto el mensaje "Servidor iniciado en IP:puerto". Al cerrarlo ("Apagar servidor") se guarda
     la partida en curso, se avisa a los clientes y el servidor termina.
3. Correr la configuración **Cliente** una vez por jugador, 2 o 4 veces (permite varias instancias).
   Abrir cada uno después de que el anterior ya esté en el lobby, así cada uno propone un puerto libre.
   - Elegir la IP de esta PC, aceptar el puerto que propone (busca uno libre desde 9999), escribir la IP
     y el puerto del servidor, y el nombre del jugador.
   - Se abre el lobby: elegir 1 contra 1 o 2 contra 2, los puntos para ganar, con o sin flor y con qué
     interfaz jugar, y tocar "Iniciar partida".

También se puede desde una terminal: `./mvnw compile exec:java@servidor` para el servidor y
`./mvnw javafx:run` para cada cliente.

### Qué IP elegir

La librería usa la IP elegida como dirección del objeto remoto, así que la elección importa:

- **Todo en una sola PC:** servidor y clientes pueden usar la IP que empieza con 127 (127.0.0.1).
- **Entre PCs distintas:** el servidor y cada cliente tienen que elegir la IP de su placa de red (por
  ejemplo 192.168.x.x). Con 127.0.0.1 funciona en una sola PC pero falla entre PCs. En el cliente, la IP
  del servidor es la que eligió el servidor al iniciar.

### Datos guardados

El servidor guarda los datos en la carpeta `datos/`, junto a donde se ejecuta: `datos/partidas.dat` (las
partidas guardadas) y `datos/ranking.dat` (el ranking). Si la carpeta no existe o un archivo no se puede
leer, el servidor arranca vacío sin errores.

## Cómo se juega

- **Interfaz gráfica:** arriba están los otros jugadores con sus cartas boca abajo (el compañero marcado
  en dorado); al centro, el cartel del turno, el canto pendiente y las bazas jugadas (cada carta con el
  nombre de quien la tiró); abajo, tus cartas (clic para tirarlas) y los botones de los cantos (los de la
  flor aparecen solo si se juega con flor);
  a la derecha, el tanteador, el historial y los botones Guardar partida, Reglas y Cambiar a consola. Los
  botones que no se pueden usar en ese momento aparecen deshabilitados.
- **Interfaz de consola:** después de cada cambio se muestra el tanteador, las bazas, tus cartas numeradas,
  el canto pendiente y qué podés hacer. Comandos:

| Comando    | Qué hace                                                   |
|------------|------------------------------------------------------------|
| `j <pos>`  | tirar la carta de esa posición (por ejemplo `j 2`)          |
| `envido`   | cantar envido (o subir con envido)                         |
| `real`     | cantar real envido                                         |
| `falta`    | cantar falta envido                                        |
| `flor`     | cantar flor (o responder flor a una flor)                  |
| `contraflor` | cantar contraflor                                        |
| `resto`    | cantar contraflor al resto                                 |
| `truco`    | cantar truco, o retruco o vale cuatro si te toca subir     |
| `quiero`   | aceptar el canto                                           |
| `noquiero` | rechazar el canto                                          |
| `mazo`     | irse al mazo                                               |
| `guardar`  | guardar la partida                                         |
| `reglas`   | ver las reglas                                             |
| `grafica`  | pasar a la interfaz gráfica                                |
| `ayuda`    | ver los comandos con ejemplos                              |

## Imágenes

Las imágenes están en `src/main/resources/` y se cargan desde el classpath:

- `cartas/<palo>_<número>.png`: las 40 cartas, de 200x300. Los palos son `espada`, `basto`, `oro` y
  `copa`, y los números `1`, `2`, `3`, `4`, `5`, `6`, `7`, `10`, `11` y `12` (por ejemplo
  `cartas/espada_1.png` o `cartas/copa_12.png`).
- `cartas/dorso.png`: el dorso de las cartas, de 200x300.
- `fondo.png`: el fondo de la mesa, el lobby y la consola, de 1360x768.

Las que vienen son provisorias, con un diseño propio y simple. Para cambiarlas alcanza con reemplazar cada
archivo por otro con **el mismo nombre** (y preferentemente el mismo tamaño): no hay que tocar código.

## Diagrama de clases

Pendiente: lo agrego yo.
