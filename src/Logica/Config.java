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

    // ------------------------------------------------------------------
    // Enemigos (puntos y variantes)
    // ------------------------------------------------------------------
    public static final int ENEMY_POINTS = 10;
    public static final int ENEMY_HEAVY_CONTACT_DAMAGE = 14;
    public static final int ENEMY_HEAVY_POINTS = 15;

    // Zombie rapido
    public static final String ZOMBIE_FAST_SPRITE = "/Assets/zombie_runner.png";
    public static final int ZOMBIE_FAST_HP = 15;
    public static final double ZOMBIE_FAST_SPEED = 1.7;
    public static final int ZOMBIE_FAST_CONTACT_DAMAGE = 6;
    public static final int ZOMBIE_FAST_POINTS = 15;

    // Zombie tanque (frena al jugador al tocarlo)
    public static final String ZOMBIE_TANK_SPRITE = "/Assets/zombie_tank.png";
    public static final int ZOMBIE_TANK_HP = 80;
    public static final double ZOMBIE_TANK_SPEED = 0.35;
    public static final int ZOMBIE_TANK_CONTACT_DAMAGE = 18;
    public static final int ZOMBIE_TANK_POINTS = 25;
    public static final int ZOMBIE_TANK_SIZE = 79;
    public static final long ZOMBIE_TANK_SLOW_MS = 900;

    // Minibosses (3, distintos)
    public static final int MINIBOSS_SIZE = 101;
    public static final int MINIBOSS_POINTS = 100;
    public static final String MINIBOSS_1_SPRITE = "/Assets/miniboss_1.png";
    public static final int MINIBOSS_1_HP = 350;
    public static final double MINIBOSS_1_SPEED = 0.55;
    public static final int MINIBOSS_1_CONTACT_DAMAGE = 22;
    public static final String MINIBOSS_2_SPRITE = "/Assets/miniboss_2.png";
    public static final int MINIBOSS_2_HP = 260;
    public static final double MINIBOSS_2_SPEED = 0.45;
    public static final int MINIBOSS_2_CONTACT_DAMAGE = 18;
    public static final String MINIBOSS_3_SPRITE = "/Assets/miniboss_3.png";
    public static final int MINIBOSS_3_HP = 500;
    public static final double MINIBOSS_3_SPEED = 0.4;
    public static final int MINIBOSS_3_CONTACT_DAMAGE = 30;

    // ------------------------------------------------------------------
    // Oleadas
    // ------------------------------------------------------------------
    public static final long ROUND_SPAWN_INTERVAL_MS = 700;
    public static final int ROUND_BONUS_POINTS = 50;
    public static final int MINIBOSS_EVERY = 5;
    public static final double SPAWN_RADIUS_MIN = 520;
    public static final double SPAWN_RADIUS_MAX = 780;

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

    public static final String TURRET_SPRITE = "/Assets/turret.png";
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
    // Proyectiles enemigos (miniboss escupidor)
    // ------------------------------------------------------------------
    public static final int ENEMY_BULLET_SIZE = 14;
    public static final double ENEMY_BULLET_SPEED = 7;
    public static final int ENEMY_BULLET_DAMAGE = 12;
    public static final long ENEMY_SHOOT_INTERVAL_MS = 1600;
    public static final long ENEMY_BULLET_LIFETIME_MS = 4000;   // cuanto dura un proyectil enemigo

    // ------------------------------------------------------------------
    // Tienda (helicoptero)
    // ------------------------------------------------------------------
    public static final String HELI_FRAME_0 = "/Assets/heli_0.png";
    public static final String HELI_FRAME_1 = "/Assets/heli_1.png";
    public static final int HELI_SIZE = 296;
    public static final double HELI_OFFSET_X = 170;
    public static final double HELI_OFFSET_Y = 60;
    public static final long HELI_FRAME_MS = 180;
    public static final double HELI_INTERACT_RADIUS = 150;   // distancia para abrir la tienda
    // Animacion de descenso: aparece grande y transparente (como si bajara desde
    // la camara) y termina en su tamano/opacidad normales.
    public static final long HELI_DESCENT_DURATION_MS = 1200;
    public static final double HELI_DESCENT_SCALE = 2.6;
    public static final int SHOP_PRICE_HEAL = 40;
    public static final int SHOP_PRICE_AMMO = 20;
    public static final int SHOP_PRICE_MAXHP = 80;
    public static final int SHOP_PRICE_MINES = 30;
    public static final int SHOP_HEAL_AMOUNT = 50;
    public static final int SHOP_MAXHP_AMOUNT = 20;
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
}
