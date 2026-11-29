package Logica.Entidades;

import Logica.Config;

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
 * <p>A diferencia de la {@link Charca}, ademas de danar por tiempo ralentiza al
 * jugador mientras la pisa. Se dibuja con un sprite placeholder y va
 * desvaneciendose antes de desaparecer.</p>
 */
public class NubeAcido extends Entity {

    private static final BufferedImage SPRITE = loadSprite(Config.NUBE_ACIDO_SPRITE);

    private final long creada = System.currentTimeMillis();
    private final int dano;
    private final long duracionMs;
    private final double factor;
    private final long slowMs;
    private boolean active = true;

    public NubeAcido(double x, double y) {
        this(x, y, Config.ESCUPIDOR_NUBE_SIZE, Config.ESCUPIDOR_NUBE_DAMAGE,
                Config.ESCUPIDOR_NUBE_DURACION_MS, Config.ESCUPIDOR_NUBE_FACTOR,
                Config.ESCUPIDOR_NUBE_SLOW_MS);
    }

    public NubeAcido(double x, double y, int tamano, int dano, long duracionMs,
                     double factor, long slowMs) {
        super(x, y, tamano, tamano);
        this.dano = dano;
        this.duracionMs = duracionMs;
        this.factor = factor;
        this.slowMs = slowMs;
    }

    // ------------------------------------------------------------------
    // Ciclo de vida
    // ------------------------------------------------------------------

    @Override
    public void update() {
        if (System.currentTimeMillis() - creada > duracionMs) {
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
        double restante = duracionMs - (System.currentTimeMillis() - creada);
        float alpha = (float) Math.max(0.15, Math.min(1.0, restante / 1000.0));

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

    public int getDano() {
        return dano;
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
        try (InputStream in = NubeAcido.class.getResourceAsStream(path)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
