package Logic.Entities;

import Logic.Config;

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
 * <p>Su aspecto lo decide {@link ProjectileType}: el orbe simple del tirador, el
 * escupitajo del escupidor (que deja charca), la bomba de acido (que deja una
 * explosion grande) o los escombros radiales del Bruto.</p>
 */
public class Projectile extends Entity {

    /** Variante visual/comportamiento del proyectil. */
    public enum ProjectileType {
        ORB,        // proyectil simple del zombie tirador
        SPIT,  // escupitajo del escupidor (deja charca)
        BOMB,       // bomba de acido (deja una explosion grande)
        DEBRIS    // escombro radial del salto del Bruto
    }

    private static final BufferedImage ORB_SPRITE = loadSprite(Config.ENEMY_BULLET_SPRITE);
    private static final BufferedImage SPIT_SPRITE = loadSprite(Config.ENEMY_SPIT_SPRITE);
    private static final BufferedImage BOMB_SPRITE = loadSprite(Config.ACID_BOMB_SPRITE);
    private static final BufferedImage DEBRIS_SPRITE = loadSprite(Config.BRUTE_DEBRIS_SPRITE);

    private final int damage;
    private final long created = System.currentTimeMillis();
    private final long lifetimeMs;
    private final boolean dropPuddle;
    private final ProjectileType type;
    // Parametros de la charca que deja al caer (bomba o escupitajo)
    private final int puddleSize;
    private final int puddleDamage;
    private final long puddleDurationMs;

    private boolean active = true;
    private boolean puddlePlaced = false;

    // ------------------------------------------------------------------
    // Creacion
    // ------------------------------------------------------------------

    public Projectile(double x, double y, double vx, double vy, int damage) {
        this(x, y, vx, vy, damage, ProjectileType.ORB, Config.ENEMY_BULLET_SIZE, Config.ENEMY_BULLET_LIFETIME_MS,
                false, Config.PUDDLE_SIZE, Config.PUDDLE_DAMAGE, Config.PUDDLE_DURATION_MS);
    }

    public Projectile(double x, double y, double vx, double vy, int damage, boolean dropPuddle) {
        this(x, y, vx, vy, damage, dropPuddle ? ProjectileType.SPIT : ProjectileType.ORB,
                Config.ENEMY_BULLET_SIZE, Config.ENEMY_BULLET_LIFETIME_MS, dropPuddle,
                Config.PUDDLE_SIZE, Config.PUDDLE_DAMAGE, Config.PUDDLE_DURATION_MS);
    }

    private Projectile(double x, double y, double vx, double vy, int damage, ProjectileType type, int size,
                      long lifetimeMs, boolean dropPuddle,
                      int puddleSize, int puddleDamage, long puddleDurationMs) {
        super(x, y, size, size);
        this.vx = vx;
        this.vy = vy;
        this.damage = damage;
        this.type = type;
        this.lifetimeMs = lifetimeMs;
        this.dropPuddle = dropPuddle;
        this.puddleSize = puddleSize;
        this.puddleDamage = puddleDamage;
        this.puddleDurationMs = puddleDurationMs;
    }

    // Bomba de acido: al caer deja una explosion grande (charca muy danina)
    public static Projectile bomb(double x, double y, double vx, double vy) {
        return new Projectile(x, y, vx, vy, Config.SPITTER_BOMB_DAMAGE, ProjectileType.BOMB,
                (int) (Config.ENEMY_BULLET_SIZE * 1.6), Config.ENEMY_BULLET_LIFETIME_MS, true,
                Config.SPITTER_BOMB_SIZE, Config.SPITTER_BOMB_DAMAGE,
                Config.SPITTER_BOMB_DURATION_MS);
    }

    // Escombro radial del salto del Bruto: vuela hacia fuera y desaparece pronto
    public static Projectile debris(double x, double y, double vx, double vy) {
        return new Projectile(x, y, vx, vy, Config.BRUTE_DEBRIS_DAMAGE, ProjectileType.DEBRIS,
                Config.ENEMY_BULLET_SIZE, Config.BRUTE_DEBRIS_MS, false,
                Config.PUDDLE_SIZE, Config.PUDDLE_DAMAGE, Config.PUDDLE_DURATION_MS);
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
        if (System.currentTimeMillis() - created > lifetimeMs) {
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
        BufferedImage sprite = spriteOf(type);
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

    private static BufferedImage spriteOf(ProjectileType type) {
        return switch (type) {
            case SPIT -> SPIT_SPRITE;
            case BOMB -> BOMB_SPRITE;
            case DEBRIS -> DEBRIS_SPRITE;
            default -> ORB_SPRITE;
        };
    }

    // ------------------------------------------------------------------
    // Charca al caer
    // ------------------------------------------------------------------

    // True una sola vez, cuando el proyectil ya ha caido (inactivo) y aun no ha
    // dejado su charca. GamePanel lo usa para crearla en el suelo.
    public boolean shouldDropPuddle() {
        return dropPuddle && !active && !puddlePlaced;
    }

    public void markPuddlePlaced() {
        puddlePlaced = true;
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    public int getDamage() {
        return damage;
    }

    public int getPuddleSize() {
        return puddleSize;
    }

    public int getPuddleDamage() {
        return puddleDamage;
    }

    public long getPuddleDurationMs() {
        return puddleDurationMs;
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
        try (InputStream in = Projectile.class.getResourceAsStream(path)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
