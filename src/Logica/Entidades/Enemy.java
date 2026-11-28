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
import java.util.ArrayList;
import java.util.List;

/**
 * Enemigo que persigue al jugador girando para mirarlo.
 *
 * <p>Su comportamiento (vida, velocidad, sprite, dano, puntos...) lo define un
 * {@link TipoZombie}, de modo que se pueden crear zombies distintos reutilizando
 * esta misma clase. Algunos tipos (por ejemplo el miniboss escupidor) tambien
 * lanzan {@link Proyectil}es.</p>
 */
public class Enemy extends Entity {

    private final Player player;
    private final TipoZombie tipo;
    private final BufferedImage sprite;
    private final int maxHp;
    private final List<Proyectil> proyectiles = new ArrayList<>();

    private int hp;
    private int rotationAngle = 0;
    private boolean alive = true;
    private boolean recompensaReclamada = false;
    private long lastShotTime = 0;

    // Copia del sprite con tinte rojo (se crea la primera vez que recibe dano)
    private BufferedImage tintedSprite;

    public Enemy(double x, double y, Player player, TipoZombie tipo) {
        super(x, y, tipo.tamano, tipo.tamano);
        this.player = player;
        this.tipo = tipo;
        this.sprite = loadSprite(tipo.sprite);
        this.hp = tipo.hp;
        this.maxHp = tipo.hp;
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
            x += dx / dist * tipo.velocidad;
            y += dy / dist * tipo.velocidad;
        }

        // Los enemigos que disparan lanzan proyectiles cada cierto tiempo
        if (tipo.dispara) {
            long now = System.currentTimeMillis();
            if (now - lastShotTime >= Config.ENEMY_SHOOT_INTERVAL_MS) {
                lastShotTime = now;
                disparar(targetX, targetY);
            }
        }
    }

    // Lanza un proyectil hacia el jugador
    private void disparar(double targetX, double targetY) {
        double cx = x + w / 2.0;
        double cy = y + h / 2.0;
        double dx = targetX - cx;
        double dy = targetY - cy;
        double dist = Math.max(1, Math.hypot(dx, dy));
        double vx = dx / dist * Config.ENEMY_BULLET_SPEED;
        double vy = dy / dist * Config.ENEMY_BULLET_SPEED;
        proyectiles.add(new Proyectil(cx, cy, vx, vy, Config.ENEMY_BULLET_DAMAGE));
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
            g2.setColor(tipo.boss ? Color.MAGENTA : Color.RED);
            g2.drawRect((int) x, (int) y, w, h);
        }

        drawHealthBar(g2);
    }

    // Barra de vida pequena sobre el enemigo (siempre en jefes, y al estar herido)
    private void drawHealthBar(Graphics2D g2) {
        if (!tipo.boss && hp >= maxHp) {
            return;
        }

        int barW = Math.max(24, w);
        int barH = tipo.boss ? 6 : 4;
        int barX = (int) x + (w - barW) / 2;
        int barY = (int) y - barH - 4;

        g2.setColor(new Color(0, 0, 0, 160));
        g2.fillRect(barX, barY, barW, barH);
        g2.setColor(tipo.boss ? new Color(220, 40, 40) : new Color(200, 60, 60));
        g2.fillRect(barX, barY, (int) (barW * (hp / (double) maxHp)), barH);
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

    // Devuelve los puntos del enemigo una sola vez (cuando ya esta muerto).
    // Si todavia vive o ya se reclamaron, devuelve 0.
    public int reclamarRecompensa() {
        if (alive || recompensaReclamada) {
            return 0;
        }
        recompensaReclamada = true;
        return tipo.puntos;
    }

    public List<Proyectil> getProyectiles() {
        return proyectiles;
    }

    public TipoZombie getTipo() {
        return tipo;
    }

    public int getDanoContacto() {
        return tipo.danoContacto;
    }

    public int getPuntos() {
        return tipo.puntos;
    }

    public boolean isBoss() {
        return tipo.boss;
    }

    public boolean frena() {
        return tipo.frena;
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
