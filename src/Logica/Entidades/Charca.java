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
 * Charca de escupitajo que el miniboss escupidor deja en el suelo al impactar.
 *
 * <p>Hace dano por tiempo mientras el jugador la pisa y desaparece despues de
 * {@link Config#CHARCA_DURATION_MS}. Se dibuja con un sprite placeholder.</p>
 */
public class Charca extends Entity {

    private static final BufferedImage SPRITE = loadSprite(Config.CHARCA_SPRITE);

    private final long creada = System.currentTimeMillis();
    private boolean active = true;

    public Charca(double x, double y) {
        super(x, y, Config.CHARCA_SIZE, Config.CHARCA_SIZE);
    }

    @Override
    public void update() {
        if (System.currentTimeMillis() - creada > Config.CHARCA_DURATION_MS) {
            active = false;
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        if (!active) {
            return;
        }

        // Se desvanece durante el ultimo segundo antes de desaparecer
        double restante = Config.CHARCA_DURATION_MS - (System.currentTimeMillis() - creada);
        float alpha = (float) Math.max(0.15, Math.min(1.0, restante / 1000.0));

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

    public boolean isActive() {
        return active;
    }

    private static BufferedImage loadSprite(String path) {
        try (InputStream in = Charca.class.getResourceAsStream(path)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
