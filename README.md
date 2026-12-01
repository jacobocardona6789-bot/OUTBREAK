O.U.T.B.R.E.A.K

Juego de acción y supervivencia contra zombies, hecho en Java para el curso de Técnicas de Programación de la Universidad Autónoma de Manizales (UAM).

¿De qué trata?

Controlas a un sobreviviente que debe resistir oleadas de zombies en un mapa visto desde arriba. Cada zombie que eliminas te da puntos, y con esos puntos puedes comprar armas, munición y mejoras para aguantar rondas cada vez más difíciles.

La partida funciona así:

	1. 	Rondas: en cada ronda aparecen más zombies que en la anterior.
	2. 	Descanso: entre rondas llega un helicóptero. Te acercas y pulsas E para abrir la tienda.
	3. 	Minibosses: cada 5 rondas aparece un jefe con ataques especiales.
	4. 	Final: al vencer al jefe de la ronda 15 termina la historia principal y empieza el modo infinito, donde sigues jugando mientras puedas.
	5. 	Game over: si mueres, tus puntos y habilidades del árbol se conservan, pero la partida vuelve a empezar desde la ronda 1.

Tu puntaje y tu tiempo de juego se guardan en la tabla de récords, con el nombre que escribas en el menú.

Controles

Acción	Tecla
Moverse	W / S o flechas arriba / abajo
Girar	A / D o flechas izquierda / derecha
Disparar	Espacio
Recargar	R
Cambiar de arma (2 ranuras)	Q
Dash (si lo desbloqueas)	Shift
Poner una mina (si tienes)	F
Abrir la tienda (junto al helicóptero)	E

Zombies

	•	Zombie normal: el básico, solo te persigue.
	•	Rápido: poca vida pero muy veloz.
	•	Blindado: lento y con mucha más vida.
	•	Tanque: grande, resistente y te ralentiza al tocarte.
	•	Agarrador: se lanza hacia ti y te atrapa; para zafarte debes alternar A y D.
	•	Tirador: te dispara desde lejos.
	•	Fantasma: se vuelve semitransparente por momentos.

Minibosses

	•	Bruto: embiste, salta y lanza ondas de choque.
	•	Escupidor: lanza escupitajos, bombas y nubes de ácido.
	•	Rey: invoca refuerzos, ralentiza con su aura y se teletransporta.

Armas

Arma	Característica
Pistola	Arma inicial, munición infinita
Escopeta	Dispara varias balas en abanico
Rifle	Equilibrado en daño y cadencia
Ametralladora	Dispara muy rápido, cargador grande
Francotirador	Mucho daño y sus balas atraviesan zombies

Las armas (excepto la pistola) se compran en la tienda y gastan munición de reserva.

Tienda y mejoras

	•	Tienda del helicóptero: curar vida, comprar munición, aumentar la vida máxima, comprar minas y comprar armas.
	•	Árbol de habilidades: se compra con puntos y tiene cinco ramas con mejoras de disparo, resistencia, movimiento, economía y equipo (por ejemplo balas perforantes, regeneración, dash, un perro compañero o una torreta automática). Las habilidades se conservan entre partidas.
	•	Powerups: los zombies pueden soltar al morir (con poca probabilidad) un objeto que detiene el tiempo, da un escudo temporal o aumenta el daño.

Cómo ejecutarlo

	1. 	Abre la carpeta src como proyecto en tu IDE de Java (por ejemplo IntelliJ IDEA).
	2. 	Asegúrate de que la carpeta Assets quede como recursos del proyecto (imágenes, sonidos y fuente).
	3. 	Ejecuta la clase Main del paquete Logic.

Estructura del proyecto

src/
├── Assets/   Imágenes, sonidos, música y fuente
├── Events/   Teclado, sonido y música
├── Logic/    Reglas del juego: rondas, armas, habilidades, récords y configuración
│   └── Entities/   Jugador, zombies, balas, minas, torreta, perro, helicóptero...
└── Visual/   Ventana, menú, tienda, árbol de habilidades y pantallas

Casi todos los valores del juego (vida, velocidad, daño, precios, controles) están en Logic/Config.java, por lo que se pueden ajustar sin tocar la lógica.

Integrantes

	•	Jacobo Cardona Marin
	•	Yostin Daniel Salazar Murillo

Universidad Autónoma de Manizales, Técnicas de Programación.

