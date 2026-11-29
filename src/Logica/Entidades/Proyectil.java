package Logica.Entidades;

import Logica.Config;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * Proyectil lanzado por un enemigo (por ejemplo el miniboss escupidor o el
 * zombie tirador). Hace dano al jugador y se desactiva al golpearlo o al agotar
 * su tiempo de vida.
 *
 * <p>Si {@code sueltaCharca} es true (escupitajo del escupidor), al caer deja
 * una {@link Charca} en el suelo. Si no, se dibuja como un orbe morado.</p>
 */
public class Proyectil extends Entity {

    private static final BufferedImage SPIT_SPRITE = loadSprite(Config.ENEMY_SPIT_SPRITE);

    private final int damage;
    private final long creado = System.currentTimeMillis();
    private final boolean sueltaCharca;
    private boolean active = true;
    private boolean charcaPuesta = false;

    public Proyectil(double x, double y, double vx, double vy, int damage) {
        this(x, y, vx, vy, damage, false);
    }

    public Proyectil(double x, double y, double vx, double vy, int damage, boolean sueltaCharca) {
        super(x, y, Config.ENEMY_BULLET_SIZE, Config.ENEMY_BULLET_SIZE);
        this.vx = vx;
        this.vy = vy;
        this.damage = damage;
        this.sueltaCharca = sueltaCharca;
    }

    @Override
    public void update() {
        if (!active) {
            return;
        }
        x += vx;
        y += vy;
        if (System.currentTimeMillis() - creado > Config.ENEMY_BULLET_LIFETIME_MS) {
            active = false;
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        if (!active) {
            return;
        }
        if (sueltaCharca && SPIT_SPRITE != null) {
            g2.drawImage(SPIT_SPRITE, (int) x, (int) y, w, h, null);
            return;
        }
        g2.setColor(new Color(150, 60, 210));
        g2.fillOval((int) x, (int) y, w, h);
        g2.setColor(new Color(230, 190, 255));
        g2.drawOval((int) x, (int) y, w, h);
    }

    // True una sola vez, cuando el escupitajo ya ha caido (inactivo) y aun no ha
    // dejado su charca. GamePanel lo usa para crearla en el suelo.
    public boolean debeSoltarCharca() {
        return sueltaCharca && !active && !charcaPuesta;
    }

    public void marcarCharcaPuesta() {
        charcaPuesta = true;
    }

    public int getDamage() {
        return damage;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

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
