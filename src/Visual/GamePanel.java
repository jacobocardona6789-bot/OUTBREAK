package Visual;

import Eventos.KeyHandler;
import Eventos.SoundPlayer;
import Logica.Config;
import Logica.Entidades.Bullet;
import Logica.Entidades.Enemy;
import Logica.Entidades.Player;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Panel del juego.
 *
 * <p>El bucle se reparte en dos hilos (logica y dibujo) que comparten el estado
 * protegido por {@link #stateLock}. El hilo de logica produce un frame y espera
 * a que el de dibujo lo consuma, de modo que no hay frames duplicados ni saltados.</p>
 */
public class GamePanel extends JPanel {

    private static final double NANOS_PER_SECOND = 1_000_000_000.0;
    private static final double UPDATE_INTERVAL = NANOS_PER_SECOND / Config.UPDATES_PER_SECOND;

    // Protege el estado del juego compartido entre el hilo de logica y el de dibujo
    private final Object stateLock = new Object();

    private final int screenW;
    private final int screenH;
    private final int scale;

    private final BufferedImage drawingFrame;
    private final BufferedImage background = loadBackground();
    private final KeyHandler input = new KeyHandler();

    private final Player player = new Player(
            Config.PLAYER_START_X, Config.PLAYER_START_Y, Config.PLAYER_SIZE, Config.PLAYER_SIZE);
    private final List<Enemy> enemies = new ArrayList<>();
    private final HealthBar healthBar = new HealthBar();

    private final Random random = new Random();
    private long nextZombieSoundTime = System.currentTimeMillis() + Config.ZOMBIE_RANDOM_SOUND_MIN_MS;

    private volatile boolean running;

    // Marca un frame actualizado pendiente de dibujar (productor -> consumidor)
    private boolean frameReady;

    private Thread updateThread;
    private Thread renderThread;

    public GamePanel(int screenW, int screenH, int scale) {
        this.screenW = screenW;
        this.screenH = screenH;
        this.scale = scale;

        setPreferredSize(new Dimension(screenW * scale, screenH * scale));
        setFocusable(true);
        addKeyListener(input);

        drawingFrame = new BufferedImage(screenW, screenH, Image.SCALE_DEFAULT);

        spawnEnemies();
        startGameThread();
    }

    // Crea los enemigos iniciales (cada uno con su sprite, vida y velocidad)
    private void spawnEnemies() {

        for (int i = 0; i < 3; i++) {
            enemies.add(new Enemy(Config.ENEMY_START_X-i*100, Config.ENEMY_START_Y - i*100,
                    Config.ENEMY_SIZE, Config.ENEMY_SIZE, player,
                    Config.ENEMY_SPRITE, Config.ENEMY_HP, Config.ENEMY_SPEED));

            enemies.add(new Enemy(Config.ENEMY_HEAVY_START_X+i*100, Config.ENEMY_HEAVY_START_Y + i*100,
                    Config.ENEMY_SIZE, Config.ENEMY_SIZE, player,
                    Config.ENEMY_HEAVY_SPRITE, Config.ENEMY_HEAVY_HP, Config.ENEMY_HEAVY_SPEED));
        }


    }

    // ------------------------------------------------------------------
    // Bucle principal (dos hilos)
    // ------------------------------------------------------------------

    public void startGameThread() {
        running = true;

        updateThread = new Thread(this::updateLoop, "update-thread");
        renderThread = new Thread(this::renderLoop, "render-thread");

        updateThread.start();
        renderThread.start();
    }

    public void stopGameThread() {
        running = false;
        synchronized (stateLock) {
            stateLock.notifyAll();
        }
    }

    // Hilo de logica: actualiza el estado a paso fijo y avisa al hilo de dibujo.
    // Espera a que el frame se consuma para no acumular actualizaciones.
    private void updateLoop() {
        double delta = 0;
        long lastTime = System.nanoTime();

        while (isRunning()) {
            long currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / UPDATE_INTERVAL;
            lastTime = currentTime;

            if (delta >= 1) {
                synchronized (stateLock) {
                    update();
                    frameReady = true;
                    stateLock.notifyAll();

                    // Espera a que el render consuma este frame
                    while (frameReady && isRunning()) {
                        if (!waitForFrame()) {
                            return;
                        }
                    }
                }
                delta--;
            }

            sleep();
        }
    }

    // Hilo de dibujo: espera un frame nuevo de la logica y lo pinta
    private void renderLoop() {
        while (isRunning()) {
            synchronized (stateLock) {
                while (!frameReady && isRunning()) {
                    if (!waitForFrame()) {
                        return;
                    }
                }

                if (!isRunning()) {
                    return;
                }

                render();
                frameReady = false;
                stateLock.notifyAll();
            }
        }
    }

    // ------------------------------------------------------------------
    // Logica
    // ------------------------------------------------------------------

    private void update() {
        player.update(input);

        for (Enemy e : enemies) {
            e.update();
        }

        for (Bullet b : player.getBullets()) {
            b.update();
        }

        handleCombat();
        updateZombieSounds();
    }

    // Reproduce de vez en cuando un sonido aleatorio de zombie (si hay enemigos)
    private void updateZombieSounds() {
        if (enemies.isEmpty()) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now < nextZombieSoundTime) {
            return;
        }

        SoundPlayer.play(Config.SOUND_ZOMBIE_RANDOM);

        long min = Config.ZOMBIE_RANDOM_SOUND_MIN_MS;
        long max = Config.ZOMBIE_RANDOM_SOUND_MAX_MS;
        long delay = min + (long) (random.nextDouble() * Math.max(0, max - min));
        nextZombieSoundTime = now + delay;
    }

    // Resuelve colisiones: balas contra enemigos y enemigos contra el jugador
    private void handleCombat() {
        // Balas contra enemigos
        for (Bullet b : player.getBullets()) {
            if (!b.isActive()) {
                continue;
            }
            for (Enemy e : enemies) {
                if (!e.isAlive()) {
                    continue;
                }
                if (overlaps(b.getX(), b.getY(), b.getW(), b.getH(),
                             e.getX(), e.getY(), e.getW(), e.getH())) {
                    e.takeDamage(b.getDamage());
                    b.setActive(false);
                    break;
                }
            }
        }

        // Enemigos contra el jugador (dano por contacto)
        double playerX = player.getMiddlex() - player.getW() / 2.0;
        double playerY = -player.getMiddley() - player.getH() / 2.0;
        for (Enemy e : enemies) {
            if (!e.isAlive()) {
                continue;
            }
            if (overlaps(playerX, playerY, player.getW(), player.getH(),
                         e.getX(), e.getY(), e.getW(), e.getH())) {
                player.damage(Config.ENEMY_CONTACT_DAMAGE);
            }
        }

        // Los enemigos muertos desaparecen

        enemies.removeIf(e -> !e.isAlive());
    }

    // Comprueba si dos rectangulos (x, y, ancho, alto) se solapan
    private static boolean overlaps(double ax, double ay, double aw, double ah,
                                    double bx, double by, double bw, double bh) {
        return ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by;
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------

    private void render() {
        // Consigue el g2d del bufferedImage
        Graphics2D g2 = drawingFrame.createGraphics();

        // Limpia el fondo
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, screenW, screenH);

        // Guarda la transformacion base para volver a ella al dibujar el HUD
        AffineTransform base = g2.getTransform();

        // Camara: centrada en el jugador (coordenadas del mundo)
        g2.translate(-player.getMiddlex() + screenW / 2, player.getMiddley() + screenH / 2);

        // Fondo anclado al mundo: se mueve junto a la camara
        if (background != null) {
            int bgW = background.getWidth() * Config.BACKGROUND_SCALE;
            int bgH = background.getHeight() * Config.BACKGROUND_SCALE;
            g2.drawImage(background, -bgW / 2, -bgH / 2, bgW, bgH, null);
        }

        for (Enemy e : enemies) {
            e.draw(g2);
        }

        for (Bullet b : player.getBullets()) {
            b.draw(g2);
        }

        player.draw(g2);

        // Vuelve al espacio de pantalla y dibuja el HUD (barra de vida)
        g2.setTransform(base);
        healthBar.draw(g2, (double) player.getHp() / player.getMaxHp(),
                Config.HEALTHBAR_X, Config.HEALTHBAR_Y, Config.HEALTHBAR_SCALE);

        // Pinta el frame
        g2.dispose();
        repaint();
    }

    // Pone el buffered image en el panel
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        synchronized (stateLock) {
            g2.drawImage(drawingFrame, 0, 0, screenW * scale, screenH * scale, null);
        }
    }

    // ------------------------------------------------------------------
    // Utilidades
    // ------------------------------------------------------------------

    private boolean isRunning() {
        return running && !Thread.currentThread().isInterrupted();
    }

    // Espera (liberando el lock) y devuelve false si el hilo fue interrumpido
    private boolean waitForFrame() {
        try {
            stateLock.wait();
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static void sleep() {
        try {
            Thread.sleep(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static BufferedImage loadBackground() {
        try (InputStream in = GamePanel.class.getResourceAsStream(Config.BACKGROUND_IMAGE)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
