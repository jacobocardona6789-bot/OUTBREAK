package Logica.Entidades;

import Logica.Config;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * Companero (perro) que sigue al jugador y muerde al zombie mas cercano dentro
 * de su rango de agresion. Desbloqueado con el nodo "Companero".
 */
public class Perro extends Entity {

    private final BufferedImage sprite = loadSprite(Config.DOG_SPRITE);

    private int rotationAngle = 0;
    private long lastBite = 0;

    public Perro(double x, double y) {
        super(x, y, Config.DOG_SIZE, Config.DOG_SIZE);
    }

    // ------------------------------------------------------------------
    // Actualizacion
    // ------------------------------------------------------------------

    public void update(Player player, List<Enemy> enemies) {
        double cx = x + w / 2.0;
        double cy = y + h / 2.0;

        // Busca el zombie mas cercano
        Enemy target = null;
        double best = Double.MAX_VALUE;
        for (Enemy e : enemies) {
            if (!e.isAlive()) {
                continue;
            }
            double d = Math.hypot(e.getX() + e.getW() / 2.0 - cx, e.getY() + e.getH() / 2.0 - cy);
            if (d < best) {
                best = d;
                target = e;
            }
        }

        double tx;
        double ty;
        if (target != null && best <= Config.DOG_AGGRO) {
            tx = target.getX() + target.getW() / 2.0;
            ty = target.getY() + target.getH() / 2.0;
        } else {
            // Sin objetivo: sigue al jugador, un poco por detras
            tx = player.getMiddlex() - 50;
            ty = -player.getMiddley() + 34;
        }

        double dx = tx - cx;
        double dy = ty - cy;
        double dist = Math.hypot(dx, dy);
        rotationAngle = (int) Math.toDegrees(Math.atan2(dx, -dy));
        if (dist > 4) {
            x += dx / dist * Config.DOG_SPEED;
            y += dy / dist * Config.DOG_SPEED;
        }

        // Muerde al objetivo si lo tiene encima
        if (target != null && best <= w) {
            long now = System.currentTimeMillis();
            if (now - lastBite >= Config.DOG_HIT_COOLDOWN_MS) {
                lastBite = now;
                target.takeDamage(Config.DOG_DAMAGE);
            }
        }
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------

    @Override
    public void draw(Graphics2D g2) {
        if (sprite != null) {
            AffineTransform original = g2.getTransform();
            g2.rotate(Math.toRadians(rotationAngle), x + w / 2.0, y + h / 2.0);
            g2.drawImage(sprite, (int) x, (int) y, w, h, null);
            g2.setTransform(original);
        } else {
            g2.setColor(new Color(150, 100, 50));
            g2.fillRect((int) x, (int) y, w, h);
        }
    }

    // ------------------------------------------------------------------
    // Recursos
    // ------------------------------------------------------------------

    private static BufferedImage loadSprite(String path) {
        try (InputStream in = Perro.class.getResourceAsStream(path)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
