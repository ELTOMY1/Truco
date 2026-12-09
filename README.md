# Truco
TRUCO ARGENTINO

Alumno: Roldan Tomás

Legajo: 200924

OBJETIVO DEL JUEGO: El Truco es un juego de cartas españolas que se juega con la baraja de 40 cartas (sin 8 ni 9). Se juega uno contra uno o dos contra dos en equipos. Gana la partida el primer equipo que llega a los puntos para ganar. Al empezar la partida se elige si se juega a 30 puntos (15 "malas" y 15 "buenas") o a 15, y si se juega con flor o sin flor.

La partida se juega por RONDAS. En cada ronda se reparten 3 cartas a cada jugador. El que reparte va cambiando en cada ronda, y es "mano" el que está a su derecha, que juega primero. Cada ronda tiene hasta 3 bazas: en cada baza cada jugador tira una carta y gana la más alta según la jerarquía del Truco. El orden va del ancho de espada, ancho de basto, 7 de espada y 7 de oro, después los 3, los 2 y así hasta los 4. Si las cartas más altas valen lo mismo y son de equipos distintos, la baza es "parda". Gana la ronda el primero que gana 2 bazas, y las pardas se definen con las reglas tradicionales. Si las tres bazas son pardas, gana el mano.

Durante la ronda se pueden hacer cantos:

Envido (envido, real envido, falta envido): gana el que tiene más tantos. Los tantos son la suma de dos cartas del mismo palo más 20; las negras (10,11,12) valen 0.
Truco (truco, retruco, vale cuatro): sube lo que vale la ronda a 2, 3 o 4 puntos. Si no se quiere, el que cantó se lleva los puntos y la ronda termina. Solo puede subir el equipo que tiene "el quiero".
Flor (solo si se juega con flor): se canta cuando las tres cartas son del mismo palo. Vale 3 puntos, y se puede responder con contraflor o contraflor al resto.
Irse al mazo: el jugador abandona la ronda y el rival se lleva lo que vale la ronda en ese momento.

Sin truco, el que gana la ronda suma 1 punto. Cuando un equipo llega a los puntos para ganar (aunque sea con el envido o la flor), termina la partida. Si nadie llegó, empieza una nueva ronda con un mazo mezclado y el reparto pasa al siguiente jugador. Los puntos de cada equipo se mantienen de una ronda a la otra.

En el dos contra dos juegan juntos el 1° y el 3° de la lista del lobby contra el 2° y el 4°, y se sientan salteados. Cualquiera de los dos jugadores del equipo puede responder un canto. Los puntos y el irse al mazo son de todo el equipo.

REGLAS IMPLEMENTADAS PARA SITUACIONES ESPECÍFICAS

Los tantos y la flor los calcula el juego: anuncia quién ganó el envido y con cuánto (por ejemplo "Ana gana el envido con 27"). El que pierde no muestra los suyos. No se puede mentir en los tantos ni cantar flor sin tenerla, pero sí se puede cantar envido o truco con cartas malas.

El envido y la flor se cobran en el momento, querido o no. Si con eso un equipo llega a los puntos para ganar, gana la partida ahí mismo.

El envido se canta una sola vez por ronda (toda la cadena de subidas cuenta como un solo envido). Solo se puede cantar en la primera baza, en tu turno y antes de tirar tu primera carta. Con el truco ya querido no se puede cantar envido.

"El envido está primero": si en la primera baza te cantan truco antes de tirar tu primera carta, podés responder cantando envido. Primero se juega el envido y después se responde el truco.

Si se juega con flor y un jugador tiene flor, no puede cantar envido: tiene que cantar flor. Si se canta flor, se anula el envido. Si el equipo rival no tiene flor, el que la cantó se anota 3 puntos sin que haga falta responder.

Si se juega sin flor y un jugador tiene tres cartas del mismo palo, canta los tantos de sus dos mejores cartas.

Mientras hay un canto sin responder no se pueden tirar cartas ni cantar otra cosa (salvo el envido primero). Cuando se responde, el turno vuelve a quien estaba jugando.
Irse al mazo:
Si te vas antes de tirar tu primera carta y nadie cantó nada, el rival se lleva 2 puntos (1 por la ronda y 1 por el envido).

Si te vas cuando te toca responder un truco, es lo mismo que decir "no quiero".

Con un envido o una flor sin responder no te podés ir al mazo: primero hay que responderlo.

En el 2 contra 2, si las cartas más altas de una baza son de dos compañeros, la baza la gana su equipo (no es parda).

No se juegan cartas tapadas: todas se tiran boca arriba.

Nadie se pasa de los puntos para ganar: el equipo que llega queda justo en ese puntaje.

Guardar la partida, la termina para todos. Después se puede seguir desde "Cargar partida", con los mismos jugadores conectados.

Si un jugador cierra su ventana en plena partida, la partida se guarda automáticamente y a los demás se les avisa que quedó suspendida.
