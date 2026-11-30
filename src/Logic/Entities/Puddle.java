package Logic.Entities;

import Logic.Config;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * Charca de acido que deja en el suelo un proyectil enemigo (escupitajo del
 * escupidor o su bomba).
 *
 * <p>Hace dano por tiempo mientras el jugador la pisa y desaparece despues de
 * su duracion. El tamano, el dano y la duracion se pueden personalizar (por
 * ejemplo, la bomba deja una explosion mas grande y mas danina).</p>
 */
public class Puddle extends Entity {

    private static final BufferedImage SPRITE = loadSprite(Config.PUDDLE_SPRITE);

    private final long created = System.currentTimeMillis();
    private final int damage;
    private final long durationMs;
    private boolean active = true;

    public Puddle(double x, double y) {
        this(x, y, Config.PUDDLE_SIZE, Config.PUDDLE_DAMAGE, Config.PUDDLE_DURATION_MS);
    }

    public Puddle(double x, double y, int size, int damage, long durationMs) {
        super(x, y, size, size);
        this.damage = damage;
        this.durationMs = durationMs;
    }

    // ------------------------------------------------------------------
    // Ciclo de vida
    // ------------------------------------------------------------------

    @Override
    public void update() {
        if (System.currentTimeMillis() - created > durationMs) {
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

        // Se desvanece durante el ultimo segundo antes de desaparecer
        double remaining = durationMs - (System.currentTimeMillis() - created);
        float alpha = (float) Math.max(0.15, Math.min(1.0, remaining / 1000.0));

        Composite original = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        if (SPRITE != null) {
            g2.drawImage(SPRITE, (int) x, (int) y, w, h, null);
        } else {
            g2.setColor(new Color(90, 150, 55, 170));
            g2.fillOval((int) x, (int) y, w, h);
        }
        g2.setComposite(original);
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    public int getDamage() {
        return damage;
    }

    public boolean isActive() {
        return active;
    }

    // ------------------------------------------------------------------
    // Recursos
    // ------------------------------------------------------------------

    private static BufferedImage loadSprite(String path) {
        try (InputStream in = Puddle.class.getResourceAsStream(path)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
