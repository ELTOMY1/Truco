# README

# Truco argentino en red

Trabajo final de Programación Orientada a Objetos (11076), Universidad Nacional de Luján.

- **Alumno:** Roldan Tomás
- **Legajo:** 200924

## Objetivo del juego

El Truco es un juego de cartas españolas que se juega con la baraja de 40 cartas (sin 8 ni 9). Se juega uno contra uno o dos contra dos en equipos. Gana la partida el primer equipo que llega a los puntos para ganar. Al empezar la partida se elige si se juega a 30 puntos (15 “malas” y 15 “buenas”) o a 15, y si se juega con flor o sin flor.

La partida se juega por **rondas**. En cada ronda se reparten 3 cartas a cada jugador. El que reparte va cambiando en cada ronda, y es “mano” el que está a su derecha, que juega primero. Cada ronda tiene hasta 3 bazas: en cada baza cada jugador tira una carta y gana la más alta según la jerarquía del Truco (ancho de espada, ancho de basto, 7 de espada, 7 de oro, los 3, los 2, y así hasta los 4). Si las cartas más altas valen lo mismo y son de equipos distintos, la baza es “parda”. Gana la ronda el primero que gana 2 bazas; las pardas se definen con las reglas tradicionales y, si las tres son pardas, gana el mano.

Durante la ronda se pueden hacer cantos:

- **Envido** (envido, real envido, falta envido): gana el que tiene más tantos. Los tantos son la suma de dos cartas del mismo palo más 20; las negras (10, 11 y 12) valen 0.
- **Truco** (truco, retruco, vale cuatro): sube lo que vale la ronda a 2, 3 o 4 puntos. Si no se quiere, el que cantó se lleva los puntos y la ronda termina. Solo puede subir el equipo que tiene “el quiero”.
- **Flor** (solo si se juega con flor): se canta cuando las tres cartas son del mismo palo. Vale 3 puntos, y se puede responder con contraflor o contraflor al resto.
- **Irse al mazo:** el jugador abandona la ronda y el rival se lleva lo que vale la ronda en ese momento.

Sin truco, el que gana la ronda suma 1 punto. Cuando un equipo llega a los puntos para ganar (aunque sea con el envido o la flor), termina la partida. Si nadie llegó, empieza una nueva ronda con el mazo mezclado y el reparto pasa al siguiente jugador. Los puntos de cada equipo se mantienen de una ronda a la otra.

En el **dos contra dos** juegan juntos el 1° y el 3° de la lista del lobby contra el 2° y el 4°, y se sientan salteados. Cualquiera de los dos jugadores del equipo puede responder un canto. Los puntos y el irse al mazo son de todo el equipo.

Las reglas completas están dentro del juego (botón “Reglas” o comando `reglas`) y en `src/main/resources/reglas.txt`.

## Reglas implementadas para situaciones específicas

- Los tantos y la flor los calcula el juego: anuncia quién ganó el envido y con cuánto (por ejemplo “Ana gana el envido con 27”). El que pierde no muestra los suyos. No se puede mentir en los tantos ni cantar flor sin tenerla, pero sí cantar envido o truco con cartas malas.
- El envido y la flor se cobran en el momento, querido o no. Si con eso un equipo llega a los puntos para ganar, gana la partida ahí mismo.
- El envido se canta una sola vez por ronda (toda la cadena de subidas cuenta como un solo envido). Solo se puede cantar en la primera baza, en tu turno y antes de tirar tu primera carta. Con el truco ya querido no se puede cantar envido.
- “El envido está primero”: si en la primera baza te cantan truco antes de tirar tu primera carta, podés responder cantando envido. Primero se juega el envido y después se responde el truco.
- Si se juega con flor y un jugador tiene flor, no puede cantar envido: tiene que cantar flor. Si se canta flor, se anula el envido. Si el equipo rival no tiene flor, el que la cantó se anota 3 puntos sin que haga falta responder.
- Si se juega sin flor y un jugador tiene tres cartas del mismo palo, canta los tantos de sus dos mejores cartas.
- Mientras hay un canto sin responder no se pueden tirar cartas ni cantar otra cosa (salvo el envido primero). Cuando se responde, el turno vuelve a quien estaba jugando.
- Irse al mazo antes de tirar tu primera carta y sin que nadie haya cantado nada le da 2 puntos al rival (1 por la ronda y 1 por el envido).
- Irse al mazo cuando te toca responder un truco es lo mismo que decir “no quiero”. Con un envido o una flor sin responder no te podés ir al mazo: primero hay que responderlo.
- En el 2 contra 2, si las cartas más altas de una baza son de dos compañeros, la baza la gana su equipo (no es parda).
- Falta envido querida: si los dos equipos están en malas, el que la gana gana la partida; si alguno está en buenas, suma lo que le falta al que va ganando para llegar a los puntos para ganar.
- No se juegan cartas tapadas: todas se tiran boca arriba.
- Nadie se pasa de los puntos para ganar: el equipo que llega queda justo en ese puntaje.
- Se juega con exactamente 2 jugadores conectados (1 contra 1) o 4 (2 contra 2), con nombres distintos. Mientras hay una partida en juego no entra nadie más.
- Guardar la partida la termina para todos. Después se puede seguir desde “Cargar partida”, con los mismos jugadores conectados.
- Si un jugador cierra su ventana en plena partida, la partida se guarda automáticamente y a los demás se les avisa que quedó suspendida. Si se apaga el servidor, la partida en curso también se guarda.
- Ranking: al terminar una partida, cada jugador del equipo ganador suma una partida ganada. El TOP 5 se ordena por partidas ganadas y, si empatan, por puntos.

## Cómo ejecutarlo

Requisitos: JDK 21. No hace falta instalar Maven (el proyecto trae el Maven Wrapper) ni la librería de la cátedra (está en la carpeta `repo/`).

1. Abrir la carpeta del proyecto en IntelliJ y elegir el JDK 21 como SDK.
2. Correr la configuración **Servidor**: elegir la IP y el puerto (8888 por defecto).
3. Correr la configuración **Cliente** una vez por jugador (2 o 4 veces). En cada uno elegir la IP de la PC, el puerto que propone, la IP y el puerto del servidor, y el nombre del jugador.
4. En el lobby elegir 1 contra 1 o 2 contra 2, los puntos, con o sin flor y la interfaz (gráfica o consola), y tocar “Iniciar partida”.

Desde una terminal: `./mvnw compile exec:java@servidor` para el servidor y `./mvnw javafx:run` para cada cliente.

**Qué IP elegir:** si todo corre en una sola PC, usar 127.0.0.1. Entre PCs distintas, el servidor y cada cliente tienen que elegir la IP de su placa de red (por ejemplo 192.168.x.x).

**Datos guardados:** el servidor guarda las partidas y el ranking en la carpeta `datos/`. Si no existe, la crea.

## Cómo se juega

- **Interfaz gráfica:** clic en una carta para tirarla y botones para los cantos. Los botones que no se pueden usar en ese momento aparecen deshabilitados. Se puede pasar a la consola en cualquier momento.
- **Interfaz de consola:**

| Comando | Qué hace |
| --- | --- |
| `j <pos>` | tirar la carta de esa posición (por ejemplo `j 2`) |
| `envido` / `real` / `falta` | cantar envido, real envido o falta envido |
| `flor` / `contraflor` / `resto` | cantos de la flor |
| `truco` | cantar truco, retruco o vale cuatro |
| `quiero` / `noquiero` | responder un canto |
| `mazo` | irse al mazo |
| `guardar` | guardar la partida |
| `reglas` | ver las reglas |
| `grafica` | pasar a la interfaz gráfica |
| `ayuda` | ver los comandos |

## Diagrama de clases :

Preview unavailable

<img width="5608" height="3210" alt="diagrama_clases_truco drawio" src="https://github.com/user-attachments/assets/b3aafaab-c085-4a53-a33a-e215a1a84d9e" />
