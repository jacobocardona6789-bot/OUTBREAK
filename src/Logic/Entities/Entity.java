package Logic.Entities;

import Logic.Config;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * Base de todos los objetos del juego: guarda posicion, velocidad y tamano,
 * y obliga a implementar el dibujado.
 *
 * <p>Incluye el efecto de "dano recibido": durante un instante la entidad se
 * pinta con un tinte rojo (ver {@link #flash()} y {@link #tintRed}).</p>
 */
public abstract class Entity {

    protected double x, y;   // posicion
    protected double vx, vy; // velocidad
    protected int w, h;      // ancho y alto

    // Momento (ms) hasta el que la entidad se pinta con tinte rojo por dano
    protected long flashUntil = 0;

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

    // ------------------------------------------------------------------
    // Efecto de dano (tinte rojo breve)
    // ------------------------------------------------------------------

    // Marca la entidad como recien danada para que se pinte un poco roja
    protected void flash() {
        flashUntil = System.currentTimeMillis() + Config.DAMAGE_FLASH_DURATION_MS;
    }

    // True mientras dura el tinte rojo
    protected boolean isFlashing() {
        return System.currentTimeMillis() < flashUntil;
    }

    // Devuelve una copia de la imagen con un tinte rojo, respetando su
    // transparencia original (los pixeles transparentes siguen vacios).
    protected static BufferedImage tintRed(BufferedImage src) {
        return tint(src, Config.DAMAGE_FLASH_COLOR, Config.DAMAGE_FLASH_ALPHA);
    }

    // Tinta una imagen con un color y una intensidad (0..1), respetando su
    // transparencia original. Se usa para el dano, el escudo y el powerup de dano.
    protected static BufferedImage tint(BufferedImage src, Color color, float a) {
        if (src == null) {
            return null;
        }

        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

        int tr = color.getRed();
        int tg = color.getGreen();
        int tb = color.getBlue();

        for (int yy = 0; yy < h; yy++) {
            for (int xx = 0; xx < w; xx++) {
                int argb = src.getRGB(xx, yy);
                int alpha = (argb >>> 24) & 0xFF;
                if (alpha == 0) {
                    continue;
                }

                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;

                r = (int) (r * (1 - a) + tr * a);
                g = (int) (g * (1 - a) + tg * a);
                b = (int) (b * (1 - a) + tb * a);

                out.setRGB(xx, yy, (alpha << 24) | (r << 16) | (g << 8) | b);
            }
        }
        return out;
    }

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

    // Coloca la entidad en otra posicion (esquina superior-izquierda)
    public void setPosition(double nx, double ny) {
        this.x = nx;
        this.y = ny;
    }
}
