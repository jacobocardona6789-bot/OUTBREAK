package Logica.Entidades;

import Logica.Config;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Proyectil lanzado por un enemigo (por ejemplo el miniboss escupidor).
 * Hace dano al jugador y se desactiva al golpearlo o al agotar su tiempo de vida.
 *
 * <p>De momento se dibuja como un orbe morado (placeholder).</p>
 */
public class Proyectil extends Entity {

    private final int damage;
    private final long creado = System.currentTimeMillis();
    private boolean active = true;

    public Proyectil(double x, double y, double vx, double vy, int damage) {
        super(x, y, Config.ENEMY_BULLET_SIZE, Config.ENEMY_BULLET_SIZE);
        this.vx = vx;
        this.vy = vy;
        this.damage = damage;
    }

    @Override
    public void update() {
        if (!active) {
            return;
        }
        x += vx;
        y += vy;
        if (System.currentTimeMillis() - creado > Config.ENEMY_BULLET_LIFETIME_MS) {
            active = false;
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        if (!active) {
            return;
        }
        g2.setColor(new Color(150, 60, 210));
        g2.fillOval((int) x, (int) y, w, h);
        g2.setColor(new Color(230, 190, 255));
        g2.drawOval((int) x, (int) y, w, h);
    }

    public int getDamage() {
        return damage;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
