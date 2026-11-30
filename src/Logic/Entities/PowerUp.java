package Logic.Entities;

import Logic.Config;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Random;

/**
 * Powerup que sueltan los zombies al morir (1% de probabilidad).
 *
 * <p>Hay tres tipos: detener el tiempo, escudo temporal y dano x1.5. El objeto
 * solo representa el pickup en el mundo; el efecto lo aplica {@code GamePanel}
 * al recogerlo.</p>
 */
public class PowerUp extends Entity {

    /** Tipos de powerup disponibles. */
    public enum PowerUpType {
        TIME,
        SHIELD,
        DAMAGE
    }

    private static final BufferedImage[] SPRITES = {
            loadSprite(Config.POWERUP_TIME_SPRITE),
            loadSprite(Config.POWERUP_SHIELD_SPRITE),
            loadSprite(Config.POWERUP_DAMAGE_SPRITE)
    };

    private final PowerUpType type;
    private final long created = System.currentTimeMillis();
    private boolean active = true;

    public PowerUp(double x, double y, PowerUpType type) {
        super(x, y, Config.POWERUP_SIZE, Config.POWERUP_SIZE);
        this.type = type;
    }

    // Elige un tipo al azar con la misma probabilidad para cada uno
    public static PowerUpType randomType(Random random) {
        PowerUpType[] types = PowerUpType.values();
        return types[random.nextInt(types.length)];
    }

    // Sprite del tipo indicado (tambien lo usa el HUD para el aviso de tiempo)
    public static BufferedImage sprite(PowerUpType type) {
        return SPRITES[type.ordinal()];
    }

    // ------------------------------------------------------------------
    // Ciclo de vida
    // ------------------------------------------------------------------

    @Override
    public void update() {
        if (System.currentTimeMillis() - created > Config.POWERUP_LIFETIME_MS) {
            active = false;
        }
    }

    // Se llama cuando el jugador lo recoge: deja de dibujarse
    public void pick() {
        active = false;
    }

    public boolean isActive() {
        return active;
    }

    public PowerUpType getType() {
        return type;
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------

    @Override
    public void draw(Graphics2D g2) {
        if (!active) {
            return;
        }

        double t = (System.currentTimeMillis() - created) / 1000.0;
        int bob = (int) Math.round(Math.sin(t * 4.0) * 4.0);
        double pulse = 1.0 + 0.08 * Math.sin(t * 6.0);

        int cx = (int) Math.round(x + w / 2.0);
        int cy = (int) Math.round(y + h / 2.0) + bob;

        // Halo de color del tipo (se ve aunque el sprite no exista)
        Color color = colorOf(type);
        int halo = (int) (w * 1.7 * pulse);
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 55));
        g2.fillOval(cx - halo / 2, cy - halo / 2, halo, halo);

        BufferedImage sprite = sprite(type);
        int size = (int) Math.round(w * pulse);
        if (sprite != null) {
            g2.drawImage(sprite, cx - size / 2, cy - size / 2, size, size, null);
        } else {
            g2.setColor(color);
            g2.fillOval(cx - size / 2, cy - size / 2, size, size);
            g2.setColor(Color.WHITE);
            g2.drawOval(cx - size / 2, cy - size / 2, size, size);
        }
    }

    private static Color colorOf(PowerUpType type) {
        return switch (type) {
            case TIME -> new Color(90, 220, 255);
            case SHIELD -> new Color(90, 150, 255);
            case DAMAGE -> new Color(255, 215, 70);
        };
    }

    // ------------------------------------------------------------------
    // Recursos
    // ------------------------------------------------------------------

    private static BufferedImage loadSprite(String path) {
        try (InputStream in = PowerUp.class.getResourceAsStream(path)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
