package Logica;

import java.awt.Color;
import java.awt.event.KeyEvent;

/**
 * Valores ajustables del juego en un solo lugar.
 *
 * <p>Cambia cualquier valor de aqui para personalizar el juego (tamano de la
 * ventana, velocidad, vida, dano, controles, imagenes, etc.) sin tocar la logica.</p>
 */
public final class Config {

    private Config() {
    }

    // ------------------------------------------------------------------
    // Ventana y render
    // ------------------------------------------------------------------
    public static final int SCREEN_WIDTH = 1270;
    public static final int SCREEN_HEIGHT = 740;
    public static final int SCALE = 1;

    // ------------------------------------------------------------------
    // Ritmo del juego (actualizaciones por segundo)
    // ------------------------------------------------------------------
    public static final int UPDATES_PER_SECOND = 60;

    // ------------------------------------------------------------------
    // Jugador
    // ------------------------------------------------------------------
    public static final int PLAYER_START_X = 0;
    public static final int PLAYER_START_Y = 0;
    public static final int PLAYER_SIZE = 61;
    public static final double PLAYER_SPEED = 3;
    public static final int PLAYER_ROTATION_STEP = 5;
    public static final long PLAYER_FIRE_COOLDOWN_MS = 250;
    public static final int PLAYER_HP = 100;
    public static final int PLAYER_DAMAGE_COOLDOWN_MS = 500;   // invulnerabilidad tras recibir dano
    public static final String PLAYER_SPRITE = "/Assets/player.png";

    // ------------------------------------------------------------------
    // Balas
    // ------------------------------------------------------------------
    public static final int BULLET_SIZE = 10;
    public static final double BULLET_SPEED = 20;
    public static final int BULLET_LIFETIME_SECONDS = 5;
    public static final int BULLET_DAMAGE = 5;
    public static final String BULLET_SPRITE = "/Assets/bullet.png";

    // A que distancia del centro del jugador sale la bala, hacia donde apunta.
    // 0 = justo en el centro; mas grande = mas al frente (boca del arma).
    public static final double BULLET_SPAWN_DISTANCE = 30;

    // -----------------------------------------------------------------
    // Enemigo normal
    // ------------------------------------------------------------------
    public static final int ENEMY_START_X = 150;
    public static final int ENEMY_START_Y = 150;
    public static final int ENEMY_SIZE = 61;
    public static final double ENEMY_SPEED = 1.8;
    public static final int ENEMY_HP = 25;
    public static final int ENEMY_CONTACT_DAMAGE = 10;
    public static final String ENEMY_SPRITE = "/Assets/enemy.png";

    // ------------------------------------------------------------------
    // Enemigo pesado (mas vida y mas lento, sprite distinto)
    // ------------------------------------------------------------------
    public static final int ENEMY_HEAVY_START_X = -200;
    public static final int ENEMY_HEAVY_START_Y = 150;
    public static final double ENEMY_HEAVY_SPEED = 1;
    public static final int ENEMY_HEAVY_HP = 75;
    public static final String ENEMY_HEAVY_SPRITE = "/Assets/enemyshield.png";

    // ------------------------------------------------------------------
    // Fondo
    // ------------------------------------------------------------------
    public static final int BACKGROUND_SCALE = 4;
    public static final String BACKGROUND_IMAGE = "/Assets/mapa.png";
    // El mapa se dibuja centrado en el origen (0,0). El jugador y los zombies no
    // pueden salirse de ese rectangulo. MAP_MARGIN acerca el limite hacia dentro
    // (util si el dibujo del mapa tiene un borde decorativo). 0 = borde exacto.
    public static final double MAP_MARGIN = 0;

    // ------------------------------------------------------------------
    // Efecto de dano (tinte rojo breve al recibir dano)
    // ------------------------------------------------------------------
    public static final int DAMAGE_FLASH_DURATION_MS = 150;   // cuanto dura el tinte
    public static final float DAMAGE_FLASH_ALPHA = 0.45f;     // 0 = nada, 1 = rojo puro
    public static final Color DAMAGE_FLASH_COLOR = new Color(97, 22, 22);

    // ------------------------------------------------------------------
    // Sonidos (placeholders .wav: reemplazalos por tus propios audios)
    // ------------------------------------------------------------------
    public static final boolean SOUND_ENABLED = true;         // interruptor general
    public static final String SOUND_ZOMBIE_RANDOM = "/Assets/Audio/zombie_random.wav";
    public static final String SOUND_ZOMBIE_HIT = "/Assets/Audio/zombie_hit.wav";
    public static final String SOUND_PLAYER_WALK = "/Assets/Audio/player_walk.wav";
    public static final String SOUND_PLAYER_HIT = "/Assets/Audio/player_hit.wav";
    public static final String SOUND_PLAYER_SHOOT = "/Assets/Audio/player_shoot.wav";
    public static final String SOUND_COMMON_DEAD = "/Assets/Audio/common_dead.wav";
    public static final long PLAYER_WALK_SOUND_INTERVAL_MS = 350;   // cada cuanto suena un paso al caminar
    public static final long ZOMBIE_RANDOM_SOUND_MIN_MS = 3000;    // sonido aleatorio de zombie: minimo
    public static final long ZOMBIE_RANDOM_SOUND_MAX_MS = 8000;    // sonido aleatorio de zombie: maximo

    // --- Sonido de disparo de cada arma (mismo orden que Arma.crearArmas) ---
    public static final String SOUND_SHOOT_PISTOLA = "/Assets/Audio/weapons/pistola.wav";
    public static final String SOUND_SHOOT_ESCOPETA = "/Assets/Audio/weapons/escopeta.wav";
    public static final String SOUND_SHOOT_RIFLE = "/Assets/Audio/weapons/rifle.wav";
    public static final String SOUND_SHOOT_AMETRALLADORA = "/Assets/Audio/weapons/ametralladora.wav";
    public static final String SOUND_SHOOT_FRANCOTIRADOR = "/Assets/Audio/weapons/francotirador.wav";

    // --- Sonidos de zombies: uno por tipo (golpe, muerte y gruñido ambiente) ---
    public static final String SOUND_ZOMBIE_NORMAL_HIT = "/Assets/Audio/zombies/normal_hit.wav";
    public static final String SOUND_ZOMBIE_NORMAL_DEAD = "/Assets/Audio/zombies/normal_dead.wav";
    public static final String SOUND_ZOMBIE_NORMAL_IDLE = "/Assets/Audio/zombies/normal_idle.wav";
    public static final String SOUND_ZOMBIE_PESADO_HIT = "/Assets/Audio/zombies/pesado_hit.wav";
    public static final String SOUND_ZOMBIE_PESADO_DEAD = "/Assets/Audio/zombies/pesado_dead.wav";
    public static final String SOUND_ZOMBIE_PESADO_IDLE = "/Assets/Audio/zombies/pesado_idle.wav";
    public static final String SOUND_ZOMBIE_RAPIDO_HIT = "/Assets/Audio/zombies/rapido_hit.wav";
    public static final String SOUND_ZOMBIE_RAPIDO_DEAD = "/Assets/Audio/zombies/rapido_dead.wav";
    public static final String SOUND_ZOMBIE_RAPIDO_IDLE = "/Assets/Audio/zombies/rapido_idle.wav";
    public static final String SOUND_ZOMBIE_TANQUE_HIT = "/Assets/Audio/zombies/tanque_hit.wav";
    public static final String SOUND_ZOMBIE_TANQUE_DEAD = "/Assets/Audio/zombies/tanque_dead.wav";
    public static final String SOUND_ZOMBIE_TANQUE_IDLE = "/Assets/Audio/zombies/tanque_idle.wav";
    public static final String SOUND_MINIBOSS_1_HIT = "/Assets/Audio/zombies/miniboss_1_hit.wav";
    public static final String SOUND_MINIBOSS_1_DEAD = "/Assets/Audio/zombies/miniboss_1_dead.wav";
    public static final String SOUND_MINIBOSS_1_IDLE = "/Assets/Audio/zombies/miniboss_1_idle.wav";
    public static final String SOUND_MINIBOSS_2_HIT = "/Assets/Audio/zombies/miniboss_2_hit.wav";
    public static final String SOUND_MINIBOSS_2_DEAD = "/Assets/Audio/zombies/miniboss_2_dead.wav";
    public static final String SOUND_MINIBOSS_2_IDLE = "/Assets/Audio/zombies/miniboss_2_idle.wav";
    public static final String SOUND_MINIBOSS_3_HIT = "/Assets/Audio/zombies/miniboss_3_hit.wav";
    public static final String SOUND_MINIBOSS_3_DEAD = "/Assets/Audio/zombies/miniboss_3_dead.wav";
    public static final String SOUND_MINIBOSS_3_IDLE = "/Assets/Audio/zombies/miniboss_3_idle.wav";

    // --- Sonidos de los zombies nuevos (agarrador, tirador, fantasma) ---
    public static final String SOUND_ZOMBIE_AGARRADOR_HIT = "/Assets/Audio/zombies/agarrador_hit.wav";
    public static final String SOUND_ZOMBIE_AGARRADOR_DEAD = "/Assets/Audio/zombies/agarrador_dead.wav";
    public static final String SOUND_ZOMBIE_AGARRADOR_IDLE = "/Assets/Audio/zombies/agarrador_idle.wav";
    public static final String SOUND_ZOMBIE_TIRADOR_HIT = "/Assets/Audio/zombies/tirador_hit.wav";
    public static final String SOUND_ZOMBIE_TIRADOR_DEAD = "/Assets/Audio/zombies/tirador_dead.wav";
    public static final String SOUND_ZOMBIE_TIRADOR_IDLE = "/Assets/Audio/zombies/tirador_idle.wav";
    public static final String SOUND_ZOMBIE_FANTASMA_HIT = "/Assets/Audio/zombies/fantasma_hit.wav";
    public static final String SOUND_ZOMBIE_FANTASMA_DEAD = "/Assets/Audio/zombies/fantasma_dead.wav";
    public static final String SOUND_ZOMBIE_FANTASMA_IDLE = "/Assets/Audio/zombies/fantasma_idle.wav";

    // --- Sonidos de los ataques de los minibosses y del agarron ---
    public static final String SOUND_BRUTO_EMBESTIDA = "/Assets/Audio/bruto_embestida.wav";
    public static final String SOUND_BRUTO_ONDA = "/Assets/Audio/bruto_onda.wav";
    public static final String SOUND_BRUTO_RUGIDO = "/Assets/Audio/bruto_rugido.wav";
    public static final String SOUND_ESCUPIDOR_ESCUPE = "/Assets/Audio/escupidor_escupe.wav";
    public static final String SOUND_REY_INVOCA = "/Assets/Audio/rey_invoca.wav";
    public static final String SOUND_REY_PULSO = "/Assets/Audio/rey_pulso.wav";
    public static final String SOUND_REY_TELEPORT = "/Assets/Audio/rey_teleport.wav";
    public static final String SOUND_ZOMBIE_GRAB = "/Assets/Audio/zombie_grab.wav";

    // --- Helicoptero (tienda): al aterrizar, rotor mientras esta en el suelo y
    //     al irse ---
    public static final String SOUND_HELI_LLEGADA = "/Assets/Audio/heli_llegada.wav";
    public static final String SOUND_HELI_AMBIENTE = "/Assets/Audio/heli_ambiente.wav";
    public static final String SOUND_HELI_SALIDA = "/Assets/Audio/heli_salida.wav";
    public static final long HELI_SOUND_INTERVAL_MS = 1800;   // rotor mientras esta aterrizado

    // --- Tienda ---
    public static final String SOUND_TIENDA_ABRIR = "/Assets/Audio/tienda_abrir.wav";
    public static final String SOUND_TIENDA_CERRAR = "/Assets/Audio/tienda_cerrar.wav";
    public static final String SOUND_TIENDA_COMPRAR = "/Assets/Audio/tienda_comprar.wav";

    // ------------------------------------------------------------------
    // Barra de vida (HUD)
    // ------------------------------------------------------------------
    public static final String HEALTHBAR_SPRITE = "/Assets/healthbar.png";
    public static final int HEALTHBAR_X = 20;        // posicion en pantalla (arriba-izquierda)
    public static final int HEALTHBAR_Y = 20;
    public static final double HEALTHBAR_SCALE = 2;  // 1 = tamano original del sprite (88x22)
    public static final Color HEALTHBAR_FILL_COLOR = new Color(190, 40, 40);  // relleno de la vida

    // ------------------------------------------------------------------
    // Controles (cada accion acepta dos teclas)
    // ------------------------------------------------------------------
    public static final int KEY_ROTATE_LEFT = KeyEvent.VK_A;
    public static final int KEY_ROTATE_LEFT_ALT = KeyEvent.VK_LEFT;
    public static final int KEY_ROTATE_RIGHT = KeyEvent.VK_D;
    public static final int KEY_ROTATE_RIGHT_ALT = KeyEvent.VK_RIGHT;
    public static final int KEY_MOVE_UP = KeyEvent.VK_W;
    public static final int KEY_MOVE_UP_ALT = KeyEvent.VK_UP;
    public static final int KEY_MOVE_DOWN = KeyEvent.VK_S;
    public static final int KEY_MOVE_DOWN_ALT = KeyEvent.VK_DOWN;
    public static final int KEY_FIRE = KeyEvent.VK_SPACE;
    public static final int KEY_DASH = KeyEvent.VK_SHIFT;
    public static final int KEY_RELOAD = KeyEvent.VK_R;
    public static final int KEY_INTERACT = KeyEvent.VK_E;
    public static final int KEY_MINE = KeyEvent.VK_F;
    public static final int KEY_CONTINUE = KeyEvent.VK_ENTER;
    // Alterna entre las 2 armas que lleva el jugador (tambien cambia la ranura
    // activa mientras la tienda esta abierta)
    public static final int KEY_SWITCH_WEAPON = KeyEvent.VK_Q;

    // ------------------------------------------------------------------
    // Enemigos (puntos y variantes)
    // ------------------------------------------------------------------
    public static final int ENEMY_POINTS = 6;
    public static final int ENEMY_HEAVY_CONTACT_DAMAGE = 14;
    public static final int ENEMY_HEAVY_POINTS = 15;

    // Zombie rapido
    public static final String ZOMBIE_FAST_SPRITE = "/Assets/zombie_runner.png";
    public static final int ZOMBIE_FAST_HP = 15;
    public static final double ZOMBIE_FAST_SPEED = 2.7;
    public static final int ZOMBIE_FAST_CONTACT_DAMAGE = 6;
    public static final int ZOMBIE_FAST_POINTS = 15;

    // Zombie tanque (frena al jugador al tocarlo)
    public static final String ZOMBIE_TANK_SPRITE = "/Assets/zombie_tank.png";
    public static final int ZOMBIE_TANK_HP = 80;
    public static final double ZOMBIE_TANK_SPEED = 1;
    public static final int ZOMBIE_TANK_CONTACT_DAMAGE = 18;
    public static final int ZOMBIE_TANK_POINTS = 25;
    public static final int ZOMBIE_TANK_SIZE = 79;
    public static final long ZOMBIE_TANK_SLOW_MS = 900;

    // Minibosses (3, distintos). Sus numeros base estan reforzados +50% de vida
    // y +25% de dano (ver los valores ya multiplicados mas abajo).
    public static final int MINIBOSS_SIZE = 200;
    public static final int MINIBOSS_POINTS = 100;
    public static final String MINIBOSS_1_SPRITE = "/Assets/miniboss_1.png";
    public static final int MINIBOSS_1_HP = 2025;              // 350 x 1.5
    public static final double MINIBOSS_1_SPEED = 0.9;
    public static final int MINIBOSS_1_CONTACT_DAMAGE = 28;   // 22 x 1.25
    public static final String MINIBOSS_2_SPRITE = "/Assets/miniboss_2.png";
    public static final int MINIBOSS_2_HP = 1390;              // 260 x 1.5
    public static final double MINIBOSS_2_SPEED = 1.1;
    public static final int MINIBOSS_2_CONTACT_DAMAGE = 23;   // 18 x 1.25
    public static final String MINIBOSS_3_SPRITE = "/Assets/miniboss_3.png";
    public static final int MINIBOSS_3_HP = 3050;              // 500 x 1.5
    public static final double MINIBOSS_3_SPEED = 1;
    public static final int MINIBOSS_3_CONTACT_DAMAGE = 38;   // 30 x 1.25

    // ------------------------------------------------------------------
    // Ataques de los minibosses
    // ------------------------------------------------------------------
    // Bruto: telegrafia, embestida en linea recta y salto con onda expansiva
    public static final double BRUTO_ATTACK_RANGE = 820;      // distancia a la que decide atacar
    public static final long BRUTO_ATTACK_COOLDOWN_MS = 4200; // espera entre ataques
    public static final long BRUTO_TELEGRAPH_MS = 600;        // aviso antes de embestir
    public static final double BRUTO_CHARGE_SPEED = 9.0;      // velocidad de la embestida
    public static final long BRUTO_CHARGE_MS = 520;           // duracion de la embestida
    public static final int BRUTO_CHARGE_DAMAGE = 26;         // dano al tocar mientras embiste
    public static final long BRUTO_JUMP_MS = 380;             // mitad del salto (subida o bajada)
    public static final double BRUTO_JUMP_HEIGHT = 70;        // altura visual del salto
    public static final double BRUTO_WAVE_RADIUS = 200;       // radio de la onda al aterrizar
    public static final int BRUTO_WAVE_DAMAGE = 20;           // dano de la onda
    public static final long BRUTO_WAVE_MS = 480;             // lo que dura el anillo visible

    // --- Habilidades extra del Bruto ---
    public static final int BRUTO_EMBESTIDAS = 2;             // embestidas seguidas antes del salto
    public static final long BRUTO_ROAR_MS = 700;             // duracion del rugido (se queda quieto)
    public static final long BRUTO_ROAR_COOLDOWN_MS = 9000;   // espera entre rugidos
    public static final int BRUTO_ROAR_INVOCA = 2;            // zombies que invoca el rugido
    public static final int BRUTO_ROAR_CURA = 60;             // vida que se cura al rugir
    public static final int BRUTO_DEBRIS_COUNT = 8;           // escombros radiales al aterrizar
    public static final int BRUTO_DEBRIS_DAMAGE = 10;         // dano de cada escombro
    public static final double BRUTO_DEBRIS_SPEED = 4.2;      // velocidad de los escombros
    public static final long BRUTO_DEBRIS_MS = 900;           // vida de cada escombro

    // Escupidor: el proyectil deja una charca en el suelo
    public static final String ENEMY_SPIT_SPRITE = "/Assets/escupitajo.png";
    public static final String CHARCA_SPRITE = "/Assets/charca.png";
    public static final int CHARCA_SIZE = 70;
    public static final long CHARCA_DURATION_MS = 4000;       // cuanto dura la charca
    public static final int CHARCA_DAMAGE = 4;                // dano por impacto (con el cooldown del jugador)

    // --- Habilidades extra del Escupidor ---
    // Rafaga: en cada disparo lanza varios escupitajos en abanico
    public static final int ESCUPIDOR_RAFAGA = 3;             // escupitajos por disparo
    public static final double ESCUPIDOR_RAFAGA_ABANICO = 11; // grados entre escupitajos del abanico
    // Bomba: escupitajo que al caer deja una explosion grande (charca danina)
    public static final long ESCUPIDOR_BOMBA_COOLDOWN_MS = 7000;
    public static final int ESCUPIDOR_BOMBA_SIZE = 140;       // radio de la explosion
    public static final int ESCUPIDOR_BOMBA_DAMAGE = 20;      // dano de la explosion
    public static final long ESCUPIDOR_BOMBA_DURACION_MS = 3200;
    // Nube de acido: charca gaseosa que ralentiza y dana poco a poco
    public static final long ESCUPIDOR_NUBE_COOLDOWN_MS = 9000;
    public static final int ESCUPIDOR_NUBE_SIZE = 170;
    public static final int ESCUPIDOR_NUBE_DAMAGE = 6;
    public static final double ESCUPIDOR_NUBE_FACTOR = 0.55;  // ralentizacion dentro de la nube
    public static final long ESCUPIDOR_NUBE_SLOW_MS = 400;    // se refresca mientras estas dentro
    public static final long ESCUPIDOR_NUBE_DURACION_MS = 5000;

    // Rey: invoca refuerzos, ralentiza en area, se teletransporta y hace llover
    public static final long REY_SUMMON_INTERVAL_MS = 4000;   // cada cuanto invoca (mas rapido que antes)
    public static final int REY_MAX_ZOMBIES = 6;              // maximo de zombies invocados vivos
    public static final long REY_PULSE_INTERVAL_MS = 5000;    // cada cuanto lanza el pulso
    public static final double REY_PULSE_RADIUS = 300;        // radio del pulso
    public static final double REY_PULSE_FACTOR = 0.5;        // factor de ralentizacion (0.5 = mitad)
    public static final long REY_PULSE_MS = 1500;             // cuanto dura la ralentizacion
    public static final long REY_PULSE_WAVE_MS = 500;         // lo que dura el anillo visible

    // --- Habilidades extra del Rey ---
    // Aura continua: ralentiza al jugador mientras este cerca (se refresca sola)
    public static final double REY_AURA_RADIUS = 270;
    public static final double REY_AURA_FACTOR = 0.6;
    public static final long REY_AURA_SLOW_MS = 350;
    // Teletransporte + lluvia de proyectiles alrededor del jugador
    public static final long REY_TELEPORT_COOLDOWN_MS = 8000;
    public static final double REY_TELEPORT_DIST_MIN = 240;   // distancia a la que reaparece
    public static final double REY_TELEPORT_DIST_MAX = 340;
    public static final int REY_LLUVIA_TOTAL = 12;            // proyectiles de la lluvia
    public static final long REY_LLUVIA_MS = 1600;            // se reparten a lo largo de este tiempo
    public static final int REY_LLUVIA_DAMAGE = 10;
    public static final double REY_LLUVIA_RADIO = 260;        // radio alrededor del jugador
    // Invocacion de emergencia: al bajar de la mitad de la vida invoca de golpe
    public static final double REY_EMERGENCIA_UMBRAL = 0.5;
    public static final int REY_EMERGENCIA_INVOCA = 3;

    // Onda expansiva (sprite placeholder)
    public static final String ONDA_SPRITE = "/Assets/onda.png";
    // Aviso de la embestida del Bruto (sprite) y escombros del salto
    public static final String BRUTO_TELEGRAPH_SPRITE = "/Assets/aviso_bruto.png";
    public static final String BRUTO_DEBRIS_SPRITE = "/Assets/escombro.png";
    // Bomba y nube de acido del Escupidor
    public static final String BOMBA_ACIDO_SPRITE = "/Assets/bomba_acido.png";
    public static final String NUBE_ACIDO_SPRITE = "/Assets/nube_acido.png";

    // ------------------------------------------------------------------
    // Nuevos zombies
    // ------------------------------------------------------------------
    // Zombie agarrador: se lanza y agarra al jugador (zafarse alternando A/D)
    public static final String ZOMBIE_GRABBER_SPRITE = "/Assets/zombie_grabber.png";
    public static final int ZOMBIE_GRABBER_HP = 40;
    public static final double ZOMBIE_GRABBER_SPEED = 1.3;
    public static final int ZOMBIE_GRABBER_CONTACT_DAMAGE = 8;
    public static final int ZOMBIE_GRABBER_POINTS = 20;
    public static final double GRAB_LUNGE_RANGE = 260;        // distancia desde la que se lanza
    public static final double GRAB_LUNGE_MULT = 3.2;         // multiplicador de velocidad del lanzamiento
    public static final long GRAB_LUNGE_MS = 420;             // duracion del lanzamiento
    public static final long GRAB_COOLDOWN_MS = 4000;         // espera entre agarres
    public static final long GRAB_TIME_MS = 3000;             // tiempo para zafarse
    public static final int GRAB_PRESSES = 15;                // alternancias A/D necesarias
    public static final int GRAB_FAIL_DAMAGE = 15;            // dano si no te zafas a tiempo
    // Tiempo de inmunidad del jugador tras zafarse (o que lo suelten): durante
    // este rato ningun agarrador puede volver a agarrarlo, de modo que se puede
    // escapar antes de que otro lo atrape.
    public static final long PLAYER_GRAB_IMMUNITY_MS = 4000;

    // Zombie tirador: dispara como el escupidor pero sin dejar charca
    public static final String ZOMBIE_SHOOTER_SPRITE = "/Assets/zombie_shooter.png";
    public static final int ZOMBIE_SHOOTER_HP = 30;
    public static final double ZOMBIE_SHOOTER_SPEED = 1.1;
    public static final int ZOMBIE_SHOOTER_CONTACT_DAMAGE = 8;
    public static final int ZOMBIE_SHOOTER_POINTS = 20;

    // Zombie fantasma: se vuelve semi-transparente a intervalos (sigue recibiendo dano)
    public static final String ZOMBIE_GHOST_SPRITE = "/Assets/zombie_ghost.png";
    public static final int ZOMBIE_GHOST_HP = 35;
    public static final double ZOMBIE_GHOST_SPEED = 1.5;
    public static final int ZOMBIE_GHOST_CONTACT_DAMAGE = 9;
    public static final int ZOMBIE_GHOST_POINTS = 20;
    public static final long FANTASMA_INTERVAL_MS = 1600;     // cambia de estado cada X
    public static final float FANTASMA_ALPHA = 0.35f;         // opacidad cuando es transparente

    // ------------------------------------------------------------------
    // Oleadas
    // ------------------------------------------------------------------
    public static final long ROUND_SPAWN_INTERVAL_MS = 700;
    public static final int ROUND_BONUS_POINTS = 50;
    public static final int MINIBOSS_EVERY = 5;
    public static final double SPAWN_RADIUS_MIN = 520;
    public static final double SPAWN_RADIUS_MAX = 780;

    // --- Spawn rate de cada zombie ---
    // Cuanto mas peso, mas probable es que salga (es relativo: NO tienen que
    // sumar 1). Un tipo solo puede aparecer a partir de su ronda minima.
    // El indice de ambas tablas es el mismo:
    //   0 normal, 1 rapido, 2 pesado, 3 agarrador, 4 tirador, 5 tanque, 6 fantasma
    // (ver TipoZombie.spawn(i)). Ajusta los pesos/rondas a tu gusto.
    public static final double[] ZOMBIE_SPAWN_PESO = {0.30, 0.22, 0.16, 0.10, 0.08, 0.08, 0.06};
    public static final int[] ZOMBIE_SPAWN_RONDA_MIN = {1, 2, 3, 3, 4, 5, 6};

    // ------------------------------------------------------------------
    // Municion y recarga
    // ------------------------------------------------------------------
    public static final int PLAYER_MAG_SIZE = 30;
    public static final long PLAYER_RELOAD_MS = 1200;
    public static final boolean AUTO_RELOAD = true;

    // ------------------------------------------------------------------
    // Dash (habilidad de Movilidad)
    // ------------------------------------------------------------------
    public static final long DASH_DURATION_MS = 160;
    public static final long DASH_COOLDOWN_MS = 1500;
    public static final double DASH_SPEED_MULT = 4.5;

    // ------------------------------------------------------------------
    // Vision (linterna)
    // ------------------------------------------------------------------
    // Ponlo a true para activar el efecto de oscuridad alrededor del jugador
    // (la habilidad "Linterna" amplia el radio). Por defecto esta apagado para
    // no cambiar el aspecto del mapa.
    public static final boolean VISION_ENABLED = false;
    public static final double VISION_RADIUS = 420;

    // ------------------------------------------------------------------
    // Regeneracion
    // ------------------------------------------------------------------
    public static final int PLAYER_REGEN_PER_SEC = 1;
    public static final long PLAYER_REGEN_COMBAT_DELAY_MS = 3000;

    // ------------------------------------------------------------------
    // Aliados y utilidades
    // ------------------------------------------------------------------
    public static final String DOG_SPRITE = "/Assets/dog.png";
    public static final int DOG_SIZE = 40;
    public static final double DOG_SPEED = 4.0;
    public static final int DOG_DAMAGE = 15;
    public static final long DOG_HIT_COOLDOWN_MS = 500;
    public static final double DOG_AGGRO = 320;

    // La torreta se dibuja con dos sprites: la base (que NO gira) y el canon
    // (que si gira hacia el objetivo). TURRET_SPRITE se usa solo como respaldo
    // si faltan los dos anteriores.
    public static final String TURRET_SPRITE = "/Assets/turret.png";
    public static final String TURRET_BASE_SPRITE = "/Assets/turret_base.png";
    public static final String TURRET_CANON_SPRITE = "/Assets/turret_canon.png";
    public static final int TURRET_SIZE = 44;
    public static final double TURRET_RANGE = 430;
    public static final long TURRET_FIRE_MS = 600;
    public static final int TURRET_DAMAGE = 15;
    public static final int TURRET_EVERY_ROUNDS = 3;

    public static final String MINE_SPRITE = "/Assets/mine.png";
    public static final int MINE_SIZE = 30;
    public static final int MINE_DAMAGE = 60;
    public static final double MINE_RADIUS = 90;

    // ------------------------------------------------------------------
    // Proyectiles enemigos (zombie tirador y miniboss escupidor)
    // ------------------------------------------------------------------
    public static final int ENEMY_BULLET_SIZE = 14;
    public static final double ENEMY_BULLET_SPEED = 7;
    public static final int ENEMY_BULLET_DAMAGE = 12;
    public static final long ENEMY_SHOOT_INTERVAL_MS = 1600;
    public static final long ENEMY_BULLET_LIFETIME_MS = 4000;   // cuanto dura un proyectil enemigo
    // Sprite del proyectil enemigo simple (zombie tirador). El escupidor usa
    // ENEMY_SPIT_SPRITE y la bomba BOMBA_ACIDO_SPRITE.
    public static final String ENEMY_BULLET_SPRITE = "/Assets/proyectil_enemigo.png";

    // ------------------------------------------------------------------
    // Tienda (helicoptero)
    // ------------------------------------------------------------------
    public static final String HELI_FRAME_0 = "/Assets/heli_0.png";
    public static final String HELI_FRAME_1 = "/Assets/heli_1.png";
    public static final int HELI_SIZE = 296;
    // Caja de colision del helicoptero: mas pequena que el sprite (que tiene
    // mucho espacio vacio). Que sea pequena es lo que deja acercarse para abrir
    // la tienda. Ajustala a tu gusto.
    public static final int HELI_COLLISION_SIZE = 170;
    public static final double HELI_OFFSET_X = 170;
    public static final double HELI_OFFSET_Y = 60;
    public static final long HELI_FRAME_MS = 180;
    // Distancia (desde el centro del jugador a la caja de colision del
    // helicoptero) para poder abrir la tienda.
    public static final double HELI_INTERACT_RADIUS = 150;
    // Animacion de descenso: aparece grande y transparente (como si bajara desde
    // la camara) y termina en su tamano/opacidad normales.
    public static final long HELI_DESCENT_DURATION_MS = 1200;
    public static final double HELI_DESCENT_SCALE = 2.6;
    public static final int SHOP_PRICE_HEAL = 40;
    public static final int SHOP_PRICE_AMMO = 20;
    public static final int SHOP_PRICE_MAXHP = 140;   // nerf: antes 80
    public static final int SHOP_PRICE_MINES = 30;
    public static final int SHOP_HEAL_AMOUNT = 50;
    public static final int SHOP_MAXHP_AMOUNT = 10;   // nerf: antes 20
    // Tope de vida maxima que se puede comprar por partida (sumando compras)
    public static final int SHOP_MAXHP_CAP = 100;     // +100 como maximo
    public static final int SHOP_MINES_AMOUNT = 2;

    // ------------------------------------------------------------------
    // Musica de fondo
    // ------------------------------------------------------------------
    // Placeholders .wav: 5 pistas para las rondas normales y 3 para los
    // minibosses. Reemplaza los archivos (o las rutas) por tu musica.
    public static final boolean MUSICA_ENABLED = true;
    public static final float MUSICA_VOLUMEN = 0.5f;   // 0.0 = silencio, 1.0 = maximo
    // Pista tranquila que suena durante el descanso entre rondas (tienda)
    public static final String MUSICA_DESCANSO = "/Assets/Audio/Music/descanso.wav";
    public static final String[] MUSICA_RONDAS = {
            "/Assets/Audio/Music/ronda_1.wav",
            "/Assets/Audio/Music/ronda_2.wav",
            "/Assets/Audio/Music/ronda_3.wav",
            "/Assets/Audio/Music/ronda_4.wav",
            "/Assets/Audio/Music/ronda_5.wav"
    };
    public static final String[] MUSICA_MINIBOSS = {
            "/Assets/Audio/Music/miniboss_1.wav",
            "/Assets/Audio/Music/miniboss_2.wav",
            "/Assets/Audio/Music/miniboss_3.wav"
    };

    // ------------------------------------------------------------------
    // Fuente del juego (todo el texto)
    // ------------------------------------------------------------------
    public static final String FUENTE_PATH = "/Assets/Fonts/KiwiSoda.ttf";

    // ------------------------------------------------------------------
    // Descanso entre rondas (tiempo de gracia)
    // ------------------------------------------------------------------
    // Al empezar la partida y al terminar cada ronda hay un descanso en el que
    // no salen zombies y aparece el helicoptero de la tienda.
    public static final long ROUND_GRACE_MS = 20000;

    // ------------------------------------------------------------------
    // Interfaz (sprites de la tienda y del arbol)
    // ------------------------------------------------------------------
    public static final String UI_PANEL = "/Assets/UI/panel.png";
    public static final String UI_BOTON = "/Assets/UI/boton.png";
    public static final String UI_BOTON_HOVER = "/Assets/UI/boton_hover.png";
    public static final String UI_NODO_LLENO = "/Assets/UI/nodo_lleno.png";
    public static final String UI_NODO_ANILLO = "/Assets/UI/nodo_anillo.png";
    public static final String UI_NODO_GLOW = "/Assets/UI/nodo_glow.png";
    public static final String UI_FONDO_ARBOL = "/Assets/UI/fondo_arbol.png";
    public static final int UI_PANEL_BORDE = 16;    // margen para el 9-slice
    public static final int UI_BOTON_BORDE = 16;

    // ------------------------------------------------------------------
    // Arbol de habilidades (estilo del diagrama)
    // ------------------------------------------------------------------
    public static final int TREE_NODE_RADIUS = 26;

    // ------------------------------------------------------------------
    // Records (ranking de mejores puntajes y mejores tiempos)
    // ------------------------------------------------------------------
    // Archivo de texto donde se guardan los records. La ruta es relativa al
    // directorio desde el que se ejecuta el juego. En el archivo se conservan
    // TODAS las partidas jugadas; en pantalla solo se muestra el ranking.
    public static final String RECORDS_PATH = "records.txt";
    // Cuantas mejores posiciones se muestran (el ranking visible)
    public static final int RECORDS_TOP = 3;

    // Textos de la pantalla de records (cambialos a tu gusto)
    public static final String MENU_RECORDS_TITULO = "RECORDS";
    public static final String MENU_RECORDS_PUNTAJE = "MEJOR PUNTAJE";
    public static final String MENU_RECORDS_TIEMPO = "MEJOR TIEMPO";
    public static final String MENU_RECORDS_VACIO = "Todavia no hay records. \u00a1Se el primero!";
    public static final String MENU_RECORDS_SIN_DATOS = "Sin registros";
    public static final String MENU_RECORDS_ANONIMO = "Anonimo";

    // ------------------------------------------------------------------
    // Menu principal y presentacion
    // ------------------------------------------------------------------
    // Secuencia de presentacion: "Hecho en Java" -> "creado por..." -> logo UAM.
    // Cada pantalla avanza sola tras MENU_INTRO_MS; tambien se salta con clic o
    // con cualquier tecla.
    public static final long MENU_INTRO_MS = 2600;

    // Imagenes del menu
    public static final String MENU_LOGO_JAVA = "/Assets/java_logo.png";
    public static final String MENU_LOGO_UAM = "/Assets/uam_logo.png";

    // Textos del menu y de la presentacion (cambialos a tu gusto)
    public static final String MENU_TITULO = "O.U.T.B.R.E.A.K";
    public static final String MENU_TEXTO_JAVA = "Hecho en Java";
    public static final String MENU_TEXTO_CREDITOS = "creado por: Jacobo Cardona y Yostin Daniel";
    public static final String MENU_TEXTO_UAM = "Tecnicas de Programacion";
    public static final String MENU_PISTA_CONTINUAR = "Haz clic o pulsa una tecla para continuar";

    public static final String MENU_BOTON_NUEVA = "Iniciar nueva partida";
    public static final String MENU_BOTON_INSTRUCCIONES = "Instrucciones";
    public static final String MENU_BOTON_RECORDS = "Records";
    public static final String MENU_BOTON_VOLVER = "Volver al menu";

    // Botones del arbol de habilidades
    public static final String ARBOL_BOTON_VOLVER = "Volver a jugar (Ronda 1)";
    public static final String ARBOL_BOTON_MENU = "Terminar run y volver al menu";

    // Pantalla de fin de partida (Game Over)
    public static final String GAMEOVER_TITULO = "GAME OVER";
    public static final String GAMEOVER_BOTON_MENU = "Volver al menu";
    public static final String GAMEOVER_NUEVO_RECORD = "\u00a1Nuevo record!";

    public static final String MENU_ETIQUETA_NOMBRE = "Nombre del jugador";
    public static final String MENU_NOMBRE_DEFECTO = "Jugador";
    public static final int MENU_NOMBRE_MAX = 14;

    // Instrucciones (una linea por renglon; cambialas a tu gusto)
    public static final String[] MENU_INSTRUCCIONES = {
            "OBJETIVO: sobrevive a las oleadas de zombies y sube tu Puntaje.",
            "",
            "Moverse:          W / ARRIBA y S / ABAJO",
            "Girar:            A / IZQUIERDA y D / DERECHA",
            "Disparar:         ESPACIO",
            "Recargar:         R",
            "Cambiar de arma:  Q (llevas 2 ranuras)",
            "Dash:             SHIFT (si lo desbloqueas)",
            "Poner mina:       F (si llevas minas)",
            "Abrir la tienda:  E junto al helicoptero, en el descanso",
            "",
            "En el arbol: haz clic en un nodo para comprarlo con tus puntos.",
            "'Volver a jugar' reinicia en la ronda 1 conservando puntos y habilidades.",
            "",
            "El Puntaje y el tiempo de juego solo sirven para batir records."
    };
}
