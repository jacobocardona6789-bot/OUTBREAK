package Logica.Entidades;

import Eventos.SoundPlayer;
import Logica.Config;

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
 * {@link TipoZombie}. Ademas, {@link TipoZombie#habilidad} activa un ataque o
 * comportamiento especial:</p>
 * <ul>
 *   <li>{@link Habilidad#BRUTO}: embestida en linea recta y salto con onda.</li>
 *   <li>{@link Habilidad#ESCUPIDOR}: dispara proyectiles que dejan charca.</li>
 *   <li>{@link Habilidad#REY}: invoca refuerzos y ralentiza en area.</li>
 *   <li>{@link Habilidad#AGARRADOR}: se lanza y agarra al jugador.</li>
 *   <li>{@link Habilidad#FANTASMA}: se vuelve semi-transparente a intervalos.</li>
 * </ul>
 */
public class Enemy extends Entity {

    // Fases del ataque del Bruto
    private enum FaseBruto { PERSIGUIENDO, TELEGRAFIA, EMBESTIDA, SALTO, ONDA }

    private static final BufferedImage ONDA_SPRITE = loadSprite(Config.ONDA_SPRITE);

    private final Player player;
    private final TipoZombie tipo;
    private final BufferedImage sprite;
    private final int maxHp;
    private final List<Proyectil> proyectiles = new ArrayList<>();

    private int hp;
    private int rotationAngle = 0;
    private boolean alive = true;
    private boolean recompensaReclamada = false;
    private long lastShotTime = 0;

    // --- Bruto ---
    private FaseBruto faseBruto = FaseBruto.PERSIGUIENDO;
    private long faseBrutoInicio = 0;
    private long proximoAtaqueBruto = 0;
    private double brutoDirX, brutoDirY;
    private boolean ondaAplicada = false;

    // --- Agarraador ---
    private boolean agarrando = false;
    private long grabReadyAt = 0;
    private long lungeUntil = 0;
    private long proximoLunge = 0;

    // --- Rey ---
    private long proximaInvocacion = 0;
    private boolean invocacionPendiente = false;
    private long proximoPulso = 0;
    private long pulsoInicio = 0;

    // --- Fantasma ---
    private boolean transparente = false;
    private long proximoToggleFantasma = 0;

    // Copia del sprite con tinte rojo (se crea la primera vez que recibe dano)
    private BufferedImage tintedSprite;

    public Enemy(double x, double y, Player player, TipoZombie tipo) {
        super(x, y, tipo.tamano, tipo.tamano);
        this.player = player;
        this.tipo = tipo;
        this.sprite = loadSprite(tipo.sprite);
        this.hp = tipo.hp;
        this.maxHp = tipo.hp;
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

        // El fantasma alterna su transparencia (recibe dano igualmente)
        if (tipo.habilidad == Habilidad.FANTASMA) {
            actualizarFantasma(now);
        }

        // El Bruto tiene su propia maquina de estados
        if (tipo.habilidad == Habilidad.BRUTO) {
            updateBruto(now);
            return;
        }

        // Movimiento base (persecucion; el agarrador se lanza)
        if (tipo.habilidad == Habilidad.AGARRADOR) {
            updateAgarrador(now);
        } else {
            perseguir(1.0);
        }

        // El Rey pide refuerzos y lanza pulsos de ralentizacion
        if (tipo.habilidad == Habilidad.REY) {
            updateRey(now);
        }

        // Los enemigos que disparan lanzan proyectiles cada cierto tiempo
        if (tipo.dispara) {
            actualizarDisparo(now);
        }
    }

    // Persigue al jugador girando para mirarlo. multVelocidad permite reutilizar
    // el movimiento base para el lanzamiento del agarrador.
    private void perseguir(double multVelocidad) {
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
            x += dx / dist * tipo.velocidad * multVelocidad;
            y += dy / dist * tipo.velocidad * multVelocidad;
        }
    }

    // ------------------------------------------------------------------
    // Agarraador
    // ------------------------------------------------------------------

    private void updateAgarrador(long now) {
        if (agarrando) {
            return;   // GamePanel lo mantiene pegado al jugador mientras lo agarra
        }

        double dx = player.getMiddlex() - (x + w / 2.0);
        double dy = -player.getMiddley() - (y + h / 2.0);
        double dist = Math.hypot(dx, dy);

        if (now < lungeUntil) {
            perseguir(Config.GRAB_LUNGE_MULT);          // se lanza a por el jugador
        } else {
            perseguir(1.0);
            if (dist <= Config.GRAB_LUNGE_RANGE && now >= proximoLunge) {
                lungeUntil = now + Config.GRAB_LUNGE_MS;
                proximoLunge = now + Config.GRAB_COOLDOWN_MS;
            }
        }
    }

    // True si puede iniciar un agarre (es de tipo agarrador, no agarra ya y ha
    // pasado su tiempo de espera)
    public boolean puedeAgarrar() {
        return tipo.habilidad == Habilidad.AGARRADOR && !agarrando
                && System.currentTimeMillis() >= grabReadyAt;
    }

    public void iniciarAgarre() {
        agarrando = true;
        lungeUntil = 0;
    }

    public void terminarAgarre() {
        agarrando = false;
        long now = System.currentTimeMillis();
        grabReadyAt = now + Config.GRAB_COOLDOWN_MS;
        proximoLunge = now + Config.GRAB_COOLDOWN_MS;
    }

    public boolean isAgarrando() {
        return agarrando;
    }

    // ------------------------------------------------------------------
    // Rey
    // ------------------------------------------------------------------

    private void updateRey(long now) {
        if (proximaInvocacion == 0) {
            proximaInvocacion = now + Config.REY_SUMMON_INTERVAL_MS;
        } else if (now >= proximaInvocacion) {
            invocacionPendiente = true;
            proximaInvocacion = now + Config.REY_SUMMON_INTERVAL_MS;
        }

        if (proximoPulso == 0) {
            proximoPulso = now + Config.REY_PULSE_INTERVAL_MS;
        } else if (now >= proximoPulso) {
            proximoPulso = now + Config.REY_PULSE_INTERVAL_MS;
            pulsoInicio = now;
            SoundPlayer.play(Config.SOUND_REY_PULSO);
            if (Math.hypot(player.getMiddlex() - (x + w / 2.0), -player.getMiddley() - (y + h / 2.0))
                    <= Config.REY_PULSE_RADIUS) {
                player.ralentizar(Config.REY_PULSE_FACTOR, Config.REY_PULSE_MS);
            }
        }
    }

    // Devuelve true una sola vez cuando el Rey quiere invocar; GamePanel lo usa
    // para anadir el refuerzo a la lista de enemigos.
    public boolean consumirInvocacion() {
        if (invocacionPendiente) {
            invocacionPendiente = false;
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------
    // Fantasma
    // ------------------------------------------------------------------

    private void actualizarFantasma(long now) {
        if (proximoToggleFantasma == 0) {
            proximoToggleFantasma = now + Config.FANTASMA_INTERVAL_MS;
        } else if (now >= proximoToggleFantasma) {
            transparente = !transparente;
            proximoToggleFantasma = now + Config.FANTASMA_INTERVAL_MS;
        }
    }

    // ------------------------------------------------------------------
    // Bruto: telegrafia -> embestida -> salto + onda
    // ------------------------------------------------------------------

    private void updateBruto(long now) {
        double cx = x + w / 2.0;
        double cy = y + h / 2.0;
        double dx = player.getMiddlex() - cx;
        double dy = -player.getMiddley() - cy;
        double dist = Math.hypot(dx, dy);
        rotationAngle = (int) Math.toDegrees(Math.atan2(dx, -dy));

        switch (faseBruto) {
            case PERSIGUIENDO -> {
                if (dist > 1) {
                    x += dx / dist * tipo.velocidad;
                    y += dy / dist * tipo.velocidad;
                }
                if (now >= proximoAtaqueBruto && dist <= Config.BRUTO_ATTACK_RANGE) {
                    faseBruto = FaseBruto.TELEGRAFIA;
                    faseBrutoInicio = now;
                }
            }
            case TELEGRAFIA -> {
                if (now - faseBrutoInicio >= Config.BRUTO_TELEGRAPH_MS) {
                    double d = Math.max(1, dist);
                    brutoDirX = dx / d;         // fija la direccion justo antes de embestir
                    brutoDirY = dy / d;
                    faseBruto = FaseBruto.EMBESTIDA;
                    faseBrutoInicio = now;
                    SoundPlayer.play(Config.SOUND_BRUTO_EMBESTIDA);
                }
            }
            case EMBESTIDA -> {
                x += brutoDirX * Config.BRUTO_CHARGE_SPEED;
                y += brutoDirY * Config.BRUTO_CHARGE_SPEED;
                if (now - faseBrutoInicio >= Config.BRUTO_CHARGE_MS) {
                    faseBruto = FaseBruto.SALTO;
                    faseBrutoInicio = now;
                }
            }
            case SALTO -> {
                if (now - faseBrutoInicio >= 2 * Config.BRUTO_JUMP_MS) {
                    faseBruto = FaseBruto.ONDA;
                    faseBrutoInicio = now;
                    ondaAplicada = false;
                    proximoAtaqueBruto = now + Config.BRUTO_ATTACK_COOLDOWN_MS;
                    SoundPlayer.play(Config.SOUND_BRUTO_ONDA);
                }
            }
            case ONDA -> {
                if (!ondaAplicada) {
                    ondaAplicada = true;
                    if (Math.hypot(player.getMiddlex() - cx, -player.getMiddley() - cy)
                            <= Config.BRUTO_WAVE_RADIUS) {
                        player.damage(Config.BRUTO_WAVE_DAMAGE);
                    }
                }
                if (now - faseBrutoInicio >= Config.BRUTO_WAVE_MS) {
                    faseBruto = FaseBruto.PERSIGUIENDO;
                }
            }
        }
    }

    // Desplazamiento vertical (visual) del salto del Bruto
    private double brutoDy() {
        if (tipo.habilidad != Habilidad.BRUTO || faseBruto != FaseBruto.SALTO) {
            return 0;
        }
        double t = (System.currentTimeMillis() - faseBrutoInicio) / (double) (2 * Config.BRUTO_JUMP_MS);
        return -Math.sin(Math.max(0, Math.min(1, t)) * Math.PI) * Config.BRUTO_JUMP_HEIGHT;
    }

    // ------------------------------------------------------------------
    // Disparo
    // ------------------------------------------------------------------

    private void actualizarDisparo(long now) {
        if (now - lastShotTime >= Config.ENEMY_SHOOT_INTERVAL_MS) {
            lastShotTime = now;
            disparar();
        }
    }

    // Lanza un proyectil hacia el jugador. El escupidor deja charca al caer.
    private void disparar() {
        double cx = x + w / 2.0;
        double cy = y + h / 2.0;
        double dx = player.getMiddlex() - cx;
        double dy = -player.getMiddley() - cy;
        double dist = Math.max(1, Math.hypot(dx, dy));
        double vx = dx / dist * Config.ENEMY_BULLET_SPEED;
        double vy = dy / dist * Config.ENEMY_BULLET_SPEED;

        boolean charca = tipo.habilidad == Habilidad.ESCUPIDOR;
        proyectiles.add(new Proyectil(cx, cy, vx, vy, Config.ENEMY_BULLET_DAMAGE, charca));
        if (charca) {
            SoundPlayer.play(Config.SOUND_ESCUPIDOR_ESCUPE);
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

        double drawY = y + brutoDy();

        // Aviso de la embestida (telegrafia): marcador rojo creciente bajo el enemigo
        if (tipo.habilidad == Habilidad.BRUTO && faseBruto == FaseBruto.TELEGRAFIA) {
            double progreso = Math.min(1.0,
                    (System.currentTimeMillis() - faseBrutoInicio) / (double) Config.BRUTO_TELEGRAPH_MS);
            g2.setColor(new Color(255, 60, 60, (int) (60 + 120 * progreso)));
            int rad = (int) (w * (0.7 + 0.6 * progreso));
            g2.fillOval((int) (x + w / 2.0 - rad), (int) (drawY + h / 2.0 - rad), rad * 2, rad * 2);
        }

        Composite original = g2.getComposite();
        if (tipo.habilidad == Habilidad.FANTASMA && transparente) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Config.FANTASMA_ALPHA));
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
            g2.setColor(tipo.boss ? Color.MAGENTA : Color.RED);
            g2.drawRect((int) x, (int) drawY, w, h);
        }

        g2.setComposite(original);

        // Anillos de area (onda del Bruto y pulso del Rey)
        long ahora = System.currentTimeMillis();
        if (tipo.habilidad == Habilidad.BRUTO && faseBruto == FaseBruto.ONDA) {
            dibujarAnillo(g2, x + w / 2.0, y + h / 2.0,
                    (ahora - faseBrutoInicio) / (double) Config.BRUTO_WAVE_MS, Config.BRUTO_WAVE_RADIUS);
        }
        if (tipo.habilidad == Habilidad.REY && pulsoInicio > 0
                && ahora - pulsoInicio < Config.REY_PULSE_WAVE_MS) {
            dibujarAnillo(g2, x + w / 2.0, y + h / 2.0,
                    (ahora - pulsoInicio) / (double) Config.REY_PULSE_WAVE_MS, Config.REY_PULSE_RADIUS);
        }

        drawHealthBar(g2);
    }

    // Anillo expansivo que se desvanece al crecer (onda del Bruto / pulso del Rey)
    private void dibujarAnillo(Graphics2D g2, double cx, double cy, double progreso, double radioMax) {
        progreso = Math.max(0, Math.min(1, progreso));
        int radio = (int) (radioMax * progreso);
        if (radio <= 1) {
            return;
        }
        Composite original = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) (1.0 - progreso)));
        if (ONDA_SPRITE != null) {
            g2.drawImage(ONDA_SPRITE, (int) (cx - radio), (int) (cy - radio), radio * 2, radio * 2, null);
        } else {
            g2.setColor(new Color(255, 235, 170));
            g2.setStroke(new BasicStroke(4f));
            g2.drawOval((int) (cx - radio), (int) (cy - radio), radio * 2, radio * 2);
        }
        g2.setComposite(original);
    }

    // Barra de vida pequena sobre el enemigo (siempre en jefes, y al estar herido)
    private void drawHealthBar(Graphics2D g2) {
        if (!tipo.boss && hp >= maxHp) {
            return;
        }

        int barW = Math.max(24, w);
        int barH = tipo.boss ? 6 : 4;
        int barX = (int) x + (w - barW) / 2;
        int barY = (int) y - barH - 4;

        g2.setColor(new Color(0, 0, 0, 160));
        g2.fillRect(barX, barY, barW, barH);
        g2.setColor(tipo.boss ? new Color(220, 40, 40) : new Color(200, 60, 60));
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
        SoundPlayer.play(tipo.sonidoGolpe);
        if (hp <= 0) {
            hp = 0;
            alive = false;
            SoundPlayer.play(tipo.sonidoMuerte);
        }
    }

    // Devuelve los puntos del enemigo una sola vez (cuando ya esta muerto).
    // Si todavia vive o ya se reclamaron, devuelve 0.
    public int reclamarRecompensa() {
        if (alive || recompensaReclamada) {
            return 0;
        }
        recompensaReclamada = true;
        return tipo.puntos;
    }

    public List<Proyectil> getProyectiles() {
        return proyectiles;
    }

    public TipoZombie getTipo() {
        return tipo;
    }

    // El Bruto hace mas dano al tocar mientras embiste
    public int getDanoContacto() {
        if (tipo.habilidad == Habilidad.BRUTO && faseBruto == FaseBruto.EMBESTIDA) {
            return Config.BRUTO_CHARGE_DAMAGE;
        }
        return tipo.danoContacto;
    }

    public int getPuntos() {
        return tipo.puntos;
    }

    public boolean isBoss() {
        return tipo.boss;
    }

    public boolean frena() {
        return tipo.frena;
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
