package Logica.Entidades;

import Eventos.DebriService;

import java.awt.*;

public class Bullet extends Entity {

    private boolean active = true;

    public Bullet(double x, double y, int h, int w, double vx, double vy) {
        super(x, y, h, w);
        this.vx = vx;
        this.vy = vy;

        DebriService.removeBullet(5,this);

    }

    @Override
    public void update() {
        x += vx;
        y += vy;
    }

    @Override
    public void draw(Graphics2D g2) {
        if (!active) {
            return;
        }

        g2.setColor(Color.YELLOW);
        g2.drawOval((int) x,(int) y,w,h);
    }

    public void setActive(boolean active) {
        this.active = active;
        if (!active) {
            x = 0;
            y = 0;
            vx = 0;
            vy = 0;
        }
    }
}
