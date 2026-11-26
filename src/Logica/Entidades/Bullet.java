package Logica.Entidades;

import Eventos.DebriService;
import Logica.Config;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * Bala disparada por el jugador. Hace dano a los enemigos y se desactiva al
 * impactar o cuando pasa su tiempo de vida.
 */
public class Bullet extends Entity {

    private final BufferedImage sprite = loadSprite();
    private final int damage = Config.BULLET_DAMAGE;

    private boolean active = true;

    public Bullet(double x, double y, int h, int w, double vx, double vy) {
        super(x, y, h, w);
        this.vx = vx;
        this.vy = vy;

        DebriService.removeBullet(Config.BULLET_LIFETIME_SECONDS, this);
    }

    @Override
    public void update() {
        x += vx;
        y += vy;
    }

    @Override
    public void draw(Graphics2D g2) {
        if (!active) {
            return;
        }

        if (sprite != null) {
            g2.drawImage(sprite, (int) x, (int) y, w, h, null);
        } else {
            g2.setColor(Color.YELLOW);
            g2.drawOval((int) x, (int) y, w, h);
        }
    }

    public void setActive(boolean active) {
        this.active = active;
        if (!active) {
            x = 0;
            y = 0;
            vx = 0;
            vy = 0;
        }
    }

    public boolean isActive() {
        return active;
    }

    public int getDamage() {
        return damage;
    }

    private static BufferedImage loadSprite() {
        try (InputStream in = Bullet.class.getResourceAsStream(Config.BULLET_SPRITE)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
