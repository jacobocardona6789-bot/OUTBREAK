package Logica.Entidades;

import java.awt.Graphics2D;

/**
 * Base de todos los objetos del juego: guarda posicion, velocidad y tamano,
 * y obliga a implementar el dibujado.
 */
public abstract class Entity {

    protected double x, y;   // posicion
    protected double vx, vy; // velocidad
    protected int w, h;      // ancho y alto

    public Entity(double x, double y, int h, int w) {
        this.x = x;
        this.y = y;
        this.h = h;
        this.w = w;
    }

    // Actualiza el estado de la entidad (por defecto no hace nada)
    public void update() {
    }

    // Dibuja la entidad
    public abstract void draw(Graphics2D g2);

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getW() {
        return w;
    }

    public int getH() {
        return h;
    }
}
