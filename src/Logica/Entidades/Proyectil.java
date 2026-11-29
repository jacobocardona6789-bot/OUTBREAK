package Logica.Entidades;

import Logica.Config;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * Proyectil lanzado por un enemigo (zombie tirador o miniboss escupidor). Hace
 * dano al jugador y se desactiva al golpearlo o al agotar su tiempo de vida.
 *
 * <p>Su aspecto lo decide {@link Tipo}: el orbe simple del tirador, el
 * escupitajo del escupidor (que deja charca), la bomba de acido (que deja una
 * explosion grande) o los escombros radiales del Bruto.</p>
 */
public class Proyectil extends Entity {

    /** Variante visual/comportamiento del proyectil. */
    public enum Tipo {
        ORBE,        // proyectil simple del zombie tirador
        ESCUPITAJO,  // escupitajo del escupidor (deja charca)
        BOMBA,       // bomba de acido (deja una explosion grande)
        ESCOMBRO    // escombro radial del salto del Bruto
    }

    private static final BufferedImage ORBE_SPRITE = loadSprite(Config.ENEMY_BULLET_SPRITE);
    private static final BufferedImage SPIT_SPRITE = loadSprite(Config.ENEMY_SPIT_SPRITE);
    private static final BufferedImage BOMBA_SPRITE = loadSprite(Config.BOMBA_ACIDO_SPRITE);
    private static final BufferedImage ESCOMBRO_SPRITE = loadSprite(Config.BRUTO_DEBRIS_SPRITE);

    private final int damage;
    private final long creado = System.currentTimeMillis();
    private final long lifetimeMs;
    private final boolean sueltaCharca;
    private final Tipo tipo;
    // Parametros de la charca que deja al caer (bomba o escupitajo)
    private final int charcaSize;
    private final int charcaDamage;
    private final long charcaDuracionMs;

    private boolean active = true;
    private boolean charcaPuesta = false;

    // ------------------------------------------------------------------
    // Creacion
    // ------------------------------------------------------------------

    public Proyectil(double x, double y, double vx, double vy, int damage) {
        this(x, y, vx, vy, damage, Tipo.ORBE, Config.ENEMY_BULLET_SIZE, Config.ENEMY_BULLET_LIFETIME_MS,
                false, Config.CHARCA_SIZE, Config.CHARCA_DAMAGE, Config.CHARCA_DURATION_MS);
    }

    public Proyectil(double x, double y, double vx, double vy, int damage, boolean sueltaCharca) {
        this(x, y, vx, vy, damage, sueltaCharca ? Tipo.ESCUPITAJO : Tipo.ORBE,
                Config.ENEMY_BULLET_SIZE, Config.ENEMY_BULLET_LIFETIME_MS, sueltaCharca,
                Config.CHARCA_SIZE, Config.CHARCA_DAMAGE, Config.CHARCA_DURATION_MS);
    }

    private Proyectil(double x, double y, double vx, double vy, int damage, Tipo tipo, int tamano,
                      long lifetimeMs, boolean sueltaCharca,
                      int charcaSize, int charcaDamage, long charcaDuracionMs) {
        super(x, y, tamano, tamano);
        this.vx = vx;
        this.vy = vy;
        this.damage = damage;
        this.tipo = tipo;
        this.lifetimeMs = lifetimeMs;
        this.sueltaCharca = sueltaCharca;
        this.charcaSize = charcaSize;
        this.charcaDamage = charcaDamage;
        this.charcaDuracionMs = charcaDuracionMs;
    }

    // Bomba de acido: al caer deja una explosion grande (charca muy danina)
    public static Proyectil bomba(double x, double y, double vx, double vy) {
        return new Proyectil(x, y, vx, vy, Config.ESCUPIDOR_BOMBA_DAMAGE, Tipo.BOMBA,
                (int) (Config.ENEMY_BULLET_SIZE * 1.6), Config.ENEMY_BULLET_LIFETIME_MS, true,
                Config.ESCUPIDOR_BOMBA_SIZE, Config.ESCUPIDOR_BOMBA_DAMAGE,
                Config.ESCUPIDOR_BOMBA_DURACION_MS);
    }

    // Escombro radial del salto del Bruto: vuela hacia fuera y desaparece pronto
    public static Proyectil escombro(double x, double y, double vx, double vy) {
        return new Proyectil(x, y, vx, vy, Config.BRUTO_DEBRIS_DAMAGE, Tipo.ESCOMBRO,
                Config.ENEMY_BULLET_SIZE, Config.BRUTO_DEBRIS_MS, false,
                Config.CHARCA_SIZE, Config.CHARCA_DAMAGE, Config.CHARCA_DURATION_MS);
    }

    // ------------------------------------------------------------------
    // Ciclo de vida
    // ------------------------------------------------------------------

    @Override
    public void update() {
        if (!active) {
            return;
        }
        x += vx;
        y += vy;
        if (System.currentTimeMillis() - creado > lifetimeMs) {
            active = false;
        }
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------

    @Override
    public void draw(Graphics2D g2) {
        if (!active) {
            return;
        }
        BufferedImage sprite = spriteDe(tipo);
        if (sprite != null) {
            g2.drawImage(sprite, (int) x, (int) y, w, h, null);
            return;
        }
        // Respaldo sin sprite (orbe de color)
        g2.setColor(new Color(150, 60, 210));
        g2.fillOval((int) x, (int) y, w, h);
        g2.setColor(new Color(230, 190, 255));
        g2.drawOval((int) x, (int) y, w, h);
    }

    private static BufferedImage spriteDe(Tipo tipo) {
        return switch (tipo) {
            case ESCUPITAJO -> SPIT_SPRITE;
            case BOMBA -> BOMBA_SPRITE;
            case ESCOMBRO -> ESCOMBRO_SPRITE;
            default -> ORBE_SPRITE;
        };
    }

    // ------------------------------------------------------------------
    // Charca al caer
    // ------------------------------------------------------------------

    // True una sola vez, cuando el proyectil ya ha caido (inactivo) y aun no ha
    // dejado su charca. GamePanel lo usa para crearla en el suelo.
    public boolean debeSoltarCharca() {
        return sueltaCharca && !active && !charcaPuesta;
    }

    public void marcarCharcaPuesta() {
        charcaPuesta = true;
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    public int getDamage() {
        return damage;
    }

    public int getCharcaSize() {
        return charcaSize;
    }

    public int getCharcaDamage() {
        return charcaDamage;
    }

    public long getCharcaDuracionMs() {
        return charcaDuracionMs;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    // ------------------------------------------------------------------
    // Recursos
    // ------------------------------------------------------------------

    private static BufferedImage loadSprite(String path) {
        try (InputStream in = Proyectil.class.getResourceAsStream(path)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
