package Logic.Entities;

import Events.SoundPlayer;
import Logic.Config;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Enemigo que persigue al jugador girando para mirarlo.
 *
 * <p>Su comportamiento (vida, velocidad, sprite, dano, puntos...) lo define un
 * {@link ZombieType}. Ademas, {@link ZombieType#skill} activa un ataque o
 * comportamiento especial:</p>
 * <ul>
 *   <li>{@link Skill#BRUTE}: doble embestida, salto con escombros y rugido.</li>
 *   <li>{@link Skill#SPITTER}: rafaga de escupitajos, bomba y nube de acido.</li>
 *   <li>{@link Skill#KING}: invoca refuerzos, aura de ralentizacion,
 *       teletransporte con lluvia de proyectiles e invocacion de emergencia.</li>
 *   <li>{@link Skill#GRABBER}: se lanza y agarra al jugador.</li>
 *   <li>{@link Skill#GHOST}: se vuelve semi-transparente a intervalos.</li>
 * </ul>
 */
public class Enemy extends Entity {

    // Fases del ataque del Bruto
    private enum BrutePhase { CHASING, TELEGRAPH, CHARGE, JUMP, WAVE, ROAR }

    private static final BufferedImage WAVE_SPRITE = loadSprite(Config.WAVE_SPRITE);
    private static final BufferedImage TELEGRAPH_SPRITE = loadSprite(Config.BRUTE_TELEGRAPH_SPRITE);

    private final Player player;
    private final ZombieType type;
    private final BufferedImage sprite;
    private final int maxHp;
    private final List<Projectile> projectiles = new ArrayList<>();
    private final List<AcidCloud> clouds = new ArrayList<>();

    private int hp;
    private int rotationAngle = 0;
    private boolean alive = true;
    private boolean rewardClaimed = false;
    private long lastShotTime = 0;

    // --- Bruto ---
    private BrutePhase phaseBrute = BrutePhase.CHASING;
    private long phaseBruteStart = 0;
    private long nextAttackBrute = 0;
    private long nextRoar = 0;
    private int chargesRemaining = 0;
    private boolean roarHealed = false;
    private double bruteDirX, bruteDirY;
    private boolean waveApplied = false;

    // --- Escupidor ---
    private long nextBomb = 0;
    private long nextCloud = 0;

    // --- Agarraador ---
    private boolean grabbing = false;
    private long grabReadyAt = 0;
    private long lungeUntil = 0;
    private long nextLunge = 0;

    // --- Rey ---
    private int summonsPending = 0;
    private long nextSummon = 0;
    private long nextPulse = 0;
    private long pulseStart = 0;
    private long nextTeleport = 0;
    private long rainEnd = 0;
    private long nextRain = 0;
    private int rainRemaining = 0;
    private boolean emergencyUsed = false;

    // --- Fantasma ---
    private boolean transparent = false;
    private long nextToggleGhost = 0;

    // Copia del sprite con tinte rojo (se crea la primera vez que recibe dano)
    private BufferedImage tintedSprite;

    public Enemy(double x, double y, Player player, ZombieType type) {
        super(x, y, type.size, type.size);
        this.player = player;
        this.type = type;
        this.sprite = loadSprite(type.sprite);
        this.hp = type.hp;
        this.maxHp = type.hp;
    }

    // ------------------------------------------------------------------
    // Logica
    // ------------------------------------------------------------------

    @Override
    public void update() {
        if (!alive) {
            return;
        }

        long now = System.currentTimeMillis();

        // Las nubes de acido viven y caducan con el enemigo que las creo
        for (AcidCloud n : clouds) {
            n.update();
        }
        clouds.removeIf(n -> !n.isActive());

        // El fantasma alterna su transparencia (recibe dano igualmente)
        if (type.skill == Skill.GHOST) {
            updateGhost(now);
        }

        // El Bruto tiene su propia maquina de estados
        if (type.skill == Skill.BRUTE) {
            updateBrute(now);
            return;
        }

        // Movimiento base (persecucion; el agarrador se lanza)
        if (type.skill == Skill.GRABBER) {
            updateGrabber(now);
        } else {
            chase(1.0);
        }

        // El Rey pide refuerzos, ralentiza, se teletransporta y hace llover
        if (type.skill == Skill.KING) {
            updateKing(now);
        }

        // El escupidor tiene ataques propios; el resto de tiradores disparan
        if (type.skill == Skill.SPITTER) {
            updateSpitter(now);
        } else if (type.shoots) {
            updateShooting(now);
        }
    }

    // Persigue al jugador girando para mirarlo. multVelocidad permite reutilizar
    // el movimiento base para el lanzamiento del agarrador.
    private void chase(double multSpeed) {
        double targetX = player.getMiddlex();
        double targetY = -player.getMiddley();
        double centerX = x + w / 2.0;
        double centerY = y + h / 2.0;

        double dx = targetX - centerX;
        double dy = targetY - centerY;

        // Gira para mirar al jugador (misma convencion que el jugador: 0 = arriba)
        rotationAngle = (int) Math.toDegrees(Math.atan2(dx, -dy));

        double dist = Math.hypot(dx, dy);
        if (dist > 1) {
            x += dx / dist * type.speed * multSpeed;
            y += dy / dist * type.speed * multSpeed;
        }
    }

    // ------------------------------------------------------------------
    // Agarraador
    // ------------------------------------------------------------------

    private void updateGrabber(long now) {
        if (grabbing) {
            return;   // GamePanel lo mantiene pegado al jugador mientras lo agarra
        }

        double dx = player.getMiddlex() - (x + w / 2.0);
        double dy = -player.getMiddley() - (y + h / 2.0);
        double dist = Math.hypot(dx, dy);

        if (now < lungeUntil) {
            chase(Config.GRAB_LUNGE_MULT);          // se lanza a por el jugador
        } else {
            chase(1.0);
            if (dist <= Config.GRAB_LUNGE_RANGE && now >= nextLunge) {
                lungeUntil = now + Config.GRAB_LUNGE_MS;
                nextLunge = now + Config.GRAB_COOLDOWN_MS;
            }
        }
    }

    // True si puede iniciar un agarre (es de tipo agarrador, no agarra ya y ha
    // pasado su tiempo de espera)
    public boolean canGrab() {
        return type.skill == Skill.GRABBER && !grabbing
                && System.currentTimeMillis() >= grabReadyAt;
    }

    public void startGrab() {
        grabbing = true;
        lungeUntil = 0;
    }

    public void endGrab() {
        grabbing = false;
        long now = System.currentTimeMillis();
        grabReadyAt = now + Config.GRAB_COOLDOWN_MS;
        nextLunge = now + Config.GRAB_COOLDOWN_MS;
    }

    // ------------------------------------------------------------------
    // Rey
    // ------------------------------------------------------------------

    private void updateKing(long now) {
        double cx = x + w / 2.0;
        double cy = y + h / 2.0;
        double distPlayer = Math.hypot(player.getMiddlex() - cx, -player.getMiddley() - cy);

        // Aura continua: ralentiza al jugador mientras este cerca del Rey
        if (distPlayer <= Config.KING_AURA_RADIUS) {
            player.slow(Config.KING_AURA_FACTOR, Config.KING_AURA_SLOW_MS);
        }

        // Invocaciones periodicas (mas rapidas que antes)
        if (nextSummon == 0) {
            nextSummon = now + Config.KING_SUMMON_INTERVAL_MS;
        } else if (now >= nextSummon) {
            summonsPending += 1;
            nextSummon = now + Config.KING_SUMMON_INTERVAL_MS;
        }

        // Invocacion de emergencia: al bajar de la mitad de la vida llama de golpe
        if (!emergencyUsed && hp <= maxHp * Config.KING_EMERGENCY_THRESHOLD) {
            emergencyUsed = true;
            summonsPending += Config.KING_EMERGENCY_SUMMON;
            SoundPlayer.play(Config.SOUND_KING_SUMMON);
        }

        // Pulso de ralentizacion en area (con anillo visible)
        if (nextPulse == 0) {
            nextPulse = now + Config.KING_PULSE_INTERVAL_MS;
        } else if (now >= nextPulse) {
            nextPulse = now + Config.KING_PULSE_INTERVAL_MS;
            pulseStart = now;
            SoundPlayer.play(Config.SOUND_KING_PULSE);
            if (distPlayer <= Config.KING_PULSE_RADIUS) {
                player.slow(Config.KING_PULSE_FACTOR, Config.KING_PULSE_MS);
            }
        }

        // Teletransporte + lluvia de proyectiles
        if (nextTeleport == 0) {
            nextTeleport = now + Config.KING_TELEPORT_COOLDOWN_MS;
        } else if (now >= nextTeleport && now >= rainEnd) {
            nextTeleport = now + Config.KING_TELEPORT_COOLDOWN_MS;
            teleport();
            startRain(now);
        }

        // Lluvia en curso: van cayendo los proyectiles escalonados
        if (rainRemaining > 0 && now < rainEnd && now >= nextRain) {
            dropRainDrop();
            rainRemaining--;
            nextRain = now + Config.KING_RAIN_MS / Math.max(1, Config.KING_RAIN_TOTAL);
        }
    }

    // Reaparece a cierta distancia aleatoria del jugador
    private void teleport() {
        double angle = Math.random() * Math.PI * 2;
        double dist = Config.KING_TELEPORT_DIST_MIN
                + Math.random() * (Config.KING_TELEPORT_DIST_MAX - Config.KING_TELEPORT_DIST_MIN);
        double cx = player.getMiddlex() + Math.cos(angle) * dist;
        double cy = -player.getMiddley() + Math.sin(angle) * dist;
        x = cx - w / 2.0;
        y = cy - h / 2.0;
        SoundPlayer.play(Config.SOUND_KING_TELEPORT);
    }

    private void startRain(long now) {
        rainEnd = now + Config.KING_RAIN_MS;
        rainRemaining = Config.KING_RAIN_TOTAL;
        nextRain = now;
    }

    // Suelta un proyectil que cae desde arriba hacia una posicion aleatoria
    // alrededor del jugador
    private void dropRainDrop() {
        double angle = Math.random() * Math.PI * 2;
        double r = Math.random() * Config.KING_RAIN_RADIUS;
        double tx = player.getMiddlex() + Math.cos(angle) * r;
        double ty = -player.getMiddley() + Math.sin(angle) * r;
        projectiles.add(new Projectile(tx - Config.ENEMY_BULLET_SIZE / 2.0, ty - 420, 0,
                Config.ENEMY_BULLET_SPEED * 1.6, Config.KING_RAIN_DAMAGE));
    }

    // Devuelve cuantos refuerzos han pedido los enemigos (Rey y rugido del
    // Bruto) y lo reinicia. GamePanel lo usa para anadirlos a la lista.
    public int consumeSummons() {
        int n = summonsPending;
        summonsPending = 0;
        return n;
    }

    // ------------------------------------------------------------------
    // Escupidor: rafaga, bomba de acido y nube
    // ------------------------------------------------------------------

    private void updateSpitter(long now) {
        if (now - lastShotTime >= Config.ENEMY_SHOOT_INTERVAL_MS) {
            lastShotTime = now;
            shootBurst();
        }

        if (nextBomb == 0) {
            nextBomb = now + Config.SPITTER_BOMB_COOLDOWN_MS;
        } else if (now >= nextBomb) {
            nextBomb = now + Config.SPITTER_BOMB_COOLDOWN_MS;
            throwBomb();
        }

        if (nextCloud == 0) {
            nextCloud = now + Config.SPITTER_CLOUD_COOLDOWN_MS;
        } else if (now >= nextCloud) {
            nextCloud = now + Config.SPITTER_CLOUD_COOLDOWN_MS;
            throwCloud();
        }
    }

    // Varios escupitajos en abanico; cada uno deja su charca al caer
    private void shootBurst() {
        double cx = x + w / 2.0;
        double cy = y + h / 2.0;
        double dx = player.getMiddlex() - cx;
        double dy = -player.getMiddley() - cy;

        int n = Config.SPITTER_BURST;
        double paso = Math.toRadians(Config.SPITTER_BURST_FAN);
        for (int i = 0; i < n; i++) {
            double off = (i - (n - 1) / 2.0) * paso;
            double ca = Math.cos(off);
            double sa = Math.sin(off);
            double rx = dx * ca - dy * sa;
            double ry = dx * sa + dy * ca;
            double d = Math.max(1, Math.hypot(rx, ry));
            projectiles.add(new Projectile(cx, cy, rx / d * Config.ENEMY_BULLET_SPEED,
                    ry / d * Config.ENEMY_BULLET_SPEED, Config.ENEMY_BULLET_DAMAGE, true));
        }
        SoundPlayer.play(Config.SOUND_SPITTER_SPIT);
    }

    // Bomba mas lenta que deja una explosion grande al caer
    private void throwBomb() {
        double cx = x + w / 2.0;
        double cy = y + h / 2.0;
        double dx = player.getMiddlex() - cx;
        double dy = -player.getMiddley() - cy;
        double d = Math.max(1, Math.hypot(dx, dy));
        double v = Config.ENEMY_BULLET_SPEED * 0.7;
        projectiles.add(Projectile.bomb(cx, cy, dx / d * v, dy / d * v));
        SoundPlayer.play(Config.SOUND_SPITTER_SPIT);
    }

    // Deja una nube de acido cerca del jugador
    private void throwCloud() {
        double angle = Math.random() * Math.PI * 2;
        double dist = 60 + Math.random() * 120;
        double nx = player.getMiddlex() + Math.cos(angle) * dist;
        double ny = -player.getMiddley() + Math.sin(angle) * dist;
        clouds.add(new AcidCloud(nx - Config.SPITTER_CLOUD_SIZE / 2.0,
                ny - Config.SPITTER_CLOUD_SIZE / 2.0));
    }

    // ------------------------------------------------------------------
    // Fantasma
    // ------------------------------------------------------------------

    private void updateGhost(long now) {
        if (nextToggleGhost == 0) {
            nextToggleGhost = now + Config.GHOST_INTERVAL_MS;
        } else if (now >= nextToggleGhost) {
            transparent = !transparent;
            nextToggleGhost = now + Config.GHOST_INTERVAL_MS;
        }
    }

    // ------------------------------------------------------------------
    // Bruto: telegrafia -> doble embestida -> salto + escombros/onda, y rugido
    // ------------------------------------------------------------------

    private void updateBrute(long now) {
        double cx = x + w / 2.0;
        double cy = y + h / 2.0;
        double dx = player.getMiddlex() - cx;
        double dy = -player.getMiddley() - cy;
        double dist = Math.hypot(dx, dy);
        rotationAngle = (int) Math.toDegrees(Math.atan2(dx, -dy));

        switch (phaseBrute) {
            case CHASING -> {
                if (dist > 1) {
                    x += dx / dist * type.speed;
                    y += dy / dist * type.speed;
                }
                if (now >= nextAttackBrute && dist <= Config.BRUTE_ATTACK_RANGE) {
                    if (nextRoar == 0) {
                        nextRoar = now + Config.BRUTE_ROAR_COOLDOWN_MS;
                    }
                    if (now >= nextRoar) {
                        phaseBrute = BrutePhase.ROAR;
                        phaseBruteStart = now;
                        roarHealed = false;
                    } else {
                        phaseBrute = BrutePhase.TELEGRAPH;
                        phaseBruteStart = now;
                        chargesRemaining = Config.BRUTE_CHARGES;
                    }
                }
            }
            case ROAR -> {
                if (!roarHealed) {
                    roarHealed = true;
                    hp = Math.min(maxHp, hp + Config.BRUTE_ROAR_HEAL);
                    summonsPending += Config.BRUTE_ROAR_SUMMON;
                    SoundPlayer.play(Config.SOUND_BRUTE_ROAR);
                }
                if (now - phaseBruteStart >= Config.BRUTE_ROAR_MS) {
                    phaseBrute = BrutePhase.CHASING;
                    nextAttackBrute = now + Config.BRUTE_ATTACK_COOLDOWN_MS;
                    nextRoar = now + Config.BRUTE_ROAR_COOLDOWN_MS;
                }
            }
            case TELEGRAPH -> {
                if (now - phaseBruteStart >= Config.BRUTE_TELEGRAPH_MS) {
                    double d = Math.max(1, dist);
                    bruteDirX = dx / d;         // fija la direccion justo antes de embestir
                    bruteDirY = dy / d;
                    phaseBrute = BrutePhase.CHARGE;
                    phaseBruteStart = now;
                    SoundPlayer.play(Config.SOUND_BRUTE_CHARGE);
                }
            }
            case CHARGE -> {
                x += bruteDirX * Config.BRUTE_CHARGE_SPEED;
                y += bruteDirY * Config.BRUTE_CHARGE_SPEED;
                if (now - phaseBruteStart >= Config.BRUTE_CHARGE_MS) {
                    chargesRemaining--;
                    if (chargesRemaining > 0) {
                        // Segunda embestida seguida: re-apunta al jugador y vuelve a cargar
                        double d = Math.max(1, dist);
                        bruteDirX = dx / d;
                        bruteDirY = dy / d;
                        phaseBruteStart = now;
                    } else {
                        phaseBrute = BrutePhase.JUMP;
                        phaseBruteStart = now;
                    }
                }
            }
            case JUMP -> {
                if (now - phaseBruteStart >= 2 * Config.BRUTE_JUMP_MS) {
                    phaseBrute = BrutePhase.WAVE;
                    phaseBruteStart = now;
                    waveApplied = false;
                    nextAttackBrute = now + Config.BRUTE_ATTACK_COOLDOWN_MS;
                    SoundPlayer.play(Config.SOUND_BRUTE_WAVE);
                    throwDebris(cx, cy);
                }
            }
            case WAVE -> {
                if (!waveApplied) {
                    waveApplied = true;
                    if (Math.hypot(player.getMiddlex() - cx, -player.getMiddley() - cy)
                            <= Config.BRUTE_WAVE_RADIUS) {
                        player.damage(Config.BRUTE_WAVE_DAMAGE);
                    }
                }
                if (now - phaseBruteStart >= Config.BRUTE_WAVE_MS) {
                    phaseBrute = BrutePhase.CHASING;
                }
            }
        }
    }

    // Lanza escombros en todas direcciones al aterrizar
    private void throwDebris(double cx, double cy) {
        int n = Config.BRUTE_DEBRIS_COUNT;
        double medio = Config.ENEMY_BULLET_SIZE / 2.0;
        for (int i = 0; i < n; i++) {
            double angle = 2 * Math.PI * i / n;
            projectiles.add(Projectile.debris(cx - medio, cy - medio,
                    Math.cos(angle) * Config.BRUTE_DEBRIS_SPEED,
                    Math.sin(angle) * Config.BRUTE_DEBRIS_SPEED));
        }
    }

    // Desplazamiento vertical (visual) del salto del Bruto
    private double bruteDy() {
        if (type.skill != Skill.BRUTE || phaseBrute != BrutePhase.JUMP) {
            return 0;
        }
        double t = (System.currentTimeMillis() - phaseBruteStart) / (double) (2 * Config.BRUTE_JUMP_MS);
        return -Math.sin(Math.max(0, Math.min(1, t)) * Math.PI) * Config.BRUTE_JUMP_HEIGHT;
    }

    // ------------------------------------------------------------------
    // Disparo (zombie tirador y, por compatibilidad, escupitajo simple)
    // ------------------------------------------------------------------

    private void updateShooting(long now) {
        if (now - lastShotTime >= Config.ENEMY_SHOOT_INTERVAL_MS) {
            lastShotTime = now;
            shoot();
        }
    }

    // Lanza un proyectil hacia el jugador. El escupidor deja charca al caer.
    private void shoot() {
        double cx = x + w / 2.0;
        double cy = y + h / 2.0;
        double dx = player.getMiddlex() - cx;
        double dy = -player.getMiddley() - cy;
        double dist = Math.max(1, Math.hypot(dx, dy));
        double vx = dx / dist * Config.ENEMY_BULLET_SPEED;
        double vy = dy / dist * Config.ENEMY_BULLET_SPEED;

        boolean puddle = type.skill == Skill.SPITTER;
        projectiles.add(new Projectile(cx, cy, vx, vy, Config.ENEMY_BULLET_DAMAGE, puddle));
        if (puddle) {
            SoundPlayer.play(Config.SOUND_SPITTER_SPIT);
        }
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------

    @Override
    public void draw(Graphics2D g2) {
        if (!alive) {
            return;
        }

        double drawY = y + bruteDy();

        // Aviso de la embestida (telegrafia): marcador rojo creciente bajo el enemigo
        if (type.skill == Skill.BRUTE && phaseBrute == BrutePhase.TELEGRAPH) {
            double progress = Math.min(1.0,
                    (System.currentTimeMillis() - phaseBruteStart) / (double) Config.BRUTE_TELEGRAPH_MS);
            int rad = (int) (w * (0.7 + 0.6 * progress));
            int alpha = (int) (70 + 150 * progress);
            if (TELEGRAPH_SPRITE != null) {
                Composite orig = g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                        Math.min(1f, alpha / 255f)));
                g2.drawImage(TELEGRAPH_SPRITE, (int) (x + w / 2.0 - rad),
                        (int) (drawY + h / 2.0 - rad), rad * 2, rad * 2, null);
                g2.setComposite(orig);
            } else {
                g2.setColor(new Color(255, 60, 60, alpha));
                g2.fillOval((int) (x + w / 2.0 - rad), (int) (drawY + h / 2.0 - rad), rad * 2, rad * 2);
            }
        }

        Composite original = g2.getComposite();
        if (type.skill == Skill.GHOST && transparent) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Config.GHOST_ALPHA));
        }

        if (sprite != null) {
            BufferedImage image = sprite;
            if (isFlashing()) {
                if (tintedSprite == null) {
                    tintedSprite = tintRed(sprite);
                }
                image = tintedSprite;
            }

            AffineTransform originalTransform = g2.getTransform();
            g2.rotate(Math.toRadians(rotationAngle), x + w / 2.0, drawY + h / 2.0);
            g2.drawImage(image, (int) x, (int) drawY, w, h, null);
            g2.setTransform(originalTransform);
        } else {
            g2.setColor(type.boss ? Color.MAGENTA : Color.RED);
            g2.drawRect((int) x, (int) drawY, w, h);
        }

        g2.setComposite(original);

        // Anillos de area (onda del Bruto, rugido y pulso del Rey)
        long now = System.currentTimeMillis();
        if (type.skill == Skill.BRUTE && phaseBrute == BrutePhase.WAVE) {
            drawRing(g2, x + w / 2.0, y + h / 2.0,
                    (now - phaseBruteStart) / (double) Config.BRUTE_WAVE_MS, Config.BRUTE_WAVE_RADIUS);
        }
        if (type.skill == Skill.BRUTE && phaseBrute == BrutePhase.ROAR) {
            drawRing(g2, x + w / 2.0, y + h / 2.0,
                    (now - phaseBruteStart) / (double) Config.BRUTE_ROAR_MS, Config.KING_AURA_RADIUS);
        }
        if (type.skill == Skill.KING && pulseStart > 0
                && now - pulseStart < Config.KING_PULSE_WAVE_MS) {
            drawRing(g2, x + w / 2.0, y + h / 2.0,
                    (now - pulseStart) / (double) Config.KING_PULSE_WAVE_MS, Config.KING_PULSE_RADIUS);
        }

        drawHealthBar(g2);
    }

    // Anillo expansivo que se desvanece al crecer (onda del Bruto / pulso del Rey)
    private void drawRing(Graphics2D g2, double cx, double cy, double progress, double radiusMax) {
        progress = Math.max(0, Math.min(1, progress));
        int radius = (int) (radiusMax * progress);
        if (radius <= 1) {
            return;
        }
        Composite original = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) (1.0 - progress)));
        if (WAVE_SPRITE != null) {
            g2.drawImage(WAVE_SPRITE, (int) (cx - radius), (int) (cy - radius), radius * 2, radius * 2, null);
        } else {
            g2.setColor(new Color(255, 235, 170));
            g2.setStroke(new BasicStroke(4f));
            g2.drawOval((int) (cx - radius), (int) (cy - radius), radius * 2, radius * 2);
        }
        g2.setComposite(original);
    }

    // Barra de vida pequena sobre el enemigo (siempre en jefes, y al estar herido)
    private void drawHealthBar(Graphics2D g2) {
        if (!type.boss && hp >= maxHp) {
            return;
        }

        int barW = Math.max(24, w);
        int barH = type.boss ? 6 : 4;
        int barX = (int) x + (w - barW) / 2;
        int barY = (int) y - barH - 4;

        g2.setColor(new Color(0, 0, 0, 160));
        g2.fillRect(barX, barY, barW, barH);
        g2.setColor(type.boss ? new Color(220, 40, 40) : new Color(200, 60, 60));
        g2.fillRect(barX, barY, (int) (barW * (hp / (double) maxHp)), barH);
    }

    // ------------------------------------------------------------------
    // Dano y consultas
    // ------------------------------------------------------------------

    // Aplica dano. Cuando la vida llega a 0 el enemigo queda muerto.
    public void takeDamage(int amount) {
        if (!alive) {
            return;
        }

        hp -= amount;
        flash();
        SoundPlayer.play(type.hitSound);
        if (hp <= 0) {
            hp = 0;
            alive = false;
            SoundPlayer.play(type.deathSound);
        }
    }

    // Devuelve los puntos del enemigo una sola vez (cuando ya esta muerto).
    // Si todavia vive o ya se reclamaron, devuelve 0.
    public int claimReward() {
        if (alive || rewardClaimed) {
            return 0;
        }
        rewardClaimed = true;
        return type.points;
    }

    public List<Projectile> getProjectiles() {
        return projectiles;
    }

    public List<AcidCloud> getClouds() {
        return clouds;
    }

    public ZombieType getType() {
        return type;
    }

    // El Bruto hace mas dano al tocar mientras embiste
    public int getContactDamage() {
        if (type.skill == Skill.BRUTE && phaseBrute == BrutePhase.CHARGE) {
            return Config.BRUTE_CHARGE_DAMAGE;
        }
        return type.contactDamage;
    }

    public int getPoints() {
        return type.points;
    }

    public boolean slows() {
        return type.slows;
    }

    public boolean isAlive() {
        return alive;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    private static BufferedImage loadSprite(String path) {
        try (InputStream in = Enemy.class.getResourceAsStream(path)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
