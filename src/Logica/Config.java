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
}
