package Visual;

import Events.KeyHandler;
import Events.Music;
import Events.SoundPlayer;
import Logic.Weapon;
import Logic.Config;
import Logic.Geometry;
import Logic.Waves;
import Logic.Progress;
import Logic.Score;
import Logic.Records;
import Logic.GameResult;
import Logic.Entities.Bullet;
import Logic.Entities.Puddle;
import Logic.Entities.Enemy;
import Logic.Entities.Helicopter;
import Logic.Entities.Mine;
import Logic.Entities.AcidCloud;
import Logic.Entities.Dog;
import Logic.Entities.Player;
import Logic.Entities.PowerUp;
import Logic.Entities.Projectile;
import Logic.Entities.ZombieType;
import Logic.Entities.Turret;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.MultipleGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.color.ColorSpace;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.awt.image.ColorConvertOp;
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
 * <p>Gestiona las oleadas por rondas, los puntos globales ({@link Progress}), la
 * tienda (helicoptero), los aliados (perro, torreta, minas) y avisa al morir a
 * traves de {@link #onDeath} para que se abra el arbol de habilidades.</p>
 */
public class GamePanel extends JPanel {

    private static final double NANOS_PER_SECOND = 1_000_000_000.0;
    private static final double UPDATE_INTERVAL = NANOS_PER_SECOND / Config.UPDATES_PER_SECOND;
    // Maximo de actualizaciones que se acumulan de golpe. Evita que el juego se
    // acelere tras un paron (por ejemplo, mientras se dibuja la tienda): al
    // cerrarla no se disparan muchos updates seguidos.
    private static final double MAX_DELTA = 3.0;

    // Protege el estado del juego compartido entre el hilo de logica y el de dibujo
    private final Object stateLock = new Object();

    private final int screenW;
    private final int screenH;
    private final int scale;

    private final BufferedImage drawingFrame;
    private final BufferedImage grayFrame;
    private final BufferedImage background = loadBackground();
    private final ColorConvertOp grayFilter =
            new ColorConvertOp(ColorSpace.getInstance(ColorSpace.CS_GRAY), null);
    private final KeyHandler input = new KeyHandler();

    private final Progress progress;
    private final Runnable onDeath;

    // Nombre del jugador (se pide en el menu) y records donde se guardan sus
    // marcas. records puede ser null (en las pruebas): entonces no se guarda nada.
    private final String name;
    private final Records records;

    // Marcador de la partida: puntaje (solo para records) y tiempo de juego
    private final Score score = new Score();
    private boolean recordRegistered = false;
    private boolean newScoreRecord = false;
    private boolean newTimeRecord = false;

    private final Player player;
    private final Dog dog;
    private final Helicopter heli = new Helicopter(Config.HELI_OFFSET_X, Config.HELI_OFFSET_Y);

    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Mine> mines = new ArrayList<>();
    private final List<Turret> turrets = new ArrayList<>();
    private final List<Puddle> puddles = new ArrayList<>();
    private final List<PowerUp> powerUps = new ArrayList<>();

    private final HealthBar healthBar = new HealthBar();

    // Tienda del helicoptero (logica y dibujo)
    private final Shop shop;

    private final Random random = new Random();
    private long nextZombieSoundTime = System.currentTimeMillis() + Config.ZOMBIE_RANDOM_SOUND_MIN_MS;
    private long nextHeliSoundTime = 0;

    // --- Estado de las oleadas ---
    private int round;
    private int byAppear;            // zombies normales que faltan por salir
    private long nextSpawnTime;
    private boolean minibossPending;  // true hasta que sale el miniboss de la ronda
    private boolean minibossSpawned;

    // --- Descanso entre rondas (tiempo de gracia) ---
    private boolean inRest;         // true entre rondas: sin zombies, con tienda
    private long restEnd;           // momento (ms) en el que empieza la siguiente ronda

    // --- Tienda ---
    private boolean shopOpen = false;

    // --- Powerups ---
    private long timeStoppedUntil = 0;
    private long timeStoppedStart = 0;
    private boolean showGray = false;   // lo lee paintComponent bajo stateLock

    // --- Fin de las rondas principales ---
    private boolean modeInfinite = false;
    private long warningInfiniteUntil = 0;

    // --- Agarre (zombie agarrador) ---
    private Enemy grabber;        // enemigo que tiene agarrado al jugador (o null)
    private long grabStart;
    private int grabAlternations;
    private int grabLastKey;    // ultima tecla A/D contada (para exigir alternancia)
    private long grabImmunityUntil = 0;   // tras zafarse, durante este rato no lo agarran

    private volatile boolean running;
    private volatile boolean gameOver;

    // Marca un frame actualizado pendiente de dibujar (productor -> consumidor)
    private boolean frameReady;

    private Thread updateThread;
    private Thread renderThread;

    public GamePanel(int screenW, int screenH, int scale, Progress progress, Runnable onDeath) {
        this(screenW, screenH, scale, progress, onDeath, Config.MENU_NAME_DEFAULT, null);
    }

    public GamePanel(int screenW, int screenH, int scale, Progress progress, Runnable onDeath,
                     String name, Records records) {
        this.screenW = screenW;
        this.screenH = screenH;
        this.scale = scale;
        this.progress = progress;
        this.onDeath = onDeath;
        this.name = (name == null || name.isBlank()) ? Config.MENU_NAME_DEFAULT : name.trim();
        this.records = records;

        // Al empezar una partida nueva se pierde el armamento (se vuelve a la Pistola).
        // Los puntos y las habilidades del arbol se conservan entre partidas.
        progress.resetWeapons();

        // Arranca el marcador de esta partida (puntaje a cero y cronometro)
        score.start();

        setPreferredSize(new Dimension(screenW * scale, screenH * scale));
        setFocusable(true);
        addKeyListener(input);

        drawingFrame = new BufferedImage(screenW, screenH, Image.SCALE_DEFAULT);
        grayFrame = new BufferedImage(screenW, screenH, BufferedImage.TYPE_INT_RGB);

        player = new Player(Config.PLAYER_START_X, Config.PLAYER_START_Y,
                Config.PLAYER_SIZE, Config.PLAYER_SIZE, progress);
        dog = progress.companion()
                ? new Dog(Config.PLAYER_START_X - 40, Config.PLAYER_START_Y - 40)
                : null;
        shop = new Shop(progress, player);

        startMatch();
        startGameThread();
    }

    // Empieza la partida con un descanso antes de la ronda 1, para poder usar la tienda
    private void startMatch() {
        round = 1;
        startRest();
    }

    // ------------------------------------------------------------------
    // Oleadas
    // ------------------------------------------------------------------

    // Lanza la ronda actual: programa los zombies y el miniboss si toca
    private void startRound() {
        inRest = false;
        byAppear = Waves.totalZombies(round);
        minibossPending = Waves.isRoundMiniboss(round);
        minibossSpawned = false;
        nextSpawnTime = System.currentTimeMillis();

        // Musica de la ronda (5 pistas normales, 3 de miniboss, rotando por ronda)
        Music.play(Music.hintForRound(round, minibossPending));

        // Coloca una torreta cada cierto numero de rondas (nodo "Torreta")
        if (progress.turret() && round % Config.TURRET_EVERY_ROUNDS == 0) {
            placeTurret();
        }
    }

    // Tiempo de gracia entre rondas: no salen zombies y aparece el helicoptero
    // de la tienda junto al jugador (aterrizando desde la camara).
    private void startRest() {
        inRest = true;
        restEnd = System.currentTimeMillis() + Config.ROUND_GRACE_MS;
        byAppear = 0;
        minibossPending = false;
        minibossSpawned = false;

        heli.startDescent(
                player.getMiddlex() + Config.HELI_OFFSET_X - Config.HELI_SIZE / 2.0,
                -player.getMiddley() + Config.HELI_OFFSET_Y - Config.HELI_SIZE / 2.0);

        // Sonido del helicoptero al llegar (aterrizando junto al jugador)
        SoundPlayer.play(Config.SOUND_HELI_ARRIVAL);

        // Musica tranquila durante el descanso (distinta de la de las rondas)
        Music.play(Config.MUSIC_REST);
    }

    private void placeTurret() {
        double angle = random.nextDouble() * Math.PI * 2;
        double dist = 120 + random.nextDouble() * 60;
        double gx = player.getMiddlex() + Math.cos(angle) * dist;
        double gy = -player.getMiddley() + Math.sin(angle) * dist;
        turrets.add(new Turret(gx - Config.TURRET_SIZE / 2.0, gy - Config.TURRET_SIZE / 2.0));
    }

    // Elige el tipo de zombie segun los pesos y la ronda minima definidos en
    // Config (ZOMBIE_SPAWN_PESO / ZOMBIE_SPAWN_RONDA_MIN). Los pesos son
    // relativos, asi que no tienen que sumar 1.
    private ZombieType chooseType() {
        double total = 0;
        for (int i = 0; i < ZombieType.SPAWN_TYPES; i++) {
            if (round >= Config.ZOMBIE_SPAWN_ROUND_MIN[i]) {
                total += Config.ZOMBIE_SPAWN_WEIGHT[i];
            }
        }
        if (total <= 0) {
            return ZombieType.normal();
        }
        double t = random.nextDouble() * total;
        double accumulated = 0;
        for (int i = 0; i < ZombieType.SPAWN_TYPES; i++) {
            if (round < Config.ZOMBIE_SPAWN_ROUND_MIN[i]) {
                continue;
            }
            accumulated += Config.ZOMBIE_SPAWN_WEIGHT[i];
            if (t < accumulated) {
                return ZombieType.spawn(i);
            }
        }
        return ZombieType.normal();
    }

    // Tipo de zombie que invoca el Rey (normal, rapido o pesado al azar)
    private ZombieType chooseSummonedType() {
        double t = random.nextDouble();
        if (t < 0.5) {
            return ZombieType.normal();
        }
        if (t < 0.8) {
            return ZombieType.fast();
        }
        return ZombieType.heavy();
    }

    private void spawnEnemy() {
        double[] pos = spawnPosition();
        ZombieType type = chooseType();
        double size = type.size;
        enemies.add(new Enemy(pos[0] - size / 2.0, pos[1] - size / 2.0, player, type));
    }

    private void spawnMiniboss() {
        double[] pos = spawnPosition();
        ZombieType type = ZombieType.miniboss(Waves.minibossOfRound(round));
        double size = type.size;
        enemies.add(new Enemy(pos[0] - size / 2.0, pos[1] - size / 2.0, player, type));
    }

    // Devuelve el centro de un punto a cierta distancia del jugador
    private double[] spawnPosition() {
        double angle = random.nextDouble() * Math.PI * 2;
        double dist = Config.SPAWN_RADIUS_MIN + random.nextDouble() * (Config.SPAWN_RADIUS_MAX - Config.SPAWN_RADIUS_MIN);
        double px = player.getMiddlex();
        double py = -player.getMiddley();
        return new double[]{px + Math.cos(angle) * dist, py + Math.sin(angle) * dist};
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
        Music.stop();
        score.stop();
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

            // Tope de seguridad: nunca acumular muchas actualizaciones de golpe
            if (delta > MAX_DELTA) {
                delta = MAX_DELTA;
            }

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

                // El tiempo acumulado ya se ha acotado arriba (MAX_DELTA), de modo
                // que al cerrar la tienda no se disparan muchos updates de golpe.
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
        if (gameOver && onDeath != null) {
            SwingUtilities.invokeLater(onDeath);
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
            if (shopOpen) {
                if (!shop.update(input)) {
                    shopOpen = false;
                }
                return;
            }

            // Con el tiempo detenido el mundo (zombies, proyectiles, peligros y
            // oleadas) se congela, pero el jugador sigue moviendose y disparando.
            boolean frozen = timeStopped();

            // Resuelve el agarre (inmoviliza al jugador) antes de moverlo
            updateGrab(frozen);
            player.update(input);

            // Colocar mina (nodo "Minas", tecla F)
            if (input.wasPressed(Config.KEY_MINE) && player.getMines() > 0 && player.useMine()) {
                mines.add(new Mine(player.getMiddlex() - Config.MINE_SIZE / 2.0,
                        -player.getMiddley() - Config.MINE_SIZE / 2.0));
            }

            if (!frozen) {
                heli.update();

                // Rotor del helicoptero mientras esta aterrizado en el descanso
                updateHelicopterSound();

                for (Enemy e : enemies) {
                    e.update();
                    for (Projectile p : e.getProjectiles()) {
                        p.update();
                    }
                }

                // El Rey pide refuerzos (spawnea zombies nuevos en el mundo)
                applySummons();

                if (dog != null) {
                    dog.update(player, enemies);
                }
                for (Turret t : turrets) {
                    t.update(enemies);
                }
                mines.removeIf(m -> m.update(enemies));
            }

            // Balas y pickups siguen activos durante el tiempo detenido
            for (Bullet b : player.getBullets()) {
                b.update();
            }
            for (PowerUp p : powerUps) {
                p.update();
            }
            pickPowerUps();

            applyWorldCollisions(!frozen);

            handleCombat(frozen);

            if (!frozen) {
                // Charcas de escupitajo: se actualizan y se retiran al agotarse
                for (Puddle c : puddles) {
                    c.update();
                }
                puddles.removeIf(c -> !c.isActive());

                // Descanso entre rondas: cuando esta a punto de acabar, el helicoptero
                // despega (la animacion de aparecer, al reves) y la ronda empieza
                // cuando ya se ha ido del todo.
                if (inRest) {
                    long remaining = restEnd - System.currentTimeMillis();
                    if (!heli.isLeaving() && !heli.isOutside()
                            && remaining <= Config.HELI_DESCENT_DURATION_MS) {
                        heli.startTakeoff();
                        SoundPlayer.play(Config.SOUND_HELI_EXIT);
                    }
                    if (heli.isOutside()) {
                        startRound();
                    }
                } else {
                    updateWaves();
                }

                // Abrir la tienda solo durante el descanso, cerca del helicoptero y
                // una vez que ya ha aterrizado
                if (inRest && heli.isLanded()) {
                    double d = heli.distanceTo(player.getMiddlex(), -player.getMiddley());
                    if (d <= Config.HELI_INTERACT_RADIUS && input.wasPressed(Config.KEY_INTERACT)) {
                        shopOpen = true;
                        SoundPlayer.play(Config.SOUND_SHOP_OPEN);
                    }
                }

                updateZombieSounds();
            }

            // Limpieza de listas
            player.getBullets().removeIf(b -> !b.isActive());
            for (Enemy e : enemies) {
                e.getProjectiles().removeIf(p -> !p.isActive());
            }
            powerUps.removeIf(p -> !p.isActive());

            if (player.isDead()) {
                gameOver = true;
                registerRecord();
            }
        } finally {
            // La deteccion de pulsacion es por borde: se limpia cada frame
            input.clearPressed();
        }
    }

    // Reproduce de vez en cuando el gruÃ±ido de un zombie al azar (cada tipo
    // tiene su propio sonido ambiente)
    private void updateZombieSounds() {
        if (enemies.isEmpty()) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now < nextZombieSoundTime) {
            return;
        }

        Enemy e = enemies.get(random.nextInt(enemies.size()));
        SoundPlayer.play(e.getType().ambientSound);

        long min = Config.ZOMBIE_RANDOM_SOUND_MIN_MS;
        long max = Config.ZOMBIE_RANDOM_SOUND_MAX_MS;
        long delay = min + (long) (random.nextDouble() * Math.max(0, max - min));
        nextZombieSoundTime = now + delay;
    }

    // Reproduce el rotor del helicoptero de vez en cuando mientras esta
    // aterrizado (durante el descanso)
    private void updateHelicopterSound() {
        if (!inRest || !heli.isLanded()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now < nextHeliSoundTime) {
            return;
        }
        SoundPlayer.play(Config.SOUND_HELI_AMBIENTE);
        nextHeliSoundTime = now + Config.HELI_SOUND_INTERVAL_MS;
    }

    // Avanza el sistema de oleadas: aparecen zombies y se detecta el fin de ronda
    private void updateWaves() {
        long now = System.currentTimeMillis();

        if (byAppear > 0 && now >= nextSpawnTime) {
            spawnEnemy();
            byAppear--;
            nextSpawnTime = now + Config.ROUND_SPAWN_INTERVAL_MS;
        }

        if (byAppear == 0 && minibossPending && !minibossSpawned) {
            spawnMiniboss();
            minibossSpawned = true;
            minibossPending = false;
        }

        // Ronda superada: no queda nada por salir y no hay enemigos vivos.
        // Se premia la ronda y empieza el descanso (con tienda) antes de la siguiente.
        if (byAppear == 0 && !minibossPending && enemies.isEmpty()) {
            winPoints((int) Math.round(Config.ROUND_BONUS_POINTS * progress.roundBonusMultiplier()));
            round++;
            startRest();
        }
    }

    // Suma puntos aplicando los multiplicadores de las habilidades. El puntaje
    // del record crece con lo mismo que se gana (aunque los puntos luego se
    // gasten en la tienda o en el arbol).
    private void addPoints(int base) {
        double mult = progress.pointsMultiplier() * progress.latePointsMultiplier(round);
        winPoints((int) Math.round(base * mult));
    }

    // Suma a la vez a los puntos (moneda) y al puntaje del record
    private void winPoints(int amount) {
        progress.addPoints(amount);
        score.add(amount);
    }

    // Al morir se detiene el cronometro y se guardan el puntaje y el tiempo de
    // esta partida como posibles records (solo el mejor se conserva).
    private void registerRecord() {
        if (recordRegistered) {
            return;
        }
        recordRegistered = true;
        score.stop();
        if (records != null) {
            newScoreRecord = records.registerScore(name, score.getScore());
            newTimeRecord = records.registerTime(name, score.getSeconds());
        }
    }

    // Copia del resultado de la partida (para la pantalla de fin de partida)
    public GameResult result() {
        return new GameResult(name, score.getScore(), score.getSeconds(),
                newScoreRecord, newTimeRecord);
    }

    // ------------------------------------------------------------------
    // Agarre del zombie agarrador
    // ------------------------------------------------------------------

    // Inmoviliza al jugador mientras un zombie lo agarra y exige alternar A/D
    // para zafarse antes de que se agote el tiempo.
    private void updateGrab() {
        updateGrab(false);
    }

    private void updateGrab(boolean frozen) {
        if (grabber != null && !grabber.isAlive()) {
            release(false);   // el zombie murio: libre sin dano
        }

        if (grabber == null) {
            player.setGrabbed(false);
            return;
        }

        player.setGrabbed(true);

        // El zombie se mantiene encima del jugador mientras lo agarra
        grabber.setPosition(player.getMiddlex() - grabber.getW() / 2.0,
                -player.getMiddley() - grabber.getH() / 2.0);

        // Alternar A y D: solo cuenta al cambiar de tecla
        boolean pulseA = input.wasPressed(Config.KEY_ROTATE_LEFT);
        boolean pulseD = input.wasPressed(Config.KEY_ROTATE_RIGHT);
        if (pulseA && grabLastKey != Config.KEY_ROTATE_LEFT) {
            grabLastKey = Config.KEY_ROTATE_LEFT;
            grabAlternations++;
        } else if (pulseD && grabLastKey != Config.KEY_ROTATE_RIGHT) {
            grabLastKey = Config.KEY_ROTATE_RIGHT;
            grabAlternations++;
        }

        if (grabAlternations >= Config.GRAB_PRESSES) {
            release(false);   // se zafo a tiempo
            return;
        }

        // Con el tiempo detenido la cuenta atras del agarre tambien se pausa
        if (frozen) {
            grabStart += 1000L / Config.UPDATES_PER_SECOND;
            return;
        }

        if (System.currentTimeMillis() - grabStart >= Config.GRAB_TIME_MS) {
            release(true);    // no se zafo: recibe dano
        }
    }

    private void startGrab(Enemy e) {
        grabber = e;
        grabStart = System.currentTimeMillis();
        grabAlternations = 0;
        grabLastKey = 0;
        e.startGrab();
        player.setGrabbed(true);
        SoundPlayer.play(Config.SOUND_ZOMBIE_GRAB);
    }

    // fallo = true si el jugador no logro zafarse a tiempo (recibe dano)
    private void release(boolean failure) {
        if (grabber != null) {
            grabber.endGrab();
        }
        grabber = null;
        player.setGrabbed(false);
        // Tras soltarse, el jugador es inmune a otro agarre un rato
        grabImmunityUntil = System.currentTimeMillis() + Config.PLAYER_GRAB_IMMUNITY_MS;
        if (failure) {
            player.damage(Config.GRAB_FAIL_DAMAGE);
        }
    }

    // ------------------------------------------------------------------
    // Invocaciones del Rey
    // ------------------------------------------------------------------

    // Anade los refuerzos que hayan pedido los enemigos (el Rey y el rugido del
    // Bruto), hasta el maximo de invocados vivos.
    private void applySummons() {
        // Primero se recogen las peticiones: no se puede modificar la lista de
        // enemigos mientras se recorre.
        List<Enemy> requests = new ArrayList<>();
        List<Integer> amounts = new ArrayList<>();
        for (Enemy e : enemies) {
            int requested = e.consumeSummons();
            if (requested > 0) {
                requests.add(e);
                amounts.add(requested);
            }
        }
        for (int k = 0; k < requests.size(); k++) {
            Enemy e = requests.get(k);
            for (int i = 0; i < amounts.get(k); i++) {
                if (enemies.size() >= Config.KING_MAX_ZOMBIES + 1) {   // +1 por el propio jefe
                    break;
                }
                ZombieType type = chooseSummonedType();
                double size = type.size;
                double ox = (random.nextDouble() - 0.5) * 140;
                double oy = (random.nextDouble() - 0.5) * 140;
                enemies.add(new Enemy(e.getX() + e.getW() / 2.0 - size / 2.0 + ox,
                        e.getY() + e.getH() / 2.0 - size / 2.0 + oy, player, type));
                SoundPlayer.play(Config.SOUND_KING_SUMMON);
            }
        }
    }

    // Resuelve colisiones: balas, proyectiles enemigos y contacto con el jugador
    private void handleCombat() {
        handleCombat(false);
    }

    // congelado = true durante el tiempo detenido: los peligros y el contacto de
    // los zombies no hacen dano, pero las balas siguen matando enemigos.
    private void handleCombat(boolean frozen) {
        double pxLeft = player.getMiddlex() - player.getW() / 2.0;
        double pyTop = -player.getMiddley() - player.getH() / 2.0;

        // Balas del jugador contra enemigos (con perforacion)
        for (Bullet b : player.getBullets()) {
            if (!b.isActive()) {
                continue;
            }
            for (Enemy e : enemies) {
                if (!e.isAlive() || !b.canHit(e)) {
                    continue;
                }
                if (Geometry.overlaps(b.getX(), b.getY(), b.getW(), b.getH(), e.getX(), e.getY(), e.getW(), e.getH())) {
                    e.takeDamage(b.getDamage());
                    b.registerHit(e);
                    if (!b.isActive()) {
                        break;
                    }
                }
            }
        }

        if (!frozen) {
            // Proyectiles enemigos contra el jugador; al caer pueden dejar charca
            for (Enemy e : enemies) {
                for (Projectile p : e.getProjectiles()) {
                    if (p.isActive()
                            && Geometry.overlaps(p.getX(), p.getY(), p.getW(), p.getH(), pxLeft, pyTop, player.getW(), player.getH())) {
                        player.damage(p.getDamage());
                        p.setActive(false);
                    }
                    if (p.shouldDropPuddle()) {
                        puddles.add(new Puddle(p.getX() + p.getW() / 2.0 - p.getPuddleSize() / 2.0,
                                p.getY() + p.getH() / 2.0 - p.getPuddleSize() / 2.0,
                                p.getPuddleSize(), p.getPuddleDamage(), p.getPuddleDurationMs()));
                        p.markPuddlePlaced();
                    }
                }
            }

            // Charcas: dano por tiempo mientras el jugador las pisa
            for (Puddle c : puddles) {
                if (Geometry.overlaps(c.getX(), c.getY(), c.getW(), c.getH(), pxLeft, pyTop, player.getW(), player.getH())) {
                    player.damage(c.getDamage());
                }
            }

            // Nubes de acido: dano leve y ralentizacion mientras el jugador las pisa
            for (Enemy e : enemies) {
                for (AcidCloud n : e.getClouds()) {
                    if (Geometry.overlaps(n.getX(), n.getY(), n.getW(), n.getH(), pxLeft, pyTop, player.getW(), player.getH())) {
                        player.damage(n.getDamage());
                        player.slow(n.getFactor(), n.getSlowMs());
                    }
                }
            }

            // Contacto de los enemigos con el jugador (el agarrador lo agarra)
            for (Enemy e : enemies) {
                if (!e.isAlive()) {
                    continue;
                }
                if (!Geometry.overlaps(pxLeft, pyTop, player.getW(), player.getH(), e.getX(), e.getY(), e.getW(), e.getH())) {
                    continue;
                }
                if (e == grabber) {
                    continue;   // ya lo tiene agarrado; el agarre se resuelve aparte
                }
                if (e.canGrab() && grabber == null && !player.isShieldActive()
                        && System.currentTimeMillis() >= grabImmunityUntil) {
                    startGrab(e);
                    continue;
                }
                player.damage(e.getContactDamage());
                if (e.slows()) {
                    // Factor 0.5 por defecto; la habilidad "Pies ligeros" lo reduce
                    player.slow(1.0 - 0.5 * progress.reductionBraking(), Config.ZOMBIE_TANK_SLOW_MS);
                }
            }
        }

        // Recompensas de los enemigos muertos y limpieza
        for (Enemy e : enemies) {
            if (!e.isAlive()) {
                int pts = e.claimReward();
                if (pts > 0) {
                    addPoints(pts);
                    checkMainRoundsEnd(e);
                    if (random.nextDouble() < Config.POWERUP_DROP_CHANCE) {
                        dropPowerUp(e);
                    }
                }
            }
        }
        enemies.removeIf(e -> !e.isAlive());
    }

    // ------------------------------------------------------------------
    // Colisiones con el mundo (bordes del mapa y helicoptero)
    // ------------------------------------------------------------------

    // Mantiene al jugador y a los zombies dentro del mapa y evita que
    // atraviesen el helicoptero mientras esta aterrizado.
    private void applyWorldCollisions() {
        applyWorldCollisions(true);
    }

    // moverEnemigos = false durante el tiempo detenido: solo se corrige al
    // jugador, los zombies se quedan congelados en su sitio.
    private void applyWorldCollisions(boolean moveEnemies) {
        limitToMap(moveEnemies);

        if (inRest && heli.isLanded()) {
            double hx = heli.getHitboxX();
            double hy = heli.getHitboxY();
            double hw = heli.getHitboxSize();
            double hh = heli.getHitboxSize();

            // Jugador (centro en coordenadas del mundo)
            double pcx = player.getMiddlex();
            double pcy = -player.getMiddley();
            double[] pushPlayer = Geometry.separate(pcx - player.getW() / 2.0, pcy - player.getH() / 2.0,
                    player.getW(), player.getH(), hx, hy, hw, hh);
            if (pushPlayer != null) {
                player.move(pushPlayer[0], pushPlayer[1]);
            }

            // Zombies
            if (moveEnemies) {
                for (Enemy e : enemies) {
                    double[] pushEnemy = Geometry.separate(e.getX(), e.getY(), e.getW(), e.getH(), hx, hy, hw, hh);
                    if (pushEnemy != null) {
                        e.setPosition(e.getX() + pushEnemy[0], e.getY() + pushEnemy[1]);
                    }
                }
            }
        }
    }

    // Recorta al jugador y a los zombies al rectangulo del mapa (el fondo se
    // dibuja centrado en el origen). Solo se corrige el eje que se sale, para no
    // perder la posicion subpixel al deslizarse por un borde.
    private void limitToMap() {
        limitToMap(true);
    }

    private void limitToMap(boolean moveEnemies) {
        if (background == null) {
            return;
        }
        double halfW = background.getWidth() * Config.BACKGROUND_SCALE / 2.0;
        double halfH = background.getHeight() * Config.BACKGROUND_SCALE / 2.0;
        double minX = -halfW + Config.MAP_MARGIN;
        double maxX = halfW - Config.MAP_MARGIN;
        double minY = -halfH + Config.MAP_MARGIN;
        double maxY = halfH - Config.MAP_MARGIN;

        // Jugador (centro en coordenadas del mundo)
        double playerX = player.getMiddlex();
        double playerY = -player.getMiddley();
        double newX = Geometry.clamp(playerX, minX + player.getW() / 2.0, maxX - player.getW() / 2.0);
        double newY = Geometry.clamp(playerY, minY + player.getH() / 2.0, maxY - player.getH() / 2.0);
        if (newX != playerX || newY != playerY) {
            player.move(newX - playerX, newY - playerY);
        }

        // Zombies (x, y = esquina superior-izquierda en coordenadas del mundo)
        if (moveEnemies) {
            for (Enemy e : enemies) {
                double ex = Geometry.clamp(e.getX(), minX, maxX - e.getW());
                double ey = Geometry.clamp(e.getY(), minY, maxY - e.getH());
                if (ex != e.getX() || ey != e.getY()) {
                    e.setPosition(ex, ey);
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Powerups
    // ------------------------------------------------------------------

    // true mientras el mundo esta congelado por el powerup de tiempo
    private boolean timeStopped() {
        return System.currentTimeMillis() < timeStoppedUntil;
    }

    // Suelta un powerup aleatorio en el centro del zombie que acaba de morir
    private void dropPowerUp(Enemy e) {
        double size = Config.POWERUP_SIZE;
        double x = e.getX() + e.getW() / 2.0 - size / 2.0;
        double y = e.getY() + e.getH() / 2.0 - size / 2.0;
        powerUps.add(new PowerUp(x, y, PowerUp.randomType(random)));
    }

    // Recoge los powerups que toca el jugador y aplica su efecto
    private void pickPowerUps() {
        double px = player.getMiddlex() - player.getW() / 2.0;
        double py = -player.getMiddley() - player.getH() / 2.0;
        for (PowerUp p : powerUps) {
            if (p.isActive() && Geometry.overlaps(px, py, player.getW(), player.getH(),
                    p.getX(), p.getY(), p.getW(), p.getH())) {
                applyPowerUp(p);
                p.pick();
            }
        }
    }

    // Aplica el efecto del powerup recogido (tiempo, escudo o dano x1.5)
    private void applyPowerUp(PowerUp p) {
        long now = System.currentTimeMillis();
        switch (p.getType()) {
            case TIME -> {
                if (!timeStopped()) {
                    timeStoppedStart = now;
                }
                timeStoppedUntil = Math.max(timeStoppedUntil, now + Config.POWERUP_TIME_STOP_MS);
            }
            case SHIELD -> {
                player.activateShield(Config.POWERUP_SHIELD_MS);
                // El escudo tambien libera al jugador si lo tenian agarrado
                if (grabber != null) {
                    release(false);
                }
            }
            case DAMAGE -> player.activateDamagePowerUp(Config.POWERUP_DAMAGE_MS);
        }
        SoundPlayer.play(Config.SOUND_POWERUP);
    }

    // ------------------------------------------------------------------
    // Fin de las rondas principales
    // ------------------------------------------------------------------

    // Avisa una sola vez al vencer al boss de la ultima ronda principal
    private void checkMainRoundsEnd(Enemy e) {
        if (modeInfinite || !e.getType().boss || round != Config.ROUND_MAIN_END) {
            return;
        }
        modeInfinite = true;
        warningInfiniteUntil = System.currentTimeMillis() + Config.INFINITE_BANNER_MS;
        SoundPlayer.play(Config.SOUND_INFINITE);
    }

    // ------------------------------------------------------------------
    // Tienda
    // ------------------------------------------------------------------

    // Compra un suministro de la tienda (la logica vive en {@link Shop}).
    private void buy(int option) {
        shop.buy(option);
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------

    private void render() {
        // Consigue el g2d del bufferedImage
        Graphics2D g2 = drawingFrame.createGraphics();

        // Limpia el fondo
        g2.setColor(new Color(111, 151, 150, 255));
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

        for (Mine m : mines) {
            m.draw(g2);
        }
        for (Turret t : turrets) {
            t.draw(g2);
        }
        // Charcas de escupitajo (peligro en el suelo)
        for (Puddle c : puddles) {
            c.draw(g2);
        }
        // Nubes de acido (peligro en el suelo)
        for (Enemy e : enemies) {
            for (AcidCloud n : e.getClouds()) {
                n.draw(g2);
            }
        }
        // El helicoptero solo esta presente durante el descanso entre rondas
        if (inRest) {
            heli.draw(g2);
        }

        for (Enemy e : enemies) {
            e.draw(g2);
        }
        for (Enemy e : enemies) {
            for (Projectile p : e.getProjectiles()) {
                p.draw(g2);
            }
        }

        // Powerups que han soltado los zombies (por encima del suelo)
        for (PowerUp p : powerUps) {
            p.draw(g2);
        }

        if (dog != null) {
            dog.draw(g2);
        }

        for (Bullet b : player.getBullets()) {
            b.draw(g2);
        }

        player.draw(g2);

        // Vuelve al espacio de pantalla: vision, HUD y tienda
        g2.setTransform(base);

        drawVision(g2);
        drawHud(g2);

        double distShop = heli.distanceTo(player.getMiddlex(), -player.getMiddley());
        if (shopOpen) {
            shop.dibujar(g2, screenW, screenH);
        } else if (inRest && heli.isLanded() && distShop <= Config.HELI_INTERACT_RADIUS) {
            drawCenteredText(g2, "Pulsa E para abrir la tienda", screenH - 60, new Color(255, 140, 140));
        }

        // Aviso del agarre en curso: hay que alternar A/D para zafarse
        if (grabber != null) {
            String txt = "\u00a1AGARRADO! Alterna A / D  (" + grabAlternations + "/" + Config.GRAB_PRESSES + ")";
            drawCenteredText(g2, txt, screenH / 2 + 130, new Color(255, 90, 90));
        }

        // Aviso de fin de las rondas principales
        drawInfiniteModeWarning(g2);

        // Pinta el frame
        g2.dispose();
        prepareFrame();
        repaint();
    }

    // Prepara la imagen que se pinta: si el tiempo esta detenido, aplica el
    // filtro blanco y negro y dibuja encima el VFX del efecto.
    private void prepareFrame() {
        showGray = timeStopped();
        if (!showGray) {
            return;
        }

        grayFilter.filter(drawingFrame, grayFrame);
        Graphics2D vfx = grayFrame.createGraphics();
        try {
            drawTimeStoppedVfx(vfx);
        } finally {
            vfx.dispose();
        }
    }

    // Flash blanco inicial, tinte azulado, icono y cuenta atras del tiempo detenido
    private void drawTimeStoppedVfx(Graphics2D g2) {
        long now = System.currentTimeMillis();

        // Flash blanco al activarse
        long from = now - timeStoppedStart;
        if (from >= 0 && from < Config.POWERUP_TIME_FLASH_MS) {
            float a = 1f - (float) from / Config.POWERUP_TIME_FLASH_MS;
            g2.setComposite(AlphaComposite.SrcOver);
            g2.setColor(new Color(255, 255, 255, (int) (a * 220)));
            g2.fillRect(0, 0, screenW, screenH);
        }

        // Icono y textos del efecto
        Ui.drawCentered(g2, PowerUp.sprite(PowerUp.PowerUpType.TIME), screenW / 2, 118, 62);
        g2.setFont(GameFont.get(Font.BOLD, 28));
        g2.setColor(new Color(235, 250, 255));
        Ui.center(g2, "TIEMPO DETENIDO", screenW / 2, 182);

        double seconds = Math.max(0, timeStoppedUntil - now) / 1000.0;
        g2.setFont(GameFont.get(Font.BOLD, 18));
        g2.setColor(new Color(150, 220, 255));
        Ui.center(g2, String.format("%.1fs", seconds), screenW / 2, 210);
    }

    // Banner que avisa del modo infinito al terminar las rondas principales (boss de la ronda 15)
    private void drawInfiniteModeWarning(Graphics2D g2) {
        long now = System.currentTimeMillis();
        if (now >= warningInfiniteUntil) {
            return;
        }

        // Se desvanece en el ultimo tramo
        long remaining = warningInfiniteUntil - now;
        float alpha = remaining < 900 ? remaining / 900f : 1f;

        Composite original = g2.getComposite();
        g2.setComposite(AlphaComposite.SrcOver.derive(alpha));

        int boxW = Math.min(screenW - 120, 900);
        int boxH = 200;
        int x = (screenW - boxW) / 2;
        int y = screenH / 2 - boxH / 2 - 30;

        g2.setColor(new Color(8, 12, 20, 228));
        g2.fillRoundRect(x, y, boxW, boxH, 18, 18);
        g2.setColor(new Color(255, 200, 80));
        g2.drawRoundRect(x, y, boxW, boxH, 18, 18);
        g2.drawRoundRect(x + 3, y + 3, boxW - 6, boxH - 6, 15, 15);

        g2.setFont(GameFont.get(Font.BOLD, 30));
        g2.setColor(new Color(255, 215, 95));
        Ui.center(g2, Config.INFINITE_TITLE, screenW / 2, y + 62);

        g2.setFont(GameFont.get(Font.PLAIN, 20));
        g2.setColor(Color.WHITE);
        Ui.center(g2, Config.INFINITE_SUBTITLE, screenW / 2, y + 112);

        g2.setFont(GameFont.get(Font.BOLD, 17));
        g2.setColor(new Color(150, 220, 255));
        Ui.center(g2, "Ronda " + round + " completada", screenW / 2, y + 154);

        g2.setComposite(original);
    }

    // Oscurecimiento suave alrededor del jugador (vision)
    private void drawVision(Graphics2D g2) {
        if (!Config.VISION_ENABLED) {
            return;
        }
        double radius = Config.VISION_RADIUS * progress.visionMultiplier();
        Point2D center = new Point2D.Double(screenW / 2.0, screenH / 2.0);
        float[] fractions = {0.55f, 1f};
        Color[] colors = {new Color(0, 0, 0, 0), new Color(0, 0, 0, 220)};
        g2.setPaint(new RadialGradientPaint(center, (float) radius, fractions, colors,
                MultipleGradientPaint.CycleMethod.NO_CYCLE));
        g2.fillRect(0, 0, screenW, screenH);
        g2.setPaint(null);
    }

    private void drawHud(Graphics2D g2) {
        // Barra de vida (sprite)
        healthBar.draw(g2, (double) player.getHp() / player.getMaxHp(),
                Config.HEALTHBAR_X, Config.HEALTHBAR_Y, Config.HEALTHBAR_SCALE);

        g2.setFont(GameFont.get(Font.BOLD, 16));

        // Municion (cargador + reserva; la Pistola no gasta reserva)
        String reserve = player.infiniteAmmo() ? "\u221e" : String.valueOf(player.getReserve());
        String ammo = player.isReloading()
                ? "Municion: recargando..."
                : "Municion: " + player.getAmmo() + "/" + player.magSize() + "   Reserva: " + reserve;
        g2.setColor(Color.WHITE);
        g2.drawString(ammo, 20, 92);

        // Barra de recarga
        if (player.isReloading()) {
            int bw = 176;
            g2.setColor(new Color(0, 0, 0, 160));
            g2.fillRect(20, 98, bw, 6);
            g2.setColor(new Color(230, 60, 60));
            g2.fillRect(20, 98, (int) (bw * player.getReloadProgress()), 6);
        }

        // Armas equipadas (2 ranuras; Q alterna entre ellas)
        g2.setColor(new Color(210, 220, 235));
        g2.drawString("Armas: [1] " + slotName(0) + "   [2] " + slotName(1) + "   (Q)", 20, 122);

        // Minas
        g2.setColor(Color.WHITE);
        g2.drawString("Minas: " + player.getMines() + "   [F]", 20, 146);

        // Dash
        if (progress.dash()) {
            g2.setColor(player.isDashReady() ? new Color(255, 120, 120) : new Color(150, 150, 150));
            g2.drawString(player.isDashReady() ? "Dash: listo   [SHIFT]" : "Dash: recargando...", 20, 170);
        }

        // Puntos (arriba a la derecha)
        String points = "Puntos: " + progress.getPoints();
        g2.setColor(new Color(255, 120, 120));
        g2.setFont(GameFont.get(Font.BOLD, 20));
        g2.drawString(points, screenW - g2.getFontMetrics().stringWidth(points) - 22, 38);

        // Ronda (arriba al centro). Tras la ronda 15 el juego sigue en modo infinito.
        String roundTxt = "Ronda " + round + (modeInfinite ? "  (MODO INFINITO)" : "");
        g2.setColor(Color.WHITE);
        g2.drawString(roundTxt, (screenW - g2.getFontMetrics().stringWidth(roundTxt)) / 2, 38);

        // Puntaje de la partida (solo sirve para batir records)
        String scoreTxt = "Puntaje: " + score.getScore();
        g2.setColor(new Color(255, 205, 110));
        g2.setFont(GameFont.get(Font.BOLD, 20));
        g2.drawString(scoreTxt, screenW - g2.getFontMetrics().stringWidth(scoreTxt) - 22, 64);

        // Tiempo de juego (cronometro)
        String timeTxt = "Tiempo: " + score.getFormattedTime();
        g2.setColor(new Color(180, 220, 255));
        g2.setFont(GameFont.get(Font.PLAIN, 18));
        g2.drawString(timeTxt, screenW - g2.getFontMetrics().stringWidth(timeTxt) - 22, 86);

        // Record a batir (si ya hay uno)
        if (records != null && records.getBestScore() > 0) {
            String rec = "Record: " + records.getBestScore() + " (" + records.getScoreName() + ")";
            g2.setColor(new Color(190, 190, 200));
            g2.setFont(GameFont.get(Font.PLAIN, 15));
            g2.drawString(rec, screenW - g2.getFontMetrics().stringWidth(rec) - 22, 108);
        }

        g2.setFont(GameFont.get(Font.PLAIN, 15));
        if (inRest) {
            // Cuenta atras hasta la siguiente ronda
            long remaining = Math.max(0, restEnd - System.currentTimeMillis());
            int sec = (int) Math.ceil(remaining / 1000.0);
            String txt = "Descanso - siguiente ronda en " + sec + "s   (abre la tienda con E)";
            g2.setColor(new Color(230, 150, 150));
            g2.drawString(txt, (screenW - g2.getFontMetrics().stringWidth(txt)) / 2, 60);
        } else {
            // Enemigos restantes
            int remaining = enemies.size() + byAppear + (minibossPending ? 1 : 0);
            g2.setColor(new Color(220, 220, 220));
            String rest = "Zombies: " + remaining;
            g2.drawString(rest, (screenW - g2.getFontMetrics().stringWidth(rest)) / 2, 60);
        }
    }

    // Nombre del arma de una ranura para el HUD ("-" si esta vacia), marcando la
    // que esta activa entre parentesis angulares
    private String slotName(int slot) {
        int index = progress.weaponInSlot(slot);
        if (index < 0) {
            return "-";
        }
        String name = Weapon.byIndex(index).name;
        return progress.getActiveSlot() == slot ? ">" + name + "<" : name;
    }

    private void drawCenteredText(Graphics2D g2, String text, int y, Color color) {
        g2.setFont(GameFont.get(Font.BOLD, 16));
        g2.setColor(color);
        drawCenteredTextAt(g2, text, screenW / 2, y);
    }

    private void drawCenteredTextAt(Graphics2D g2, String text, int cx, int y) {
        Ui.center(g2, text, cx, y);
    }

    // Pone el buffered image en el panel
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        synchronized (stateLock) {
            BufferedImage frame = showGray ? grayFrame : drawingFrame;
            g2.drawImage(frame, 0, 0, screenW * scale, screenH * scale, null);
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
