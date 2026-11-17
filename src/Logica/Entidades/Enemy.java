package Logica.Entidades;

import java.awt.*;

public class Enemy extends Entity {

    private double deltay,deltax;
    private Player player;

    public Enemy(double x, double y, int h, int w, Player player) {
        super(x, y, h, w);
        this.player = player;
    }

    @Override
    public void update() {
        double dx = player.getMiddlex() - (x + h / 2.0);
        double dy = -player.getMiddley() - (y + h / 2.0);

        double dist = Math.hypot(dx, dy);
        if (dist > 1) {
            double speed = 0.5;
            x += dx / dist * speed;
            y += dy / dist * speed;
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        g2.setColor(Color.RED);
        g2.drawRect((int) x, (int) y, w,h);
    }
}
