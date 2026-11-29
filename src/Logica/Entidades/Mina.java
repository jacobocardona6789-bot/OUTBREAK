package Logica.Entidades;

import Eventos.SoundPlayer;
import Logica.Config;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * Mina colocada en el suelo (nodo "Minas", tecla F). Cuando un zombie se acerca
 * lo suficiente, explota y dana a todos los que esten en su radio.
 */
public class Mina extends Entity {

    private final BufferedImage sprite = loadSprite(Config.MINE_SPRITE);

    private boolean exploded = false;

    public Mina(double x, double y) {
        super(x, y, Config.MINE_SIZE, Config.MINE_SIZE);
    }

    // ------------------------------------------------------------------
    // Actualizacion
    // ------------------------------------------------------------------

    // Devuelve true cuando la mina ya no debe dibujarse (ha explotado)
    public boolean update(List<Enemy> enemies) {
        if (exploded) {
            return true;
        }

        double cx = x + w / 2.0;
        double cy = y + h / 2.0;
        for (Enemy e : enemies) {
            if (!e.isAlive()) {
                continue;
            }
            double d = Math.hypot(e.getX() + e.getW() / 2.0 - cx, e.getY() + e.getH() / 2.0 - cy);
            if (d <= Config.MINE_RADIUS) {
                explotar(enemies);
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------
    // Explosion
    // ------------------------------------------------------------------

    private void explotar(List<Enemy> enemies) {
        exploded = true;
        double cx = x + w / 2.0;
        double cy = y + h / 2.0;
        for (Enemy e : enemies) {
            if (!e.isAlive()) {
                continue;
            }
            double d = Math.hypot(e.getX() + e.getW() / 2.0 - cx, e.getY() + e.getH() / 2.0 - cy);
            if (d <= Config.MINE_RADIUS) {
                e.takeDamage(Config.MINE_DAMAGE);
            }
        }
        SoundPlayer.play(Config.SOUND_COMMON_DEAD);
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------

    @Override
    public void draw(Graphics2D g2) {
        if (sprite != null) {
            g2.drawImage(sprite, (int) x, (int) y, w, h, null);
        } else {
            g2.setColor(new Color(90, 90, 95));
            g2.fillOval((int) x, (int) y, w, h);
            g2.setColor(Color.RED);
            g2.fillOval((int) x + w / 2 - 2, (int) y + h / 2 - 2, 4, 4);
        }
    }

    // ------------------------------------------------------------------
    // Recursos
    // ------------------------------------------------------------------

    private static BufferedImage loadSprite(String path) {
        try (InputStream in = Mina.class.getResourceAsStream(path)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
