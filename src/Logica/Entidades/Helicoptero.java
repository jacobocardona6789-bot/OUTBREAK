package Logica.Entidades;

import Logica.Config;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * Helicoptero de la tienda. Es un sprite animado (dos frames placeholder) que
 * se dibuja en el mundo; al acercarse el jugador y pulsar la tecla de accion se
 * abre la tienda.
 *
 * <p>Aparece aterrizando: empieza grande y transparente (como si bajara desde la
 * camara, ya que el juego es cenital) y termina en su tamano y opacidad
 * normales.</p>
 */
public class Helicoptero extends Entity {

    private final BufferedImage[] frames = {
            loadSprite(Config.HELI_FRAME_0),
            loadSprite(Config.HELI_FRAME_1)
    };

    private int frame = 0;
    private long frameStart = System.currentTimeMillis();

    // --- Animacion de descenso ---
    private long descensoInicio = 0;
    private boolean descendiendo = false;
    private boolean aterrizado = true;

    public Helicoptero(double x, double y) {
        super(x, y, Config.HELI_SIZE, Config.HELI_SIZE);
    }

    public void update() {
        long now = System.currentTimeMillis();

        // Animacion de frames
        if (now - frameStart >= Config.HELI_FRAME_MS) {
            frame = (frame + 1) % frames.length;
            frameStart = now;
        }

        // Fin del descenso
        if (descendiendo && now - descensoInicio >= Config.HELI_DESCENT_DURATION_MS) {
            descendiendo = false;
            aterrizado = true;
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        double t = progresoDescenso();   // 0 = recien aparece (arriba), 1 = aterrizado

        // Grande -> normal y transparente -> opaco
        double escala = Config.HELI_DESCENT_SCALE + (1.0 - Config.HELI_DESCENT_SCALE) * t;
        float alpha = (float) t;
        // Pequeno desplazamiento hacia abajo para reforzar la sensacion de bajada
        double dy = (1.0 - t) * -Config.HELI_SIZE * 0.6;

        int ancho = (int) Math.round(w * escala);
        int alto = (int) Math.round(h * escala);
        int cx = (int) Math.round(x + w / 2.0 - ancho / 2.0);
        int cy = (int) Math.round(y + h / 2.0 - alto / 2.0 + dy);

        Composite original = g2.getComposite();
        if (alpha < 1f) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, alpha)));
        }

        BufferedImage image = frames[frame];
        if (image != null) {
            g2.drawImage(image, cx, cy, ancho, alto, null);
        } else {
            g2.setColor(new Color(90, 140, 90));
            g2.fillOval(cx, cy, ancho, alto);
        }

        g2.setComposite(original);
    }

    // Progreso del descenso: 0 justo al aparecer, 1 cuando ya ha bajado del todo
    private double progresoDescenso() {
        if (aterrizado || !descendiendo) {
            return 1.0;
        }
        double t = (System.currentTimeMillis() - descensoInicio) / (double) Config.HELI_DESCENT_DURATION_MS;
        return Math.max(0.0, Math.min(1.0, t));
    }

    // Coloca el helicoptero en una posicion y lanza la animacion de descenso
    public void iniciarDescenso(double nx, double ny) {
        this.x = nx;
        this.y = ny;
        this.descensoInicio = System.currentTimeMillis();
        this.descendiendo = true;
        this.aterrizado = false;
    }

    // Mueve el helicoptero a una nueva posicion (esquina superior-izquierda)
    public void setPosicion(double nx, double ny) {
        this.x = nx;
        this.y = ny;
    }

    // True cuando ya ha terminado de bajar (se puede interactuar con el)
    public boolean isAterrizado() {
        return aterrizado;
    }

    public double getCenterX() {
        return x + w / 2.0;
    }

    public double getCenterY() {
        return y + h / 2.0;
    }

    private static BufferedImage loadSprite(String path) {
        try (InputStream in = Helicoptero.class.getResourceAsStream(path)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
