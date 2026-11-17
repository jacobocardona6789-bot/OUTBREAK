package Logica.Entidades;

import java.awt.*;

public abstract class Entity {

    protected double vx,vy;
    protected double x,y;
    protected int h,w;

    public Entity(double x, double y, int h, int w) {
        this.x = x;
        this.y = y;
        this.h = h;
        this.w = w;
    }


    public void update(){};
    public abstract void draw(Graphics2D g2);

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
}
