package Logic.Entities;

import Logic.Config;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * Helicoptero de la tienda. Es un sprite animado (dos fotogramas que alternan)
 * que se dibuja en el mundo; al acercarse el jugador y pulsar la tecla de accion
 * se abre la tienda.
 *
 * <p>Aparece aterrizando: empieza grande y transparente (como si bajara desde la
 * camara, ya que el juego es cenital) y termina en su tamano y opacidad
 * normales. Al acabar el descanso hace lo contrario: la misma animacion al reves
 * (despega) hasta desaparecer del mundo.</p>
 */
public class Helicopter extends Entity {

    private final BufferedImage[] frames = {
            loadSprite(Config.HELI_FRAME_0),
            loadSprite(Config.HELI_FRAME_1)
    };

    private int frame = 0;
    private long frameStart = System.currentTimeMillis();

    // --- Animacion de presencia (aparecer / irse) ---
    private long animStart = 0;
    private boolean descending = false;   // bajando (aparece)
    private boolean takingOff = false;     // subiendo (se va)
    private boolean landed = true;      // ya ha bajado del todo
    private boolean outside = false;          // ya se ha ido del mundo

    public Helicopter(double x, double y) {
        super(x, y, Config.HELI_SIZE, Config.HELI_SIZE);
    }

    // --- Actualizacion y dibujo ---
    public void update() {
        long now = System.currentTimeMillis();

        // Animacion de frames
        if (now - frameStart >= Config.HELI_FRAME_MS) {
            frame = (frame + 1) % frames.length;
            frameStart = now;
        }

        // Fin del descenso
        if (descending && now - animStart >= Config.HELI_DESCENT_DURATION_MS) {
            descending = false;
            landed = true;
        }

        // Fin del despegue: el helicoptero ya no esta
        if (takingOff && now - animStart >= Config.HELI_DESCENT_DURATION_MS) {
            takingOff = false;
            outside = true;
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        if (outside) {
            return;
        }

        double t = presence();   // 0 = recien aparece / yendose, 1 = aterrizado

        // Grande -> normal y transparente -> opaco (y al reves al despegar)
        double scale = Config.HELI_DESCENT_SCALE + (1.0 - Config.HELI_DESCENT_SCALE) * t;
        float alpha = (float) t;
        // Pequeno desplazamiento para reforzar la sensacion de subida/bajada
        double dy = (1.0 - t) * -Config.HELI_SIZE * 0.6;

        int width = (int) Math.round(w * scale);
        int height = (int) Math.round(h * scale);
        int cx = (int) Math.round(x + w / 2.0 - width / 2.0);
        int cy = (int) Math.round(y + h / 2.0 - height / 2.0 + dy);

        Composite original = g2.getComposite();
        if (alpha < 1f) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, alpha)));
        }

        BufferedImage image = frames[frame];
        if (image != null) {
            g2.drawImage(image, cx, cy, width, height, null);
        } else {
            g2.setColor(new Color(90, 140, 90));
            g2.fillOval(cx, cy, width, height);
        }

        g2.setComposite(original);
    }

    // Presencia: 0 justo al aparecer (o al irse del todo) y 1 cuando esta
    // aterrizado. Al despegar recorre el mismo camino al reves.
    private double presence() {
        if (descending) {
            return clamp((System.currentTimeMillis() - animStart) / (double) Config.HELI_DESCENT_DURATION_MS);
        }
        if (takingOff) {
            return clamp(1.0 - (System.currentTimeMillis() - animStart) / (double) Config.HELI_DESCENT_DURATION_MS);
        }
        return landed ? 1.0 : 0.0;
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    // --- Controles de animacion ---
    // Coloca el helicoptero en una posicion y lanza la animacion de descenso
    public void startDescent(double nx, double ny) {
        this.x = nx;
        this.y = ny;
        this.animStart = System.currentTimeMillis();
        this.descending = true;
        this.takingOff = false;
        this.landed = false;
        this.outside = false;
    }

    // Lanza la animacion de despegue (la de descenso pero al reves)
    public void startTakeoff() {
        this.animStart = System.currentTimeMillis();
        this.takingOff = true;
        this.descending = false;
        this.landed = false;
        this.outside = false;
    }

    // --- Consultas ---
    // True cuando ya ha terminado de bajar (se puede interactuar con el)
    public boolean isLanded() {
        return landed;
    }

    // True mientras esta despegando (la animacion de ida)
    public boolean isLeaving() {
        return takingOff;
    }

    // True cuando ya se ha ido del todo (no se dibuja ni colisiona)
    public boolean isOutside() {
        return outside;
    }

    public double getCenterX() {
        return x + w / 2.0;
    }

    public double getCenterY() {
        return y + h / 2.0;
    }

    // --- Caja de colision ---
    // Es mas pequena que el sprite (que tiene mucho hueco vacio) y esta centrada.
    // Al dejar mas sitio alrededor, el jugador puede acercarse lo suficiente para
    // abrir la tienda. Ajusta Config.HELI_COLLISION_SIZE para cambiarla.
    public int getHitboxSize() {
        return Config.HELI_COLLISION_SIZE;
    }

    public double getHitboxX() {
        return getCenterX() - getHitboxSize() / 2.0;
    }

    public double getHitboxY() {
        return getCenterY() - getHitboxSize() / 2.0;
    }

    // Distancia desde un punto del mundo (el centro del jugador) a la caja de
    // colision del helicoptero. Devuelve 0 si el punto esta dentro de la caja.
    // Se usa para decidir si el jugador esta lo bastante cerca para comprar.
    public double distanceTo(double px, double py) {
        double dx = Math.max(Math.max(getHitboxX() - px, 0.0),
                px - (getHitboxX() + getHitboxSize()));
        double dy = Math.max(Math.max(getHitboxY() - py, 0.0),
                py - (getHitboxY() + getHitboxSize()));
        return Math.hypot(dx, dy);
    }

    // --- Recursos ---
    private static BufferedImage loadSprite(String path) {
        try (InputStream in = Helicopter.class.getResourceAsStream(path)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
