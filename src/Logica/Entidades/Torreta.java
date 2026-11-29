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
 * Torreta colocada en el mundo (nodo "Torreta"): gira hacia el zombie mas
 * cercano dentro de su rango y le dispara automaticamente.
 */
public class Torreta extends Entity {

    // La base no gira; el canon si (mira al objetivo). El sprite unico antiguo
    // queda solo como respaldo por si faltan los dos nuevos.
    private final BufferedImage baseSprite = loadSprite(Config.TURRET_BASE_SPRITE);
    private final BufferedImage canonSprite = loadSprite(Config.TURRET_CANON_SPRITE);
    private final BufferedImage sprite = loadSprite(Config.TURRET_SPRITE);

    private int rotationAngle = 0;
    private long lastShot = 0;

    public Torreta(double x, double y) {
        super(x, y, Config.TURRET_SIZE, Config.TURRET_SIZE);
    }

    // ------------------------------------------------------------------
    // Actualizacion
    // ------------------------------------------------------------------

    public void update(List<Enemy> enemies) {
        double cx = x + w / 2.0;
        double cy = y + h / 2.0;

        Enemy target = null;
        double best = Config.TURRET_RANGE;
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

        if (target == null) {
            return;
        }

        double tx = target.getX() + target.getW() / 2.0;
        double ty = target.getY() + target.getH() / 2.0;
        rotationAngle = (int) Math.toDegrees(Math.atan2(tx - cx, -(ty - cy)));

        long now = System.currentTimeMillis();
        if (now - lastShot >= Config.TURRET_FIRE_MS) {
            lastShot = now;
            target.takeDamage(Config.TURRET_DAMAGE);
        }
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------

    @Override
    public void draw(Graphics2D g2) {
        double cx = x + w / 2.0;
        double cy = y + h / 2.0;

        // 1) Base fija (no gira)
        if (baseSprite != null) {
            g2.drawImage(baseSprite, (int) x, (int) y, w, h, null);
        } else if (sprite != null) {
            g2.drawImage(sprite, (int) x, (int) y, w, h, null);
        } else {
            g2.setColor(new Color(120, 120, 130));
            g2.fillRect((int) x, (int) y, w, h);
        }

        // 2) Canon girando hacia el objetivo (0 = hacia arriba)
        if (canonSprite != null) {
            AffineTransform original = g2.getTransform();
            g2.rotate(Math.toRadians(rotationAngle), cx, cy);
            g2.drawImage(canonSprite, (int) x, (int) y, w, h, null);
            g2.setTransform(original);
        }
    }

    // ------------------------------------------------------------------
    // Recursos
    // ------------------------------------------------------------------

    private static BufferedImage loadSprite(String path) {
        try (InputStream in = Torreta.class.getResourceAsStream(path)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
