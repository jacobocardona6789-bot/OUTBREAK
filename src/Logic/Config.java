package Logic;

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
    public static final int ENEMY_SIZE = 61;
    public static final double ENEMY_SPEED = 1.8;
    public static final int ENEMY_HP = 25;
    public static final int ENEMY_CONTACT_DAMAGE = 10;
    public static final String ENEMY_SPRITE = "/Assets/zombie.png";

    // ------------------------------------------------------------------
    // Enemigo pesado (mas vida y mas lento, sprite distinto)
    // ------------------------------------------------------------------
    public static final double ENEMY_HEAVY_SPEED = 1;
    public static final int ENEMY_HEAVY_HP = 75;
    public static final String ENEMY_HEAVY_SPRITE = "/Assets/zombie_heavy.png";

    // ------------------------------------------------------------------
    // Fondo
    // ------------------------------------------------------------------
    public static final int BACKGROUND_SCALE = 4;
    public static final String BACKGROUND_IMAGE = "/Assets/map.png";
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
    // Sonidos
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

    // --- Sonido de disparo de cada arma (mismo orden que Weapon.createWeapons) ---
    public static final String SOUND_SHOOT_PISTOL = "/Assets/Audio/weapons/pistol.wav";
    public static final String SOUND_SHOOT_SHOTGUN = "/Assets/Audio/weapons/shotgun.wav";
    public static final String SOUND_SHOOT_RIFLE = "/Assets/Audio/weapons/rifle.wav";
    public static final String SOUND_SHOOT_MACHINEGUN = "/Assets/Audio/weapons/machinegun.wav";
    public static final String SOUND_SHOOT_SNIPER = "/Assets/Audio/weapons/sniper.wav";

    // --- Sonidos de zombies: uno por tipo (golpe, muerte y gruñido ambiente) ---
    public static final String SOUND_ZOMBIE_NORMAL_HIT = "/Assets/Audio/zombies/normal_hit.wav";
    public static final String SOUND_ZOMBIE_NORMAL_DEAD = "/Assets/Audio/zombies/normal_dead.wav";
    public static final String SOUND_ZOMBIE_NORMAL_IDLE = "/Assets/Audio/zombies/normal_idle.wav";
    public static final String SOUND_ZOMBIE_HEAVY_HIT = "/Assets/Audio/zombies/heavy_hit.wav";
    public static final String SOUND_ZOMBIE_HEAVY_DEAD = "/Assets/Audio/zombies/heavy_dead.wav";
    public static final String SOUND_ZOMBIE_HEAVY_IDLE = "/Assets/Audio/zombies/heavy_idle.wav";
    public static final String SOUND_ZOMBIE_FAST_HIT = "/Assets/Audio/zombies/fast_hit.wav";
    public static final String SOUND_ZOMBIE_FAST_DEAD = "/Assets/Audio/zombies/fast_dead.wav";
    public static final String SOUND_ZOMBIE_FAST_IDLE = "/Assets/Audio/zombies/fast_idle.wav";
    public static final String SOUND_ZOMBIE_TANK_HIT = "/Assets/Audio/zombies/tank_hit.wav";
    public static final String SOUND_ZOMBIE_TANK_DEAD = "/Assets/Audio/zombies/tank_dead.wav";
    public static final String SOUND_ZOMBIE_TANK_IDLE = "/Assets/Audio/zombies/tank_idle.wav";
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
    public static final String SOUND_ZOMBIE_GRABBER_HIT = "/Assets/Audio/zombies/grabber_hit.wav";
    public static final String SOUND_ZOMBIE_GRABBER_DEAD = "/Assets/Audio/zombies/grabber_dead.wav";
    public static final String SOUND_ZOMBIE_GRABBER_IDLE = "/Assets/Audio/zombies/grabber_idle.wav";
    public static final String SOUND_ZOMBIE_SHOOTER_HIT = "/Assets/Audio/zombies/shooter_hit.wav";
    public static final String SOUND_ZOMBIE_SHOOTER_DEAD = "/Assets/Audio/zombies/shooter_dead.wav";
    public static final String SOUND_ZOMBIE_SHOOTER_IDLE = "/Assets/Audio/zombies/shooter_idle.wav";
    public static final String SOUND_ZOMBIE_GHOST_HIT = "/Assets/Audio/zombies/ghost_hit.wav";
    public static final String SOUND_ZOMBIE_GHOST_DEAD = "/Assets/Audio/zombies/ghost_dead.wav";
    public static final String SOUND_ZOMBIE_GHOST_IDLE = "/Assets/Audio/zombies/ghost_idle.wav";

    // --- Sonidos de los ataques de los minibosses y del agarron ---
    public static final String SOUND_BRUTE_CHARGE = "/Assets/Audio/brute_charge.wav";
    public static final String SOUND_BRUTE_WAVE = "/Assets/Audio/brute_wave.wav";
    public static final String SOUND_BRUTE_ROAR = "/Assets/Audio/brute_roar.wav";
    public static final String SOUND_SPITTER_SPIT = "/Assets/Audio/spitter_spit.wav";
    public static final String SOUND_KING_SUMMON = "/Assets/Audio/king_summon.wav";
    public static final String SOUND_KING_PULSE = "/Assets/Audio/king_pulse.wav";
    public static final String SOUND_KING_TELEPORT = "/Assets/Audio/king_teleport.wav";
    public static final String SOUND_ZOMBIE_GRAB = "/Assets/Audio/zombie_grab.wav";

    // --- Helicoptero (tienda): al aterrizar, rotor mientras esta en el suelo y
    //     al irse ---
    public static final String SOUND_HELI_ARRIVAL = "/Assets/Audio/heli_arrival.wav";
    public static final String SOUND_HELI_AMBIENTE = "/Assets/Audio/heli_ambient.wav";
    public static final String SOUND_HELI_EXIT = "/Assets/Audio/heli_departure.wav";
    public static final long HELI_SOUND_INTERVAL_MS = 1800;   // rotor mientras esta aterrizado

    // --- Tienda ---
    public static final String SOUND_SHOP_OPEN = "/Assets/Audio/shop_open.wav";
    public static final String SOUND_SHOP_CLOSE = "/Assets/Audio/shop_close.wav";
    public static final String SOUND_SHOP_BUY = "/Assets/Audio/shop_buy.wav";

    // ------------------------------------------------------------------
    // Barra de vida (HUD)
    // ------------------------------------------------------------------
    public static final String HEALTHBAR_SPRITE = "/Assets/healthbar.png";
    public static final int HEALTHBAR_X = 20;        // posicion en pantalla (arriba-izquierda)
    public static final int HEALTHBAR_Y = 20;
    public static final double HEALTHBAR_SCALE = 2;  // 1 = tamano original del sprite (88x22)
    public static final Color HEALTHBAR_FILL_COLOR = new Color(190, 40, 40);  // relleno de la vida

    // ------------------------------------------------------------------
    // Controles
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
    public static final double BRUTE_ATTACK_RANGE = 820;      // distancia a la que decide atacar
    public static final long BRUTE_ATTACK_COOLDOWN_MS = 4200; // espera entre ataques
    public static final long BRUTE_TELEGRAPH_MS = 600;        // aviso antes de embestir
    public static final double BRUTE_CHARGE_SPEED = 9.0;      // velocidad de la embestida
    public static final long BRUTE_CHARGE_MS = 520;           // duracion de la embestida
    public static final int BRUTE_CHARGE_DAMAGE = 26;         // dano al tocar mientras embiste
    public static final long BRUTE_JUMP_MS = 380;             // mitad del salto (subida o bajada)
    public static final double BRUTE_JUMP_HEIGHT = 70;        // altura visual del salto
    public static final double BRUTE_WAVE_RADIUS = 200;       // radio de la onda al aterrizar
    public static final int BRUTE_WAVE_DAMAGE = 20;           // dano de la onda
    public static final long BRUTE_WAVE_MS = 480;             // lo que dura el anillo visible

    // --- Habilidades extra del Bruto ---
    public static final int BRUTE_CHARGES = 2;             // embestidas seguidas antes del salto
    public static final long BRUTE_ROAR_MS = 700;             // duracion del rugido (se queda quieto)
    public static final long BRUTE_ROAR_COOLDOWN_MS = 9000;   // espera entre rugidos
    public static final int BRUTE_ROAR_SUMMON = 2;            // zombies que invoca el rugido
    public static final int BRUTE_ROAR_HEAL = 60;             // vida que se cura al rugir
    public static final int BRUTE_DEBRIS_COUNT = 8;           // escombros radiales al aterrizar
    public static final int BRUTE_DEBRIS_DAMAGE = 10;         // dano de cada escombro
    public static final double BRUTE_DEBRIS_SPEED = 4.2;      // velocidad de los escombros
    public static final long BRUTE_DEBRIS_MS = 900;           // vida de cada escombro

    // Escupidor: el proyectil deja una charca en el suelo
    public static final String ENEMY_SPIT_SPRITE = "/Assets/spit.png";
    public static final String PUDDLE_SPRITE = "/Assets/puddle.png";
    public static final int PUDDLE_SIZE = 70;
    public static final long PUDDLE_DURATION_MS = 4000;       // cuanto dura la charca
    public static final int PUDDLE_DAMAGE = 4;                // dano por impacto (con el cooldown del jugador)

    // --- Habilidades extra del Escupidor ---
    // Rafaga: en cada disparo lanza varios escupitajos en abanico
    public static final int SPITTER_BURST = 3;             // escupitajos por disparo
    public static final double SPITTER_BURST_FAN = 11; // grados entre escupitajos del abanico
    // Bomba: escupitajo que al caer deja una explosion grande (charca danina)
    public static final long SPITTER_BOMB_COOLDOWN_MS = 7000;
    public static final int SPITTER_BOMB_SIZE = 140;       // radio de la explosion
    public static final int SPITTER_BOMB_DAMAGE = 20;      // dano de la explosion
    public static final long SPITTER_BOMB_DURATION_MS = 3200;
    // Nube de acido: charca gaseosa que ralentiza y dana poco a poco
    public static final long SPITTER_CLOUD_COOLDOWN_MS = 9000;
    public static final int SPITTER_CLOUD_SIZE = 170;
    public static final int SPITTER_CLOUD_DAMAGE = 6;
    public static final double SPITTER_CLOUD_FACTOR = 0.55;  // ralentizacion dentro de la nube
    public static final long SPITTER_CLOUD_SLOW_MS = 400;    // se refresca mientras estas dentro
    public static final long SPITTER_CLOUD_DURATION_MS = 5000;

    // Rey: invoca refuerzos, ralentiza en area, se teletransporta y hace llover
    public static final long KING_SUMMON_INTERVAL_MS = 4000;   // cada cuanto invoca (mas rapido que antes)
    public static final int KING_MAX_ZOMBIES = 6;              // maximo de zombies invocados vivos
    public static final long KING_PULSE_INTERVAL_MS = 5000;    // cada cuanto lanza el pulso
    public static final double KING_PULSE_RADIUS = 300;        // radio del pulso
    public static final double KING_PULSE_FACTOR = 0.5;        // factor de ralentizacion (0.5 = mitad)
    public static final long KING_PULSE_MS = 1500;             // cuanto dura la ralentizacion
    public static final long KING_PULSE_WAVE_MS = 500;         // lo que dura el anillo visible

    // --- Habilidades extra del Rey ---
    // Aura continua: ralentiza al jugador mientras este cerca (se refresca sola)
    public static final double KING_AURA_RADIUS = 270;
    public static final double KING_AURA_FACTOR = 0.6;
    public static final long KING_AURA_SLOW_MS = 350;
    // Teletransporte + lluvia de proyectiles alrededor del jugador
    public static final long KING_TELEPORT_COOLDOWN_MS = 8000;
    public static final double KING_TELEPORT_DIST_MIN = 240;   // distancia a la que reaparece
    public static final double KING_TELEPORT_DIST_MAX = 340;
    public static final int KING_RAIN_TOTAL = 12;            // proyectiles de la lluvia
    public static final long KING_RAIN_MS = 1600;            // se reparten a lo largo de este tiempo
    public static final int KING_RAIN_DAMAGE = 10;
    public static final double KING_RAIN_RADIUS = 260;        // radio alrededor del jugador
    // Invocacion de emergencia: al bajar de la mitad de la vida invoca de golpe
    public static final double KING_EMERGENCY_THRESHOLD = 0.5;
    public static final int KING_EMERGENCY_SUMMON = 3;

    // Onda expansiva de la embestida del Bruto
    public static final String WAVE_SPRITE = "/Assets/wave.png";
    // Aviso de la embestida del Bruto (sprite) y escombros del salto
    public static final String BRUTE_TELEGRAPH_SPRITE = "/Assets/brute_warning.png";
    public static final String BRUTE_DEBRIS_SPRITE = "/Assets/debris.png";
    // Bomba y nube de acido del Escupidor
    public static final String ACID_BOMB_SPRITE = "/Assets/acid_bomb.png";
    public static final String ACID_CLOUD_SPRITE = "/Assets/acid_cloud.png";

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
    public static final long GHOST_INTERVAL_MS = 1600;     // cambia de estado cada X
    public static final float GHOST_ALPHA = 0.35f;         // opacidad cuando es transparente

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
    // (ver ZombieType.spawn(i)). Ajusta los pesos/rondas a tu gusto.
    public static final double[] ZOMBIE_SPAWN_WEIGHT = {0.30, 0.22, 0.16, 0.10, 0.08, 0.08, 0.06};
    public static final int[] ZOMBIE_SPAWN_ROUND_MIN = {1, 2, 3, 3, 4, 5, 6};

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
    public static final String TURRET_CANNON_SPRITE = "/Assets/turret_cannon.png";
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
    public static final String ENEMY_BULLET_SPRITE = "/Assets/enemy_projectile.png";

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
    // Powerups (drops de zombies)
    // ------------------------------------------------------------------
    // Probabilidad de que un zombie suelte un powerup al morir. El tipo se
    // elige al azar entre los tres (tiempo, escudo y dano x1.5).
    public static final double POWERUP_DROP_CHANCE = 0.01;
    public static final int POWERUP_SIZE = 38;
    public static final long POWERUP_LIFETIME_MS = 20000;

    // Duraciones de cada efecto
    public static final long POWERUP_TIME_STOP_MS = 4000;
    public static final long POWERUP_SHIELD_MS = 6000;
    public static final long POWERUP_DAMAGE_MS = 8000;
    public static final double POWERUP_DAMAGE_MULT = 1.5;

    // Efectos visuales
    public static final long POWERUP_TIME_FLASH_MS = 220;
    public static final long POWERUP_DAMAGE_BLINK_MS = 120;
    public static final double POWERUP_SHIELD_VISUAL_SCALE = 2.1;
    public static final double POWERUP_SKULL_VISUAL_SCALE = 0.72;
    public static final Color POWERUP_SHIELD_TINT = new Color(20, 45, 120);
    public static final float POWERUP_SHIELD_TINT_ALPHA = 0.62f;
    public static final Color POWERUP_DAMAGE_TINT = new Color(255, 225, 40);
    public static final float POWERUP_DAMAGE_TINT_ALPHA = 0.55f;

    // Sprites de los pickups y de los efectos sobre el jugador
    public static final String POWERUP_TIME_SPRITE = "/Assets/Powerups/power_time.png";
    public static final String POWERUP_SHIELD_SPRITE = "/Assets/Powerups/power_shield.png";
    public static final String POWERUP_DAMAGE_SPRITE = "/Assets/Powerups/power_damage.png";
    public static final String POWERUP_SHIELD_OVERLAY = "/Assets/Powerups/shield_player.png";
    public static final String POWERUP_SKULL_OVERLAY = "/Assets/Powerups/skull_player.png";

    // Sonido al recoger cualquier powerup
    public static final String SOUND_POWERUP = "/Assets/Audio/powerup.wav";

    // ------------------------------------------------------------------
    // Musica de fondo
    // ------------------------------------------------------------------
    // Pistas .wav: 5 para las rondas normales y 3 para los minibosses.
    public static final boolean MUSIC_ENABLED = true;
    public static final float MUSIC_VOLUME = 0.5f;   // 0.0 = silencio, 1.0 = maximo
    // Pista tranquila que suena durante el descanso entre rondas (tienda)
    public static final String MUSIC_REST = "/Assets/Audio/Music/rest.wav";
    public static final String[] MUSIC_ROUNDS = {
            "/Assets/Audio/Music/round_1.wav",
            "/Assets/Audio/Music/round_2.wav",
            "/Assets/Audio/Music/round_3.wav",
            "/Assets/Audio/Music/round_4.wav",
            "/Assets/Audio/Music/round_5.wav"
    };
    public static final String[] MUSIC_MINIBOSS = {
            "/Assets/Audio/Music/miniboss_1.wav",
            "/Assets/Audio/Music/miniboss_2.wav",
            "/Assets/Audio/Music/miniboss_3.wav"
    };

    // ------------------------------------------------------------------
    // Fuente del juego (todo el texto)
    // ------------------------------------------------------------------
    public static final String FONT_PATH = "/Assets/Fonts/KiwiSoda.ttf";

    // ------------------------------------------------------------------
    // Descanso entre rondas (tiempo de gracia)
    // ------------------------------------------------------------------
    // Al empezar la partida y al terminar cada ronda hay un descanso en el que
    // no salen zombies y aparece el helicoptero de la tienda.
    public static final long ROUND_GRACE_MS = 20000;

    // ------------------------------------------------------------------
    // Fin de las rondas principales (modo infinito)
    // ------------------------------------------------------------------
    // Al vencer al boss de la ronda 15 se avisa de que las rondas principales
    // han terminado y el juego continua en modo infinito.
    public static final int ROUND_MAIN_END = 15;
    public static final long INFINITE_BANNER_MS = 7000;
    public static final String INFINITE_TITLE = "\u00a1HAS VENCIDO AL BOSS DE LA RONDA 15!";
    public static final String INFINITE_SUBTITLE = "Rondas principales completadas. Ahora empieza el MODO INFINITO.";
    public static final String SOUND_INFINITE = "/Assets/Audio/infinite_mode.wav";

    // ------------------------------------------------------------------
    // Interfaz (sprites de la tienda y del arbol)
    // ------------------------------------------------------------------
    public static final String UI_PANEL = "/Assets/UI/panel.png";
    public static final String UI_BUTTON = "/Assets/UI/button.png";
    public static final String UI_BUTTON_HOVER = "/Assets/UI/button_hover.png";
    public static final String UI_NODE_FILLED = "/Assets/UI/node_filled.png";
    public static final String UI_NODE_RING = "/Assets/UI/node_ring.png";
    public static final String UI_NODE_GLOW = "/Assets/UI/node_glow.png";
    public static final String UI_TREE_BACKGROUND = "/Assets/UI/tree_background.png";
    public static final int UI_PANEL_EDGE = 16;    // margen para el 9-slice
    public static final int UI_BUTTON_EDGE = 16;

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
    public static final String MENU_RECORDS_TITLE = "RECORDS";
    public static final String MENU_RECORDS_SCORE = "MEJOR PUNTAJE";
    public static final String MENU_RECORDS_TIME = "MEJOR TIEMPO";
    public static final String MENU_RECORDS_EMPTY = "Todavia no hay records. \u00a1Se el primero!";
    public static final String MENU_RECORDS_WITHOUT_DATA = "Sin registros";
    public static final String MENU_RECORDS_ANONYMOUS = "Anonimo";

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
    public static final String MENU_TITLE = "O.U.T.B.R.E.A.K";
    public static final String MENU_TEXT_JAVA = "Hecho en Java";
    public static final String MENU_TEXT_CREDITS = "creado por: Jacobo Cardona y Yostin Daniel";
    public static final String MENU_TEXT_UAM = "Tecnicas de Programacion";
    public static final String MENU_HINT_CONTINUE = "Haz clic o pulsa una tecla para continuar";

    public static final String MENU_BUTTON_NEW = "Iniciar nueva partida";
    public static final String MENU_BUTTON_INSTRUCTIONS = "Instrucciones";
    public static final String MENU_BUTTON_RECORDS = "Records";
    public static final String MENU_BUTTON_BACK = "Volver al menu";

    // Botones del arbol de habilidades
    public static final String TREE_BUTTON_BACK = "Volver a jugar (Ronda 1)";
    public static final String TREE_BUTTON_MENU = "Terminar run y volver al menu";

    // Pantalla de fin de partida (Game Over)
    public static final String GAMEOVER_TITLE = "GAME OVER";
    public static final String GAMEOVER_BUTTON_MENU = "Volver al menu";
    public static final String GAMEOVER_NEW_RECORD = "\u00a1Nuevo record!";

    public static final String MENU_LABEL_NAME = "Nombre del jugador";
    public static final String MENU_NAME_DEFAULT = "Jugador";
    public static final int MENU_NAME_MAX = 14;

    // Instrucciones (una linea por renglon; cambialas a tu gusto)
    public static final String[] MENU_INSTRUCTIONS = {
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
