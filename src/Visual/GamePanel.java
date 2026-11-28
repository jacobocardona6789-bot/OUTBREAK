package Visual;

import Eventos.KeyHandler;
import Eventos.Musica;
import Eventos.SoundPlayer;
import Logica.Arma;
import Logica.Config;
import Logica.Oleadas;
import Logica.Progreso;
import Logica.Entidades.Bullet;
import Logica.Entidades.Enemy;
import Logica.Entidades.Helicoptero;
import Logica.Entidades.Mina;
import Logica.Entidades.Perro;
import Logica.Entidades.Player;
import Logica.Entidades.Proyectil;
import Logica.Entidades.TipoZombie;
import Logica.Entidades.Torreta;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.MultipleGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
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
 *
 * <p>Gestiona las oleadas por rondas, los puntos globales ({@link Progreso}), la
 * tienda (helicoptero), los aliados (perro, torreta, minas) y avisa al morir a
 * traves de {@link #alMorir} para que se abra el arbol de habilidades.</p>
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

    private final Progreso progreso;
    private final Runnable alMorir;

    private final Player player;
    private final Perro perro;
    private final Helicoptero heli = new Helicoptero(Config.HELI_OFFSET_X, Config.HELI_OFFSET_Y);

    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Mina> minas = new ArrayList<>();
    private final List<Torreta> torretas = new ArrayList<>();

    private final HealthBar healthBar = new HealthBar();

    // Sprites de la interfaz (tienda)
    private final BufferedImage panelSprite = Sprites.cargar(Config.UI_PANEL);

    private final Random random = new Random();
    private long nextZombieSoundTime = System.currentTimeMillis() + Config.ZOMBIE_RANDOM_SOUND_MIN_MS;

    // --- Estado de las oleadas ---
    private int ronda;
    private int porAparecer;            // zombies normales que faltan por salir
    private long nextSpawnTime;
    private boolean minibossPendiente;  // true hasta que sale el miniboss de la ronda
    private boolean minibossAparecido;

    // --- Descanso entre rondas (tiempo de gracia) ---
    private boolean enDescanso;         // true entre rondas: sin zombies, con tienda
    private long descansoFin;           // momento (ms) en el que empieza la siguiente ronda

    // --- Tienda ---
    private boolean tiendaAbierta = false;

    private volatile boolean running;
    private volatile boolean gameOver;

    // Marca un frame actualizado pendiente de dibujar (productor -> consumidor)
    private boolean frameReady;

    private Thread updateThread;
    private Thread renderThread;

    public GamePanel(int screenW, int screenH, int scale, Progreso progreso, Runnable alMorir) {
        this.screenW = screenW;
        this.screenH = screenH;
        this.scale = scale;
        this.progreso = progreso;
        this.alMorir = alMorir;

        // Al empezar una partida nueva se pierde el armamento (se vuelve a la Pistola).
        // Los puntos y las habilidades del arbol se conservan entre partidas.
        progreso.reiniciarArmas();

        setPreferredSize(new Dimension(screenW * scale, screenH * scale));
        setFocusable(true);
        addKeyListener(input);

        drawingFrame = new BufferedImage(screenW, screenH, Image.SCALE_DEFAULT);

        player = new Player(Config.PLAYER_START_X, Config.PLAYER_START_Y,
                Config.PLAYER_SIZE, Config.PLAYER_SIZE, progreso);
        perro = progreso.companero()
                ? new Perro(Config.PLAYER_START_X - 40, Config.PLAYER_START_Y - 40)
                : null;

        iniciarPartida();
        startGameThread();
    }

    // Empieza la partida con un descanso antes de la ronda 1, para poder usar la tienda
    private void iniciarPartida() {
        ronda = 1;
        empezarDescanso();
    }

    // ------------------------------------------------------------------
    // Oleadas
    // ------------------------------------------------------------------

    // Lanza la ronda actual: programa los zombies y el miniboss si toca
    private void empezarRonda() {
        enDescanso = false;
        porAparecer = Oleadas.totalZombies(ronda);
        minibossPendiente = Oleadas.esRondaMiniboss(ronda);
        minibossAparecido = false;
        nextSpawnTime = System.currentTimeMillis();

        // Musica de la ronda (5 pistas normales, 3 de miniboss, rotando por ronda)
        Musica.reproducir(Musica.pistaParaRonda(ronda, minibossPendiente));

        // Coloca una torreta cada cierto numero de rondas (nodo "Torreta")
        if (progreso.torreta() && ronda % Config.TURRET_EVERY_ROUNDS == 0) {
            colocarTorreta();
        }
    }

    // Tiempo de gracia entre rondas: no salen zombies y aparece el helicoptero
    // de la tienda junto al jugador (aterrizando desde la camara).
    private void empezarDescanso() {
        enDescanso = true;
        descansoFin = System.currentTimeMillis() + Config.ROUND_GRACE_MS;
        porAparecer = 0;
        minibossPendiente = false;
        minibossAparecido = false;

        heli.iniciarDescenso(
                player.getMiddlex() + Config.HELI_OFFSET_X - Config.HELI_SIZE / 2.0,
                -player.getMiddley() + Config.HELI_OFFSET_Y - Config.HELI_SIZE / 2.0);

        // Musica tranquila durante el descanso (distinta de la de las rondas)
        Musica.reproducir(Config.MUSICA_DESCANSO);
    }

    private void colocarTorreta() {
        double angulo = random.nextDouble() * Math.PI * 2;
        double dist = 120 + random.nextDouble() * 60;
        double gx = player.getMiddlex() + Math.cos(angulo) * dist;
        double gy = -player.getMiddley() + Math.sin(angulo) * dist;
        torretas.add(new Torreta(gx - Config.TURRET_SIZE / 2.0, gy - Config.TURRET_SIZE / 2.0));
    }

    // Elige aleatoriamente el tipo de zombie segun la ronda
    private TipoZombie elegirTipo() {
        double t = random.nextDouble();
        if (ronda >= 5 && t < 0.12) {
            return TipoZombie.tanque();
        }
        if (ronda >= 3 && t < 0.42) {
            return TipoZombie.pesado();
        }
        if (ronda >= 2 && t < 0.68) {
            return TipoZombie.rapido();
        }
        return TipoZombie.normal();
    }

    private void spawnEnemy() {
        double[] pos = posicionAparecer();
        TipoZombie tipo = elegirTipo();
        double tam = tipo.tamano;
        enemies.add(new Enemy(pos[0] - tam / 2.0, pos[1] - tam / 2.0, player, tipo));
    }

    private void spawnMiniboss() {
        double[] pos = posicionAparecer();
        TipoZombie tipo = TipoZombie.miniboss(Oleadas.minibossDeRonda(ronda));
        double tam = tipo.tamano;
        enemies.add(new Enemy(pos[0] - tam / 2.0, pos[1] - tam / 2.0, player, tipo));
    }

    // Devuelve el centro de un punto a cierta distancia del jugador
    private double[] posicionAparecer() {
        double angulo = random.nextDouble() * Math.PI * 2;
        double dist = Config.SPAWN_RADIUS_MIN + random.nextDouble() * (Config.SPAWN_RADIUS_MAX - Config.SPAWN_RADIUS_MIN);
        double px = player.getMiddlex();
        double py = -player.getMiddley();
        return new double[]{px + Math.cos(angulo) * dist, py + Math.sin(angulo) * dist};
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
        Musica.detener();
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

            if (gameOver) {
                break;
            }
            sleep();
        }

        running = false;
        synchronized (stateLock) {
            stateLock.notifyAll();
        }

        // Avisa en el hilo de Swing para cambiar de panel sin bloquear
        if (gameOver && alMorir != null) {
            SwingUtilities.invokeLater(alMorir);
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
        try {
            // Con la tienda abierta el mundo se pausa; solo se atiende la tienda
            if (tiendaAbierta) {
                actualizarTienda();
                return;
            }

            player.update(input);

            // Colocar mina (nodo "Minas", tecla F)
            if (input.wasPressed(Config.KEY_MINE) && player.getMinas() > 0 && player.usarMina()) {
                minas.add(new Mina(player.getMiddlex() - Config.MINE_SIZE / 2.0,
                        -player.getMiddley() - Config.MINE_SIZE / 2.0));
            }

            heli.update();

            for (Enemy e : enemies) {
                e.update();
                for (Proyectil p : e.getProyectiles()) {
                    p.update();
                }
            }

            if (perro != null) {
                perro.update(player, enemies);
            }
            for (Torreta t : torretas) {
                t.update(enemies);
            }
            minas.removeIf(m -> m.update(enemies));

            for (Bullet b : player.getBullets()) {
                b.update();
            }

            handleCombat();

            // Descanso entre rondas: cuenta atras y, al terminar, empieza la ronda
            if (enDescanso) {
                if (System.currentTimeMillis() >= descansoFin) {
                    empezarRonda();
                }
            } else {
                actualizarOleadas();
            }

            // Abrir la tienda solo durante el descanso, cerca del helicoptero y
            // una vez que ya ha aterrizado
            if (enDescanso && heli.isAterrizado()) {
                double d = Math.hypot(player.getMiddlex() - heli.getCenterX(),
                        -player.getMiddley() - heli.getCenterY());
                if (d <= Config.HELI_INTERACT_RADIUS && input.wasPressed(Config.KEY_INTERACT)) {
                    tiendaAbierta = true;
                }
            }

            updateZombieSounds();

            // Limpieza de listas
            player.getBullets().removeIf(b -> !b.isActive());
            for (Enemy e : enemies) {
                e.getProyectiles().removeIf(p -> !p.isActive());
            }

            if (player.isDead()) {
                gameOver = true;
            }
        } finally {
            // La deteccion de pulsacion es por borde: se limpia cada frame
            input.clearPressed();
        }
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

    // Avanza el sistema de oleadas: aparecen zombies y se detecta el fin de ronda
    private void actualizarOleadas() {
        long now = System.currentTimeMillis();

        if (porAparecer > 0 && now >= nextSpawnTime) {
            spawnEnemy();
            porAparecer--;
            nextSpawnTime = now + Config.ROUND_SPAWN_INTERVAL_MS;
        }

        if (porAparecer == 0 && minibossPendiente && !minibossAparecido) {
            spawnMiniboss();
            minibossAparecido = true;
            minibossPendiente = false;
        }

        // Ronda superada: no queda nada por salir y no hay enemigos vivos.
        // Se premia la ronda y empieza el descanso (con tienda) antes de la siguiente.
        if (porAparecer == 0 && !minibossPendiente && enemies.isEmpty()) {
            progreso.sumarPuntos((int) Math.round(Config.ROUND_BONUS_POINTS * progreso.multiplicadorBonoRonda()));
            ronda++;
            empezarDescanso();
        }
    }

    // Suma puntos aplicando los multiplicadores de las habilidades
    private void sumarPuntos(int base) {
        double mult = progreso.multiplicadorPuntos() * progreso.multiplicadorPuntosTardio(ronda);
        progreso.sumarPuntos((int) Math.round(base * mult));
    }

    // Resuelve colisiones: balas, proyectiles enemigos y contacto con el jugador
    private void handleCombat() {
        double pxLeft = player.getMiddlex() - player.getW() / 2.0;
        double pyTop = -player.getMiddley() - player.getH() / 2.0;

        // Balas del jugador contra enemigos (con perforacion)
        for (Bullet b : player.getBullets()) {
            if (!b.isActive()) {
                continue;
            }
            for (Enemy e : enemies) {
                if (!e.isAlive() || !b.puedeGolpear(e)) {
                    continue;
                }
                if (overlaps(b.getX(), b.getY(), b.getW(), b.getH(), e.getX(), e.getY(), e.getW(), e.getH())) {
                    e.takeDamage(b.getDamage());
                    b.registrarGolpe(e);
                    if (!b.isActive()) {
                        break;
                    }
                }
            }
        }

        // Proyectiles enemigos contra el jugador
        for (Enemy e : enemies) {
            for (Proyectil p : e.getProyectiles()) {
                if (!p.isActive()) {
                    continue;
                }
                if (overlaps(p.getX(), p.getY(), p.getW(), p.getH(), pxLeft, pyTop, player.getW(), player.getH())) {
                    player.damage(p.getDamage());
                    p.setActive(false);
                }
            }
        }

        // Contacto de los enemigos con el jugador
        for (Enemy e : enemies) {
            if (!e.isAlive()) {
                continue;
            }
            if (overlaps(pxLeft, pyTop, player.getW(), player.getH(), e.getX(), e.getY(), e.getW(), e.getH())) {
                player.damage(e.getDanoContacto());
                if (e.frena()) {
                    // Factor 0.5 por defecto; la habilidad "Pies ligeros" lo reduce
                    player.ralentizar(1.0 - 0.5 * progreso.reduccionFrenado(), Config.ZOMBIE_TANK_SLOW_MS);
                }
            }
        }

        // Recompensas de los enemigos muertos y limpieza
        for (Enemy e : enemies) {
            if (!e.isAlive()) {
                int pts = e.reclamarRecompensa();
                if (pts > 0) {
                    sumarPuntos(pts);
                }
            }
        }
        enemies.removeIf(e -> !e.isAlive());
    }

    // Comprueba si dos rectangulos (x, y, ancho, alto) se solapan
    private static boolean overlaps(double ax, double ay, double aw, double ah,
                                    double bx, double by, double bw, double bh) {
        return ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by;
    }

    // ------------------------------------------------------------------
    // Tienda
    // ------------------------------------------------------------------

    private void actualizarTienda() {
        if (input.wasPressed(Config.KEY_INTERACT, KeyEvent.VK_ESCAPE)) {
            tiendaAbierta = false;
            return;
        }

        // Consumibles: teclas 1..4
        for (int i = 0; i < 4; i++) {
            if (input.wasPressed(KeyEvent.VK_1 + i)) {
                comprar(i);
                return;
            }
        }

        // Volver a la pistola: tecla 0
        if (input.wasPressed(KeyEvent.VK_0)) {
            equiparArma(0);
            return;
        }

        // Armas: teclas 5..8 para las armas 1..4 (comprar o equipar)
        for (int i = 1; i < Arma.cantidad(); i++) {
            if (input.wasPressed(KeyEvent.VK_0 + 4 + i)) {
                comprarOEquiparArma(i);
                return;
            }
        }
    }

    // Tecla que compra/equipa el arma indicada (5, 6, 7, 8...)
    public static int teclaArma(int indice) {
        return KeyEvent.VK_0 + 4 + indice;
    }

    // Compra el arma si no la tienes y la equipa; si ya la tienes, solo la equipa
    private void comprarOEquiparArma(int indice) {
        if (progreso.tieneArma(indice) || progreso.comprarArma(indice)) {
            equiparArma(indice);
        }
    }

    private void equiparArma(int indice) {
        if (progreso.tieneArma(indice)) {
            progreso.equiparArma(indice);
            player.alCambiarArma();
        }
    }

    private int precio(int base) {
        return (int) Math.round(base * progreso.descuentoTienda());
    }

    private void comprar(int opcion) {
        switch (opcion) {
            case 0 -> {
                int p = precio(Config.SHOP_PRICE_HEAL);
                if (progreso.getPuntos() >= p && player.getHp() < player.getMaxHp()) {
                    progreso.restarPuntos(p);
                    player.curar((int) Math.round(Config.SHOP_HEAL_AMOUNT * progreso.multiplicadorBotiquin()));
                }
            }
            case 1 -> {
                int p = precio(Config.SHOP_PRICE_AMMO);
                if (progreso.getPuntos() >= p) {
                    progreso.restarPuntos(p);
                    player.rellenarMunicion();
                }
            }
            case 2 -> {
                int p = precio(Config.SHOP_PRICE_MAXHP);
                if (progreso.getPuntos() >= p) {
                    progreso.restarPuntos(p);
                    player.subirMaxHp(Config.SHOP_MAXHP_AMOUNT);
                }
            }
            case 3 -> {
                int p = precio(Config.SHOP_PRICE_MINES);
                if (progreso.getPuntos() >= p) {
                    progreso.restarPuntos(p);
                    player.addMinas(Config.SHOP_MINES_AMOUNT);
                }
            }
            default -> {
            }
        }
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

        for (Mina m : minas) {
            m.draw(g2);
        }
        for (Torreta t : torretas) {
            t.draw(g2);
        }
        // El helicoptero solo esta presente durante el descanso entre rondas
        if (enDescanso) {
            heli.draw(g2);
        }

        for (Enemy e : enemies) {
            e.draw(g2);
        }
        for (Enemy e : enemies) {
            for (Proyectil p : e.getProyectiles()) {
                p.draw(g2);
            }
        }

        if (perro != null) {
            perro.draw(g2);
        }

        for (Bullet b : player.getBullets()) {
            b.draw(g2);
        }

        player.draw(g2);

        // Vuelve al espacio de pantalla: vision, HUD y tienda
        g2.setTransform(base);

        drawVision(g2);
        drawHud(g2);

        double distTienda = Math.hypot(player.getMiddlex() - heli.getCenterX(),
                -player.getMiddley() - heli.getCenterY());
        if (tiendaAbierta) {
            drawTienda(g2);
        } else if (enDescanso && heli.isAterrizado() && distTienda <= Config.HELI_INTERACT_RADIUS) {
            drawTextoCentrado(g2, "Pulsa E para abrir la tienda", screenH - 60, new Color(255, 140, 140));
        }

        // Pinta el frame
        g2.dispose();
        repaint();
    }

    // Oscurecimiento suave alrededor del jugador (vision)
    private void drawVision(Graphics2D g2) {
        if (!Config.VISION_ENABLED) {
            return;
        }
        double radio = Config.VISION_RADIUS * progreso.multiplicadorVision();
        Point2D centro = new Point2D.Double(screenW / 2.0, screenH / 2.0);
        float[] fractions = {0.55f, 1f};
        Color[] colores = {new Color(0, 0, 0, 0), new Color(0, 0, 0, 220)};
        g2.setPaint(new RadialGradientPaint(centro, (float) radio, fractions, colores,
                MultipleGradientPaint.CycleMethod.NO_CYCLE));
        g2.fillRect(0, 0, screenW, screenH);
        g2.setPaint(null);
    }

    private void drawHud(Graphics2D g2) {
        // Barra de vida (sprite)
        healthBar.draw(g2, (double) player.getHp() / player.getMaxHp(),
                Config.HEALTHBAR_X, Config.HEALTHBAR_Y, Config.HEALTHBAR_SCALE);

        g2.setFont(Fuente.get(Font.BOLD, 16));

        // Municion
        String ammo = player.isRecargando()
                ? "Municion: recargando..."
                : "Municion: " + player.getMunicion() + "/" + player.magSize();
        g2.setColor(Color.WHITE);
        g2.drawString(ammo, 20, 92);

        // Barra de recarga
        if (player.isRecargando()) {
            int bw = 176;
            g2.setColor(new Color(0, 0, 0, 160));
            g2.fillRect(20, 98, bw, 6);
            g2.setColor(new Color(230, 60, 60));
            g2.fillRect(20, 98, (int) (bw * player.getProgresoRecarga()), 6);
        }

        // Arma equipada
        g2.setColor(new Color(210, 220, 235));
        g2.drawString("Arma: " + progreso.armaActual().nombre, 20, 122);

        // Minas
        g2.setColor(Color.WHITE);
        g2.drawString("Minas: " + player.getMinas() + "   [F]", 20, 146);

        // Dash
        if (progreso.dash()) {
            g2.setColor(player.isDashListo() ? new Color(255, 120, 120) : new Color(150, 150, 150));
            g2.drawString(player.isDashListo() ? "Dash: listo   [SHIFT]" : "Dash: recargando...", 20, 170);
        }

        // Puntos (arriba a la derecha)
        String puntos = "Puntos: " + progreso.getPuntos();
        g2.setColor(new Color(255, 120, 120));
        g2.setFont(Fuente.get(Font.BOLD, 20));
        g2.drawString(puntos, screenW - g2.getFontMetrics().stringWidth(puntos) - 22, 38);

        // Ronda (arriba al centro)
        String rondaTxt = "Ronda " + ronda;
        g2.setColor(Color.WHITE);
        g2.drawString(rondaTxt, (screenW - g2.getFontMetrics().stringWidth(rondaTxt)) / 2, 38);

        g2.setFont(Fuente.get(Font.PLAIN, 15));
        if (enDescanso) {
            // Cuenta atras hasta la siguiente ronda
            long restante = Math.max(0, descansoFin - System.currentTimeMillis());
            int seg = (int) Math.ceil(restante / 1000.0);
            String txt = "Descanso - siguiente ronda en " + seg + "s   (abre la tienda con E)";
            g2.setColor(new Color(230, 150, 150));
            g2.drawString(txt, (screenW - g2.getFontMetrics().stringWidth(txt)) / 2, 60);
        } else {
            // Enemigos restantes
            int restantes = enemies.size() + porAparecer + (minibossPendiente ? 1 : 0);
            g2.setColor(new Color(220, 220, 220));
            String rest = "Zombies: " + restantes;
            g2.drawString(rest, (screenW - g2.getFontMetrics().stringWidth(rest)) / 2, 60);
        }
    }

    private void drawTienda(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 190));
        g2.fillRect(0, 0, screenW, screenH);

        int w = 700;
        int h = 548;
        int x = (screenW - w) / 2;
        int y = (screenH - h) / 2;

        // Panel con sprite (9-slice)
        Sprites.dibujar9(g2, panelSprite, x, y, w, h, Config.UI_PANEL_BORDE);

        // Cabecera
        g2.setFont(Fuente.get(Font.BOLD, 26));
        g2.setColor(new Color(255, 255, 255));
        drawTextoCentradoEn(g2, "TIENDA  (Helicoptero)", x + w / 2, y + 46);

        g2.setFont(Fuente.get(Font.BOLD, 20));
        g2.setColor(new Color(255, 174, 174));
        drawTextoCentradoEn(g2, "Puntos: " + progreso.getPuntos(), x + w / 2, y + 78);

        int colIzq = x + 44;
        int colDer = x + w - 44;

        // --- Suministros ---
        g2.setFont(Fuente.get(Font.BOLD, 16));
        g2.setColor(new Color(188, 90, 90));
        g2.drawString("SUMINISTROS", colIzq, y + 112);

        int fy = y + 142;
        int salto = 32;
        filaTienda(g2, colIzq, colDer, fy,
                "[1] Curar " + Config.SHOP_HEAL_AMOUNT + " de vida  (" + player.getHp() + "/" + player.getMaxHp() + ")",
                precio(Config.SHOP_PRICE_HEAL) + " pts");
        filaTienda(g2, colIzq, colDer, fy + salto,
                "[2] Rellenar municion", precio(Config.SHOP_PRICE_AMMO) + " pts");
        filaTienda(g2, colIzq, colDer, fy + salto * 2,
                "[3] +" + Config.SHOP_MAXHP_AMOUNT + " de vida maxima", precio(Config.SHOP_PRICE_MAXHP) + " pts");
        filaTienda(g2, colIzq, colDer, fy + salto * 3,
                "[4] +" + Config.SHOP_MINES_AMOUNT + " minas", precio(Config.SHOP_PRICE_MINES) + " pts");

        // --- Armas ---
        int seccionArmas = fy + salto * 3 + 30;
        g2.setFont(Fuente.get(Font.BOLD, 16));
        g2.setColor(new Color(188, 90, 90));
        g2.drawString("ARMAS  (cambian tu sprite)", colIzq, seccionArmas);

        int filaArma = seccionArmas + 28;
        int saltoArma = 36;
        for (int i = 0; i < Arma.cantidad(); i++) {
            drawFilaArma(g2, x, w, filaArma + i * saltoArma, i);
        }

        // Pie
        g2.setFont(Fuente.get(Font.BOLD, 15));
        g2.setColor(new Color(200, 200, 200));
        drawTextoCentradoEn(g2, "E / ESC para salir", x + w / 2, y + h - 24);
    }

    // Dibuja una fila de suministro (texto a la izquierda, precio a la derecha)
    private void filaTienda(Graphics2D g2, int xIzq, int xDer, int y, String izq, String der) {
        g2.setFont(Fuente.get(Font.PLAIN, 16));
        g2.setColor(Color.WHITE);
        g2.drawString(izq, xIzq, y);

        g2.setFont(Fuente.get(Font.BOLD, 16));
        g2.setColor(new Color(230, 235, 245));
        g2.drawString(der, xDer - g2.getFontMetrics().stringWidth(der), y);
    }

    // Dibuja una fila de arma: tecla, icono, nombre y estado/precio
    private void drawFilaArma(Graphics2D g2, int x, int w, int y, int indice) {
        Arma arma = Arma.porIndice(indice);
        String tecla = "[" + (indice == 0 ? "0" : String.valueOf(indice + 4)) + "]";

        g2.setFont(Fuente.get(Font.BOLD, 16));
        g2.setColor(new Color(255, 174, 174));
        g2.drawString(tecla, x + 44, y);

        if (arma.imagen != null) {
            g2.drawImage(arma.imagen, x + 84, y - 20, 26, 26, null);
        }

        g2.setFont(Fuente.get(Font.PLAIN, 16));
        g2.setColor(Color.WHITE);
        g2.drawString(arma.nombre, x + 122, y);

        String estado;
        Color color;
        if (progreso.getArmaActual() == indice) {
            estado = "EQUIPADA";
            color = new Color(255, 0, 0);
        } else if (progreso.tieneArma(indice)) {
            estado = "Equipar";
            color = new Color(255, 255, 255);
        } else {
            int p = precio(arma.precio);
            estado = p + " pts";
            color = progreso.getPuntos() >= p ? new Color(230, 235, 245) : new Color(230, 130, 130);
        }

        g2.setFont(Fuente.get(Font.BOLD, 16));
        g2.setColor(color);
        g2.drawString(estado, x + w - 44 - g2.getFontMetrics().stringWidth(estado), y);
    }

    private void drawTextoCentrado(Graphics2D g2, String texto, int y, Color color) {
        g2.setFont(Fuente.get(Font.BOLD, 16));
        g2.setColor(color);
        drawTextoCentradoEn(g2, texto, screenW / 2, y);
    }

    private void drawTextoCentradoEn(Graphics2D g2, String texto, int cx, int y) {
        int w = g2.getFontMetrics().stringWidth(texto);
        g2.drawString(texto, cx - w / 2, y);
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
