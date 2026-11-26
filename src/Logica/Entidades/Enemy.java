package Logica.Entidades;

import Eventos.SoundPlayer;
import Logica.Config;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * Enemigo que persigue al jugador girando para mirarlo.
 *
 * <p>Cada enemigo puede tener su propio sprite, vida y velocidad, de modo que
 * se pueden crear tipos distintos reutilizando esta clase.</p>
 */
public class Enemy extends Entity {

    private final Player player;
    private final BufferedImage sprite;
    private final double speed;
    private final int maxHp;

    private int hp;
    private int rotationAngle = 0;
    private boolean alive = true;

    // Copia del sprite con tinte rojo (se crea la primera vez que recibe dano)
    private BufferedImage tintedSprite;

    public Enemy(double x, double y, int h, int w, Player player, String spritePath, int hp, double speed) {
        super(x, y, h, w);
        this.player = player;
        this.sprite = loadSprite(spritePath);
        this.hp = hp;
        this.maxHp = hp;
        this.speed = speed;
    }

    @Override
    public void update() {
        if (!alive) {
            return;
        }

        double targetX = player.getMiddlex();
        double targetY = -player.getMiddley();
        double centerX = x + w / 2.0;
        double centerY = y + h / 2.0;

        double dx = targetX - centerX;
        double dy = targetY - centerY;

        // Gira para mirar al jugador (misma convencion que el jugador: 0 = arriba)
        rotationAngle = (int) Math.toDegrees(Math.atan2(dx, -dy));

        double dist = Math.hypot(dx, dy);
        if (dist > 1) {
            x += dx / dist * speed;
            y += dy / dist * speed;
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        if (!alive) {
            return;
        }

        if (sprite != null) {
            BufferedImage image = sprite;
            if (isFlashing()) {
                if (tintedSprite == null) {
                    tintedSprite = tintRed(sprite);
                }
                image = tintedSprite;
            }

            AffineTransform original = g2.getTransform();
            g2.rotate(Math.toRadians(rotationAngle), x + w / 2.0, y + h / 2.0);
            g2.drawImage(image, (int) x, (int) y, w, h, null);
            g2.setTransform(original);
        } else {
            g2.setColor(Color.RED);
            g2.drawRect((int) x, (int) y, w, h);
        }
    }

    // Aplica dano. Cuando la vida llega a 0 el enemigo queda muerto.
    public void takeDamage(int amount) {
        if (!alive) {
            return;
        }

        hp -= amount;
        flash();
        SoundPlayer.play(Config.SOUND_ZOMBIE_HIT);
        if (hp <= 0) {
            hp = 0;
            alive = false;
            SoundPlayer.play(Config.SOUND_COMMON_DEAD);
        }
    }

    public boolean isAlive() {
        return alive;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    private static BufferedImage loadSprite(String path) {
        try (InputStream in = Enemy.class.getResourceAsStream(path)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
