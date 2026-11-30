package Logic.Entities;

import Events.DebrisService;
import Logic.Config;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * Bala disparada por el jugador. Hace dano a los enemigos y se desactiva al
 * agotar sus perforaciones o cuando pasa su tiempo de vida.
 *
 * <p>El dano y las perforaciones dependen de las mejoras del jugador (ver
 * {@link Logic.Progress}). Una bala sin perforaciones se desactiva al primer
 * impacto; con una perforacion extra atraviesa un enemigo adicional.</p>
 */
public class Bullet extends Entity {

    private final BufferedImage sprite = loadSprite();
    private final int damage;
    private final int penetrations;

    // Enemigos ya golpeados por esta bala (identidad, no equals)
    private final Set<Enemy> hit = Collections.newSetFromMap(new IdentityHashMap<>());

    private boolean active = true;

    public Bullet(double x, double y, double vx, double vy, int damage, int penetrations) {
        super(x, y, Config.BULLET_SIZE, Config.BULLET_SIZE);
        this.vx = vx;
        this.vy = vy;
        this.damage = damage;
        this.penetrations = Math.max(0, penetrations);

        DebrisService.removeBullet(Config.BULLET_LIFETIME_SECONDS, this);
    }

    // ------------------------------------------------------------------
    // Ciclo de vida
    // ------------------------------------------------------------------

    @Override
    public void update() {
        x += vx;
        y += vy;
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------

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

    // ------------------------------------------------------------------
    // Impactos
    // ------------------------------------------------------------------

    // True si la bala sigue activa y todavia no golpeo a ese enemigo
    public boolean canHit(Enemy e) {
        return active && !hit.contains(e);
    }

    // Registra un impacto; si se agotan las perforaciones, desactiva la bala
    public void registerHit(Enemy e) {
        hit.add(e);
        if (hit.size() > penetrations) {
            setActive(false);
        }
    }

    // ------------------------------------------------------------------
    // Estado y consultas
    // ------------------------------------------------------------------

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

    // ------------------------------------------------------------------
    // Recursos
    // ------------------------------------------------------------------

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
