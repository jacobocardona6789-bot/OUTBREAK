package Logic.Entities;

import Events.KeyHandler;
import Events.SoundPlayer;
import Logic.Weapon;
import Logic.Config;
import Logic.Progress;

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
 * balas desde su frente.
 *
 * <p>Todas sus mejoras (vida, velocidad, dano, cadencia, cargador, dash...)
 * dependen de {@link Progress}, de modo que el arbol de habilidades modifica el
 * comportamiento sin tocar esta clase.</p>
 */
public class Player extends Entity {

    private final List<Bullet> bullets = new ArrayList<>();
    private final Progress progress;

    private long lastShotTime = 0;
    private long lastDamageTime = 0;
    private long lastWalkSoundTime = 0;
    private long lastCombatTime = 0;
    private long lastRegenTime = 0;

    private int maxHp;
    private int hp;

    // Vida maxima comprada en la tienda esta partida (para aplicar el tope)
    private int maxHpPurchased = 0;

    private boolean reloading = false;
    private long startReload = 0;

    private long dashUntil = 0;
    private long dashReadyAt = 0;
    private boolean dashing = false;

    private long slowUntil = 0;
    private double slowFactor = 1.0;

    // True mientras un zombie lo tiene agarrado (no puede moverse ni disparar)
    private boolean grabbed = false;

    private int mines = 0;

    private boolean dead = false;
    private boolean alreadyRevived = false;
    private int rotationAngle = 0;

    // Copia del sprite con tinte rojo (se crea la primera vez que recibe dano)
    private BufferedImage tintedSprite;
    // Sprite base del que se calculo el tinte (para rehacerlo al cambiar de arma)
    private BufferedImage tintedSpriteBase;

    // --- Powerups activos ---
    private long shieldUntil = 0;
    private long damagePowerUpUntil = 0;

    // Tintes cacheados del escudo (azul) y del powerup de dano (amarillo)
    private BufferedImage tintedShield;
    private BufferedImage tintedShieldBase;
    private BufferedImage tintedDamage;
    private BufferedImage tintedDamageBase;

    // Sprites que se dibujan encima del jugador
    private static final BufferedImage SHIELD_SPRITE = loadSprite(Config.POWERUP_SHIELD_OVERLAY);
    private static final BufferedImage SKULL_SPRITE = loadSprite(Config.POWERUP_SKULL_OVERLAY);

    // Centro del jugador en el mundo, recalculado cada frame
    private int middlex, middley;

    // Radio del cuadrado usado por el dibujo de respaldo
    private final double diagonal;

    public Player(double x, double y, int h, int w, Progress progress) {
        super(x, y, h, w);
        this.progress = progress;
        diagonal = w * Math.sqrt(2) / 2;

        this.maxHp = Config.PLAYER_HP + progress.extraLife();
        this.hp = maxHp;
        this.mines = progress.initialMines();
        updateCenter();
    }

    // ------------------------------------------------------------------
    // Logica
    // ------------------------------------------------------------------

    public void update(KeyHandler in) {
        long now = System.currentTimeMillis();

        // Inmovilizado mientras un zombie lo tiene agarrado: no se mueve, no gira
        // ni dispara. GamePanel resuelve el zafado (alternar A/D).
        if (grabbed) {
            dashing = false;
            vx = 0;
            vy = 0;
            updateCenter();
            return;
        }

        // --- Cambio de arma (2 ranuras) ---
        if (in.wasPressed(Config.KEY_SWITCH_WEAPON)) {
            progress.toggleSlot();
            reloading = false;   // cambiar de arma cancela la recarga en curso
        }

        // --- Recarga (gasta balas de la reserva del arma activa) ---
        if (reloading) {
            if (now - startReload >= reloadDuration()) {
                reloading = false;
                progress.reload();
            }
        } else if (in.wasPressed(Config.KEY_RELOAD)
                && progress.getMagazine() < progress.magSize()
                && progress.canReload()) {
            startReload(now);
        }

        // --- Disparo ---
        boolean fire = in.isDown(Config.KEY_FIRE);
        if (fire && !reloading && progress.getMagazine() > 0
                && now - lastShotTime >= cooldownShot()) {
            shoot();
            lastShotTime = now;
            progress.consumeBullet();
            if (progress.getMagazine() == 0 && Config.AUTO_RELOAD && progress.canReload()) {
                startReload(now);
            }
        } else if (fire && !reloading && progress.getMagazine() == 0
                && Config.AUTO_RELOAD && progress.canReload()) {
            startReload(now);
        }

        // --- Rotacion ---
        if (in.isDown(Config.KEY_ROTATE_RIGHT, Config.KEY_ROTATE_RIGHT_ALT)) {
            rotationAngle += Config.PLAYER_ROTATION_STEP;
        }
        if (in.isDown(Config.KEY_ROTATE_LEFT, Config.KEY_ROTATE_LEFT_ALT)) {
            rotationAngle -= Config.PLAYER_ROTATION_STEP;
        }

        // --- Dash (nodo "Esquiva") ---
        if (progress.dash() && in.wasPressed(Config.KEY_DASH) && now >= dashReadyAt) {
            dashUntil = now + Config.DASH_DURATION_MS;
            dashReadyAt = now + (long) (Config.DASH_COOLDOWN_MS * progress.dashReloadMultiplier());
        }
        dashing = now < dashUntil;

        // --- Movimiento ---
        boolean upDown = in.isDown(Config.KEY_MOVE_UP, Config.KEY_MOVE_UP_ALT);
        boolean downDown = in.isDown(Config.KEY_MOVE_DOWN, Config.KEY_MOVE_DOWN_ALT);

        double speed = Config.PLAYER_SPEED * progress.speedMultiplier();
        if (dashing) {
            speed *= Config.DASH_SPEED_MULT;
        }
        if (now < slowUntil) {
            speed *= slowFactor;
        }

        double dir = 0;
        if (upDown) {
            dir += 1;
        }
        if (downDown) {
            dir -= 1;
        }

        vx = dir * speed * Math.sin(Math.toRadians(rotationAngle));
        vy = dir * speed * Math.cos(Math.toRadians(rotationAngle));

        x += vx;
        y += vy;

        vx = 0;
        vy = 0;

        // Sonido de pasos mientras el jugador se mueve (cada cierto tiempo)
        if ((upDown || downDown) && now - lastWalkSoundTime >= Config.PLAYER_WALK_SOUND_INTERVAL_MS) {
            SoundPlayer.play(Config.SOUND_PLAYER_WALK);
            lastWalkSoundTime = now;
        }

        // --- Regeneracion (nodo "Regeneracion") ---
        if (progress.regeneration() && !dead && hp < maxHp
                && now - lastCombatTime > Config.PLAYER_REGEN_COMBAT_DELAY_MS) {
            if (now - lastRegenTime >= 1000) {
                hp = Math.min(maxHp, hp + Config.PLAYER_REGEN_PER_SEC);
                lastRegenTime = now;
            }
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

        // El escudo temporal bloquea todo el dano mientras dura
        if (isShieldActive()) {
            return false;
        }

        long now = System.currentTimeMillis();

        // Invulnerable durante el dash (nodo "Fantasma")
        if (now < dashUntil && progress.dashInvulnerable()) {
            return false;
        }

        if (now - lastDamageTime < Config.PLAYER_DAMAGE_COOLDOWN_MS) {
            return false;
        }
        lastDamageTime = now;
        lastCombatTime = now;

        int dmg = (int) Math.round(amount * progress.receivedDamageMultiplier());
        hp -= dmg;
        flash();
        SoundPlayer.play(Config.SOUND_PLAYER_HIT);

        if (hp <= 0) {
            // Segunda oportunidad: revive una vez por partida con 30% de vida
            if (progress.secondChance() && !alreadyRevived) {
                alreadyRevived = true;
                hp = Math.max(1, (int) (maxHp * 0.3));
                return true;
            }
            hp = 0;
            dead = true;
        }
        return true;
    }

    // Ralentiza al jugador (por ejemplo, al tocar un zombie tanque)
    public void slow(double factor, long durationMs) {
        slowFactor = Math.max(0.1, factor);
        slowUntil = System.currentTimeMillis() + durationMs;
    }

    // Marca al jugador como agarrado por un zombie (lo inmoviliza)
    public void setGrabbed(boolean grabbed) {
        this.grabbed = grabbed;
    }

    public boolean isGrabbed() {
        return grabbed;
    }

    // ------------------------------------------------------------------
    // Recarga y municion
    // ------------------------------------------------------------------

    private void startReload(long now) {
        reloading = true;
        startReload = now;
    }

    private long reloadDuration() {
        return (long) (Config.PLAYER_RELOAD_MS * progress.reloadMultiplier());
    }

    private long cooldownShot() {
        return (long) (Config.PLAYER_FIRE_COOLDOWN_MS * progress.currentWeapon().multFireRate
                * progress.fireRateMultiplier());
    }

    public int magSize() {
        return progress.magSize();
    }

    // ------------------------------------------------------------------
    // Curacion, minas y consultas para la tienda
    // ------------------------------------------------------------------

    public void heal(int amount) {
        hp = Math.min(maxHp, hp + amount);
    }

    // True si la tienda todavia puede subirle la vida maxima (no ha llegado al tope)
    public boolean canIncreaseMaxHp() {
        return maxHpPurchased < Config.SHOP_MAXHP_CAP;
    }

    // Sube la vida maxima respetando el tope total comprable. Devuelve true si
    // realmente subio algo.
    public boolean increaseMaxHp(int amount) {
        int margin = Config.SHOP_MAXHP_CAP - maxHpPurchased;
        if (margin <= 0) {
            return false;
        }
        int real = Math.min(amount, margin);
        maxHpPurchased += real;
        maxHp += real;
        hp += real;
        return true;
    }

    public int getPurchasedMaxHp() {
        return maxHpPurchased;
    }

    // Se llama al cambiar de arma: cancela la recarga en curso (cada arma
    // conserva su propio cargador y reserva en Progreso).
    public void onWeaponChange() {
        reloading = false;
    }

    public void addMines(int amount) {
        mines += amount;
    }

    public boolean useMine() {
        if (mines <= 0) {
            return false;
        }
        mines--;
        return true;
    }

    // ------------------------------------------------------------------
    // Powerups
    // ------------------------------------------------------------------

    // Activa (o renueva) el escudo temporal
    public void activateShield(long durationMs) {
        shieldUntil = Math.max(shieldUntil, System.currentTimeMillis() + durationMs);
    }

    // Activa (o renueva) el powerup de dano x1.5
    public void activateDamagePowerUp(long durationMs) {
        damagePowerUpUntil = Math.max(damagePowerUpUntil, System.currentTimeMillis() + durationMs);
    }

    public boolean isShieldActive() {
        return System.currentTimeMillis() < shieldUntil;
    }

    public boolean isDamagePowerUpActive() {
        return System.currentTimeMillis() < damagePowerUpUntil;
    }

    // Multiplicador que se aplica al dano de las balas
    public double powerUpDamageMultiplier() {
        return isDamagePowerUpActive() ? Config.POWERUP_DAMAGE_MULT : 1.0;
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------

    @Override
    public void draw(Graphics2D g2) {
        updateCenter();

        BufferedImage sprite = progress.currentWeapon().image;
        if (sprite != null) {
            drawSprite(g2, sprite);
        } else {
            drawFallbackShape(g2);
        }

        drawPowerUpEffects(g2);
    }

    // Dibuja el sprite centrado en la posicion y rotado segun el angulo
    private void drawSprite(Graphics2D g2, BufferedImage sprite) {
        BufferedImage image = sprite;
        if (isFlashing()) {
            if (tintedSprite == null || tintedSpriteBase != sprite) {
                tintedSprite = tintRed(sprite);
                tintedSpriteBase = sprite;
            }
            image = tintedSprite;
        } else if (isShieldActive() && isDamagePowerUpActive()) {
            // Con los dos activos, alterna azul y amarillo
            image = yellowBlink() ? tintYellow(sprite) : tintBlue(sprite);
        } else if (isShieldActive()) {
            image = tintBlue(sprite);
        } else if (isDamagePowerUpActive() && yellowBlink()) {
            image = tintYellow(sprite);
        }

        AffineTransform original = g2.getTransform();
        g2.rotate(Math.toRadians(rotationAngle), middlex, -middley);
        g2.drawImage(image, middlex - w / 2, -middley - h / 2, w, h, null);
        g2.setTransform(original);
    }

    // Dibuja el escudo y/o la calavera encima del jugador
    private void drawPowerUpEffects(Graphics2D g2) {
        long now = System.currentTimeMillis();

        if (isShieldActive()) {
            double pulse = 1.0 + 0.035 * Math.sin(now / 170.0);
            int size = (int) Math.round(Math.max(w, h) * Config.POWERUP_SHIELD_VISUAL_SCALE * pulse);
            int cx = middlex;
            int cy = -middley;
            if (SHIELD_SPRITE != null) {
                g2.drawImage(SHIELD_SPRITE, cx - size / 2, cy - size / 2, size, size, null);
            } else {
                g2.setColor(new Color(80, 150, 255, 110));
                g2.fillOval(cx - size / 2, cy - size / 2, size, size);
            }
        }

        if (isDamagePowerUpActive()) {
            int size = (int) Math.round(w * Config.POWERUP_SKULL_VISUAL_SCALE);
            int bob = (int) Math.round(Math.sin(now / 160.0) * 3);
            int cx = middlex;
            int y = -middley - h / 2 - size + bob;
            if (SKULL_SPRITE != null) {
                g2.drawImage(SKULL_SPRITE, cx - size / 2, y, size, size, null);
            } else {
                g2.setColor(new Color(255, 225, 60));
                g2.fillOval(cx - size / 2, y, size, size);
            }
        }
    }

    private boolean yellowBlink() {
        long interval = Math.max(1, Config.POWERUP_DAMAGE_BLINK_MS);
        return (System.currentTimeMillis() / interval) % 2 == 0;
    }

    private BufferedImage tintBlue(BufferedImage sprite) {
        if (tintedShield == null || tintedShieldBase != sprite) {
            tintedShield = tint(sprite, Config.POWERUP_SHIELD_TINT, Config.POWERUP_SHIELD_TINT_ALPHA);
            tintedShieldBase = sprite;
        }
        return tintedShield;
    }

    private BufferedImage tintYellow(BufferedImage sprite) {
        if (tintedDamage == null || tintedDamageBase != sprite) {
            tintedDamage = tint(sprite, Config.POWERUP_DAMAGE_TINT, Config.POWERUP_DAMAGE_TINT_ALPHA);
            tintedDamageBase = sprite;
        }
        return tintedDamage;
    }

    // Dibujo clasico de respaldo (cuando no hay sprite disponible)
    private void drawFallbackShape(Graphics2D g2) {
        int[] pointsX = new int[4];
        int[] pointsY = new int[4];

        for (int i = 0; i < pointsX.length; i++) {
            pointsX[i] = (int) (diagonal * Math.cos(Math.toRadians(rotationAngle + 45 + 90 * i))) + middlex;
            pointsY[i] = (int) (diagonal * Math.sin(Math.toRadians(rotationAngle + 45 + 90 * i))) - middley;
        }

        int[] frentesX = new int[2];
        int[] frentesY = new int[2];

        for (int i = 0; i < frentesX.length; i++) {
            frentesX[i] = (int) (diagonal * Math.cos(Math.toRadians(rotationAngle + 180 + 45 + 90 * i))) + middlex;
            frentesY[i] = (int) (diagonal * Math.sin(Math.toRadians(rotationAngle + 180 + 45 + 90 * i))) - middley;
        }

        g2.setColor(Color.BLUE);

        Polygon rectangle = new Polygon(pointsX, pointsY, 4);
        g2.draw(rectangle);

        g2.setColor(Color.RED);
        g2.drawLine(frentesX[0], frentesY[0], frentesX[1], frentesY[1]);
    }

    // ------------------------------------------------------------------
    // Disparo
    // ------------------------------------------------------------------

    public void shoot() {
        Weapon weapon = progress.currentWeapon();
        int numberBullets = 1 + weapon.extraBullets + progress.extraBullets();
        int damage = (int) Math.round(Config.BULLET_DAMAGE * weapon.multDamage
                * progress.damageMultiplier() * powerUpDamageMultiplier());
        int penetrations = weapon.extraPenetration + progress.extraPenetration();

        for (int i = 0; i < numberBullets; i++) {
            // Las balas extra salen con un pequeno abanico
            double deviation = numberBullets == 1 ? 0 : Math.toRadians((i - (numberBullets - 1) / 2.0) * 6);
            double rad = Math.toRadians(rotationAngle) + deviation;

            double spawnX = middlex + Config.BULLET_SPAWN_DISTANCE * Math.sin(rad);
            double spawnY = -middley - Config.BULLET_SPAWN_DISTANCE * Math.cos(rad);

            double bulletvx = Config.BULLET_SPEED * Math.sin(rad);
            double bulletvy = -Config.BULLET_SPEED * Math.cos(rad);

            bullets.add(new Bullet(spawnX, spawnY, bulletvx, bulletvy, damage, penetrations));
        }
        SoundPlayer.play(weapon.soundShot);
    }

    // ------------------------------------------------------------------
    // Consultas (HUD y sistema de juego)
    // ------------------------------------------------------------------

    public List<Bullet> getBullets() {
        return bullets;
    }

    public int getMiddlex() {
        return middlex;
    }

    public int getMiddley() {
        return middley;
    }

    // Coloca el centro del jugador en coordenadas del mundo (+y hacia abajo).
    // Se usa, por ejemplo, para mantenerlo dentro de los limites del mapa.
    public void setCenter(double cx, double cy) {
        x = Math.round(cx) - w / 2;
        y = -Math.round(cy) - w / 2;
        updateCenter();
    }

    // Desplaza al jugador en coordenadas del mundo (+y hacia abajo). Se usa para
    // resolver colisiones conservando la posicion subpixel (no se redondea).
    public void move(double dx, double dy) {
        x += dx;
        y -= dy;
        updateCenter();
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getAmmo() {
        return progress.getMagazine();
    }

    // Balas de reserva del arma activa (la Pistola no gasta reserva)
    public int getReserve() {
        return progress.getReserve();
    }

    public boolean infiniteAmmo() {
        return progress.infiniteAmmo();
    }

    public boolean isReloading() {
        return reloading;
    }

    public int getMines() {
        return mines;
    }

    public double getReloadProgress() {
        if (!reloading) {
            return 0;
        }
        return Math.min(1, (System.currentTimeMillis() - startReload) / (double) reloadDuration());
    }

    public boolean isDashReady() {
        return System.currentTimeMillis() >= dashReadyAt;
    }

    public boolean isDead() {
        return dead;
    }

    // ------------------------------------------------------------------
    // Recursos
    // ------------------------------------------------------------------

    private static BufferedImage loadSprite(String path) {
        try (InputStream in = Player.class.getResourceAsStream(path)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
