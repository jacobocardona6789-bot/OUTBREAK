package Logica.Entidades;

import Eventos.KeyHandler;
import Eventos.SoundPlayer;
import Logica.Config;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Jugador controlado por teclado: gira, se mueve hacia donde apunta y dispara
 * balas desde su frente. Tiene vida (no visible): cuando llega a 0 se avisa por
 * consola. Si el sprite no esta disponible, se dibuja una figura de respaldo.
 */
public class Player extends Entity {

    private final List<Bullet> bullets = new ArrayList<>();
    private final BufferedImage sprite = loadSprite();

    private long lastShotTime = 0;
    private long lastDamageTime = 0;
    private long lastWalkSoundTime = 0;
    private int hp = Config.PLAYER_HP;
    private boolean dead = false;
    private int rotationAngle = 0;

    // Copia del sprite con tinte rojo (se crea la primera vez que recibe dano)
    private BufferedImage tintedSprite;

    // Centro del jugador en el mundo, recalculado cada frame
    private int middlex, middley;

    // Radio del cuadrado usado por el dibujo de respaldo
    private final double diagonal;

    public Player(double x, double y, int h, int w) {
        super(x, y, h, w);
        diagonal = w * Math.sqrt(2) / 2;
    }

    // ------------------------------------------------------------------
    // Logica
    // ------------------------------------------------------------------

    public void update(KeyHandler in) {
        boolean leftDown = in.isDown(Config.KEY_ROTATE_LEFT, Config.KEY_ROTATE_LEFT_ALT);
        boolean rightDown = in.isDown(Config.KEY_ROTATE_RIGHT, Config.KEY_ROTATE_RIGHT_ALT);
        boolean upDown = in.isDown(Config.KEY_MOVE_UP, Config.KEY_MOVE_UP_ALT);
        boolean downDown = in.isDown(Config.KEY_MOVE_DOWN, Config.KEY_MOVE_DOWN_ALT);

        boolean fire = in.isDown(Config.KEY_FIRE);
        long now = System.currentTimeMillis();

        if (fire && now - lastShotTime >= Config.PLAYER_FIRE_COOLDOWN_MS) {
            fireBullet();
            lastShotTime = now;
        }

        if (rightDown) {
            rotationAngle += Config.PLAYER_ROTATION_STEP;
        }

        if (leftDown) {
            rotationAngle -= Config.PLAYER_ROTATION_STEP;
        }

        /* Movimiento lateral alternativo (descartado, se deja como referencia)
        if (leftDown) {
            vx += -1 * Math.cos(Math.toRadians(rotationAngle));
            vy += -1 * -Math.sin(Math.toRadians(rotationAngle));
        }

        if (rightDown) {
            vx += 1 * Math.cos(Math.toRadians(rotationAngle));
            vy += -1 * Math.sin(Math.toRadians(rotationAngle));
        }
        */

        if (upDown) {
            vx += Config.PLAYER_SPEED * Math.sin(Math.toRadians(rotationAngle));
            vy += Config.PLAYER_SPEED * Math.cos(Math.toRadians(rotationAngle));
        }

        if (downDown) {
            vx -= Config.PLAYER_SPEED * Math.sin(Math.toRadians(rotationAngle));
            vy -= Config.PLAYER_SPEED * Math.cos(Math.toRadians(rotationAngle));
        }

        x += vx;
        y += vy;

        vx = 0;
        vy = 0;

        // Sonido de pasos mientras el jugador se mueve (cada cierto tiempo)
        if ((upDown || downDown) && now - lastWalkSoundTime >= Config.PLAYER_WALK_SOUND_INTERVAL_MS) {
            SoundPlayer.play(Config.SOUND_PLAYER_WALK);
            lastWalkSoundTime = now;
        }

        updateCenter();
    }

    // Recalcula el centro. Debe ejecutarse tras mover para que la camara y el
    // dibujo usen la misma posicion dentro del mismo frame.
    private void updateCenter() {
        middlex = (int) x + w / 2;
        middley = (int) y + w / 2;
    }

    // Aplica dano al jugador respetando un tiempo de invulnerabilidad.
    // Devuelve true si el dano se aplico.
    public boolean damage(int amount) {
        if (dead) {
            return false;
        }

        long now = System.currentTimeMillis();
        if (now - lastDamageTime < Config.PLAYER_DAMAGE_COOLDOWN_MS) {
            return false;
        }
        lastDamageTime = now;

        hp -= amount;
        flash();
        SoundPlayer.play(Config.SOUND_PLAYER_HIT);
        if (hp <= 0) {
            hp = 0;
            dead = true;
            System.out.println("El jugador ha muerto");
        }
        return true;
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------

    @Override
    public void draw(Graphics2D g2) {
        updateCenter();

        if (sprite != null) {
            drawSprite(g2);
        } else {
            drawFallbackShape(g2);
        }
    }

    // Dibuja el sprite centrado en la posicion y rotado segun el angulo
    private void drawSprite(Graphics2D g2) {
        BufferedImage image = sprite;
        if (isFlashing()) {
            if (tintedSprite == null) {
                tintedSprite = tintRed(sprite);
            }
            image = tintedSprite;
        }

        AffineTransform original = g2.getTransform();
        g2.rotate(Math.toRadians(rotationAngle), middlex, -middley);
        g2.drawImage(image, middlex - w / 2, -middley - h / 2, w, h, null);
        g2.setTransform(original);
    }

    // Dibujo clasico de respaldo (cuando no hay sprite disponible)
    private void drawFallbackShape(Graphics2D g2) {
        int[] puntosX = new int[4];
        int[] puntosY = new int[4];

        for (int i = 0; i < puntosX.length; i++) {
            puntosX[i] = (int) (diagonal * Math.cos(Math.toRadians(rotationAngle + 45 + 90 * i))) + middlex;
            puntosY[i] = (int) (diagonal * Math.sin(Math.toRadians(rotationAngle + 45 + 90 * i))) - middley;
        }

        int[] frentesX = new int[2];
        int[] frentesY = new int[2];

        for (int i = 0; i < frentesX.length; i++) {
            frentesX[i] = (int) (diagonal * Math.cos(Math.toRadians(rotationAngle + 180 + 45 + 90 * i))) + middlex;
            frentesY[i] = (int) (diagonal * Math.sin(Math.toRadians(rotationAngle + 180 + 45 + 90 * i))) - middley;
        }

        g2.setColor(Color.BLUE);

        Polygon rectangulo = new Polygon(puntosX, puntosY, 4);
        g2.draw(rectangulo);

        g2.setColor(Color.RED);
        g2.drawLine(frentesX[0], frentesY[0], frentesX[1], frentesY[1]);
    }

    // ------------------------------------------------------------------
    // Disparo y consultas
    // ------------------------------------------------------------------

    public void fireBullet() {
        double rad = Math.toRadians(rotationAngle);

        // Punto de salida: desde el centro del jugador, desplazado hacia donde
        // apunta (Config.BULLET_SPAWN_DISTANCE; 0 = centro)
        double spawnX = middlex + Config.BULLET_SPAWN_DISTANCE * Math.sin(rad);
        double spawnY = -middley - Config.BULLET_SPAWN_DISTANCE * Math.cos(rad);

        double bulletvx = Config.BULLET_SPEED * Math.sin(rad);
        double bulletvy = -Config.BULLET_SPEED * Math.cos(rad);

        bullets.add(new Bullet(spawnX, spawnY, Config.BULLET_SIZE, Config.BULLET_SIZE, bulletvx, bulletvy));
        SoundPlayer.play(Config.SOUND_PLAYER_SHOOT);
    }

    public List<Bullet> getBullets() {
        return bullets;
    }

    public int getMiddlex() {
        return middlex;
    }

    public int getMiddley() {
        return middley;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return Config.PLAYER_HP;
    }

    public boolean isDead() {
        return dead;
    }

    // ------------------------------------------------------------------
    // Recursos
    // ------------------------------------------------------------------

    private static BufferedImage loadSprite() {
        try (InputStream in = Player.class.getResourceAsStream(Config.PLAYER_SPRITE)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
