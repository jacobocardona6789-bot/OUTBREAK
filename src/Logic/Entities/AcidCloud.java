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
 * Nube de acido que el miniboss escupidor deja en el suelo.
 *
 * <p>A diferencia de la {@link Puddle}, ademas de danar por tiempo ralentiza al
 * jugador mientras la pisa. Se dibuja con su propio sprite y va desvaneciendose
 * antes de desaparecer.</p>
 */
public class AcidCloud extends Entity {

    private static final BufferedImage SPRITE = loadSprite(Config.ACID_CLOUD_SPRITE);

    private final long created = System.currentTimeMillis();
    private final int damage;
    private final long durationMs;
    private final double factor;
    private final long slowMs;
    private boolean active = true;

    public AcidCloud(double x, double y) {
        this(x, y, Config.SPITTER_CLOUD_SIZE, Config.SPITTER_CLOUD_DAMAGE,
                Config.SPITTER_CLOUD_DURATION_MS, Config.SPITTER_CLOUD_FACTOR,
                Config.SPITTER_CLOUD_SLOW_MS);
    }

    public AcidCloud(double x, double y, int size, int damage, long durationMs,
                     double factor, long slowMs) {
        super(x, y, size, size);
        this.damage = damage;
        this.durationMs = durationMs;
        this.factor = factor;
        this.slowMs = slowMs;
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
            g2.setColor(new Color(120, 195, 70, 150));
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

    public double getFactor() {
        return factor;
    }

    public long getSlowMs() {
        return slowMs;
    }

    public boolean isActive() {
        return active;
    }

    // ------------------------------------------------------------------
    // Recursos
    // ------------------------------------------------------------------

    private static BufferedImage loadSprite(String path) {
        try (InputStream in = AcidCloud.class.getResourceAsStream(path)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
