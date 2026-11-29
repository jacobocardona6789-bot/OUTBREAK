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
 *   <li>{@link Habilidad#BRUTO}: doble embestida, salto con escombros y rugido.</li>
 *   <li>{@link Habilidad#ESCUPIDOR}: rafaga de escupitajos, bomba y nube de acido.</li>
 *   <li>{@link Habilidad#REY}: invoca refuerzos, aura de ralentizacion,
 *       teletransporte con lluvia de proyectiles e invocacion de emergencia.</li>
 *   <li>{@link Habilidad#AGARRADOR}: se lanza y agarra al jugador.</li>
 *   <li>{@link Habilidad#FANTASMA}: se vuelve semi-transparente a intervalos.</li>
 * </ul>
 */
public class Enemy extends Entity {

    // Fases del ataque del Bruto
    private enum FaseBruto { PERSIGUIENDO, TELEGRAFIA, EMBESTIDA, SALTO, ONDA, RUGIDO }

    private static final BufferedImage ONDA_SPRITE = loadSprite(Config.ONDA_SPRITE);
    private static final BufferedImage TELEGRAPH_SPRITE = loadSprite(Config.BRUTO_TELEGRAPH_SPRITE);

    private final Player player;
    private final TipoZombie tipo;
    private final BufferedImage sprite;
    private final int maxHp;
    private final List<Proyectil> proyectiles = new ArrayList<>();
    private final List<NubeAcido> nubes = new ArrayList<>();

    private int hp;
    private int rotationAngle = 0;
    private boolean alive = true;
    private boolean recompensaReclamada = false;
    private long lastShotTime = 0;

    // --- Bruto ---
    private FaseBruto faseBruto = FaseBruto.PERSIGUIENDO;
    private long faseBrutoInicio = 0;
    private long proximoAtaqueBruto = 0;
    private long proximoRugido = 0;
    private int embestidasRestantes = 0;
    private boolean rugidoCurado = false;
    private double brutoDirX, brutoDirY;
    private boolean ondaAplicada = false;

    // --- Escupidor ---
    private long proximaBomba = 0;
    private long proximaNube = 0;

    // --- Agarraador ---
    private boolean agarrando = false;
    private long grabReadyAt = 0;
    private long lungeUntil = 0;
    private long proximoLunge = 0;

    // --- Rey ---
    private int invocacionesPendientes = 0;
    private long proximaInvocacion = 0;
    private long proximoPulso = 0;
    private long pulsoInicio = 0;
    private long proximoTeleport = 0;
    private long lluviaFin = 0;
    private long proximaLluvia = 0;
    private int lluviaRestantes = 0;
    private boolean emergenciaUsada = false;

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

        // Las nubes de acido viven y caducan con el enemigo que las creo
        for (NubeAcido n : nubes) {
            n.update();
        }
        nubes.removeIf(n -> !n.isActive());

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

        // El Rey pide refuerzos, ralentiza, se teletransporta y hace llover
        if (tipo.habilidad == Habilidad.REY) {
            updateRey(now);
        }

        // El escupidor tiene ataques propios; el resto de tiradores disparan
        if (tipo.habilidad == Habilidad.ESCUPIDOR) {
            updateEscupidor(now);
        } else if (tipo.dispara) {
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
        double cx = x + w / 2.0;
        double cy = y + h / 2.0;
        double distJugador = Math.hypot(player.getMiddlex() - cx, -player.getMiddley() - cy);

        // Aura continua: ralentiza al jugador mientras este cerca del Rey
        if (distJugador <= Config.REY_AURA_RADIUS) {
            player.ralentizar(Config.REY_AURA_FACTOR, Config.REY_AURA_SLOW_MS);
        }

        // Invocaciones periodicas (mas rapidas que antes)
        if (proximaInvocacion == 0) {
            proximaInvocacion = now + Config.REY_SUMMON_INTERVAL_MS;
        } else if (now >= proximaInvocacion) {
            invocacionesPendientes += 1;
            proximaInvocacion = now + Config.REY_SUMMON_INTERVAL_MS;
        }

        // Invocacion de emergencia: al bajar de la mitad de la vida llama de golpe
        if (!emergenciaUsada && hp <= maxHp * Config.REY_EMERGENCIA_UMBRAL) {
            emergenciaUsada = true;
            invocacionesPendientes += Config.REY_EMERGENCIA_INVOCA;
            SoundPlayer.play(Config.SOUND_REY_INVOCA);
        }

        // Pulso de ralentizacion en area (con anillo visible)
        if (proximoPulso == 0) {
            proximoPulso = now + Config.REY_PULSE_INTERVAL_MS;
        } else if (now >= proximoPulso) {
            proximoPulso = now + Config.REY_PULSE_INTERVAL_MS;
            pulsoInicio = now;
            SoundPlayer.play(Config.SOUND_REY_PULSO);
            if (distJugador <= Config.REY_PULSE_RADIUS) {
                player.ralentizar(Config.REY_PULSE_FACTOR, Config.REY_PULSE_MS);
            }
        }

        // Teletransporte + lluvia de proyectiles
        if (proximoTeleport == 0) {
            proximoTeleport = now + Config.REY_TELEPORT_COOLDOWN_MS;
        } else if (now >= proximoTeleport && now >= lluviaFin) {
            proximoTeleport = now + Config.REY_TELEPORT_COOLDOWN_MS;
            teletransportar();
            iniciarLluvia(now);
        }

        // Lluvia en curso: van cayendo los proyectiles escalonados
        if (lluviaRestantes > 0 && now < lluviaFin && now >= proximaLluvia) {
            soltarGotaLluvia();
            lluviaRestantes--;
            proximaLluvia = now + Config.REY_LLUVIA_MS / Math.max(1, Config.REY_LLUVIA_TOTAL);
        }
    }

    // Reaparece a cierta distancia aleatoria del jugador
    private void teletransportar() {
        double ang = Math.random() * Math.PI * 2;
        double dist = Config.REY_TELEPORT_DIST_MIN
                + Math.random() * (Config.REY_TELEPORT_DIST_MAX - Config.REY_TELEPORT_DIST_MIN);
        double cx = player.getMiddlex() + Math.cos(ang) * dist;
        double cy = -player.getMiddley() + Math.sin(ang) * dist;
        x = cx - w / 2.0;
        y = cy - h / 2.0;
        SoundPlayer.play(Config.SOUND_REY_TELEPORT);
    }

    private void iniciarLluvia(long now) {
        lluviaFin = now + Config.REY_LLUVIA_MS;
        lluviaRestantes = Config.REY_LLUVIA_TOTAL;
        proximaLluvia = now;
    }

    // Suelta un proyectil que cae desde arriba hacia una posicion aleatoria
    // alrededor del jugador
    private void soltarGotaLluvia() {
        double ang = Math.random() * Math.PI * 2;
        double r = Math.random() * Config.REY_LLUVIA_RADIO;
        double tx = player.getMiddlex() + Math.cos(ang) * r;
        double ty = -player.getMiddley() + Math.sin(ang) * r;
        proyectiles.add(new Proyectil(tx - Config.ENEMY_BULLET_SIZE / 2.0, ty - 420, 0,
                Config.ENEMY_BULLET_SPEED * 1.6, Config.REY_LLUVIA_DAMAGE));
    }

    // Devuelve cuantos refuerzos han pedido los enemigos (Rey y rugido del
    // Bruto) y lo reinicia. GamePanel lo usa para anadirlos a la lista.
    public int consumirInvocaciones() {
        int n = invocacionesPendientes;
        invocacionesPendientes = 0;
        return n;
    }

    // ------------------------------------------------------------------
    // Escupidor: rafaga, bomba de acido y nube
    // ------------------------------------------------------------------

    private void updateEscupidor(long now) {
        if (now - lastShotTime >= Config.ENEMY_SHOOT_INTERVAL_MS) {
            lastShotTime = now;
            dispararRafaga();
        }

        if (proximaBomba == 0) {
            proximaBomba = now + Config.ESCUPIDOR_BOMBA_COOLDOWN_MS;
        } else if (now >= proximaBomba) {
            proximaBomba = now + Config.ESCUPIDOR_BOMBA_COOLDOWN_MS;
            lanzarBomba();
        }

        if (proximaNube == 0) {
            proximaNube = now + Config.ESCUPIDOR_NUBE_COOLDOWN_MS;
        } else if (now >= proximaNube) {
            proximaNube = now + Config.ESCUPIDOR_NUBE_COOLDOWN_MS;
            lanzarNube();
        }
    }

    // Varios escupitajos en abanico; cada uno deja su charca al caer
    private void dispararRafaga() {
        double cx = x + w / 2.0;
        double cy = y + h / 2.0;
        double dx = player.getMiddlex() - cx;
        double dy = -player.getMiddley() - cy;

        int n = Config.ESCUPIDOR_RAFAGA;
        double paso = Math.toRadians(Config.ESCUPIDOR_RAFAGA_ABANICO);
        for (int i = 0; i < n; i++) {
            double off = (i - (n - 1) / 2.0) * paso;
            double ca = Math.cos(off);
            double sa = Math.sin(off);
            double rx = dx * ca - dy * sa;
            double ry = dx * sa + dy * ca;
            double d = Math.max(1, Math.hypot(rx, ry));
            proyectiles.add(new Proyectil(cx, cy, rx / d * Config.ENEMY_BULLET_SPEED,
                    ry / d * Config.ENEMY_BULLET_SPEED, Config.ENEMY_BULLET_DAMAGE, true));
        }
        SoundPlayer.play(Config.SOUND_ESCUPIDOR_ESCUPE);
    }

    // Bomba mas lenta que deja una explosion grande al caer
    private void lanzarBomba() {
        double cx = x + w / 2.0;
        double cy = y + h / 2.0;
        double dx = player.getMiddlex() - cx;
        double dy = -player.getMiddley() - cy;
        double d = Math.max(1, Math.hypot(dx, dy));
        double v = Config.ENEMY_BULLET_SPEED * 0.7;
        proyectiles.add(Proyectil.bomba(cx, cy, dx / d * v, dy / d * v));
        SoundPlayer.play(Config.SOUND_ESCUPIDOR_ESCUPE);
    }

    // Deja una nube de acido cerca del jugador
    private void lanzarNube() {
        double ang = Math.random() * Math.PI * 2;
        double dist = 60 + Math.random() * 120;
        double nx = player.getMiddlex() + Math.cos(ang) * dist;
        double ny = -player.getMiddley() + Math.sin(ang) * dist;
        nubes.add(new NubeAcido(nx - Config.ESCUPIDOR_NUBE_SIZE / 2.0,
                ny - Config.ESCUPIDOR_NUBE_SIZE / 2.0));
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
    // Bruto: telegrafia -> doble embestida -> salto + escombros/onda, y rugido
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
                    if (proximoRugido == 0) {
                        proximoRugido = now + Config.BRUTO_ROAR_COOLDOWN_MS;
                    }
                    if (now >= proximoRugido) {
                        faseBruto = FaseBruto.RUGIDO;
                        faseBrutoInicio = now;
                        rugidoCurado = false;
                    } else {
                        faseBruto = FaseBruto.TELEGRAFIA;
                        faseBrutoInicio = now;
                        embestidasRestantes = Config.BRUTO_EMBESTIDAS;
                    }
                }
            }
            case RUGIDO -> {
                if (!rugidoCurado) {
                    rugidoCurado = true;
                    hp = Math.min(maxHp, hp + Config.BRUTO_ROAR_CURA);
                    invocacionesPendientes += Config.BRUTO_ROAR_INVOCA;
                    SoundPlayer.play(Config.SOUND_BRUTO_RUGIDO);
                }
                if (now - faseBrutoInicio >= Config.BRUTO_ROAR_MS) {
                    faseBruto = FaseBruto.PERSIGUIENDO;
                    proximoAtaqueBruto = now + Config.BRUTO_ATTACK_COOLDOWN_MS;
                    proximoRugido = now + Config.BRUTO_ROAR_COOLDOWN_MS;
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
                    embestidasRestantes--;
                    if (embestidasRestantes > 0) {
                        // Segunda embestida seguida: re-apunta al jugador y vuelve a cargar
                        double d = Math.max(1, dist);
                        brutoDirX = dx / d;
                        brutoDirY = dy / d;
                        faseBrutoInicio = now;
                    } else {
                        faseBruto = FaseBruto.SALTO;
                        faseBrutoInicio = now;
                    }
                }
            }
            case SALTO -> {
                if (now - faseBrutoInicio >= 2 * Config.BRUTO_JUMP_MS) {
                    faseBruto = FaseBruto.ONDA;
                    faseBrutoInicio = now;
                    ondaAplicada = false;
                    proximoAtaqueBruto = now + Config.BRUTO_ATTACK_COOLDOWN_MS;
                    SoundPlayer.play(Config.SOUND_BRUTO_ONDA);
                    lanzarEscombros(cx, cy);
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

    // Lanza escombros en todas direcciones al aterrizar
    private void lanzarEscombros(double cx, double cy) {
        int n = Config.BRUTO_DEBRIS_COUNT;
        double medio = Config.ENEMY_BULLET_SIZE / 2.0;
        for (int i = 0; i < n; i++) {
            double ang = 2 * Math.PI * i / n;
            proyectiles.add(Proyectil.escombro(cx - medio, cy - medio,
                    Math.cos(ang) * Config.BRUTO_DEBRIS_SPEED,
                    Math.sin(ang) * Config.BRUTO_DEBRIS_SPEED));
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
    // Disparo (zombie tirador y, por compatibilidad, escupitajo simple)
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
            int rad = (int) (w * (0.7 + 0.6 * progreso));
            int alpha = (int) (70 + 150 * progreso);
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

        // Anillos de area (onda del Bruto, rugido y pulso del Rey)
        long ahora = System.currentTimeMillis();
        if (tipo.habilidad == Habilidad.BRUTO && faseBruto == FaseBruto.ONDA) {
            dibujarAnillo(g2, x + w / 2.0, y + h / 2.0,
                    (ahora - faseBrutoInicio) / (double) Config.BRUTO_WAVE_MS, Config.BRUTO_WAVE_RADIUS);
        }
        if (tipo.habilidad == Habilidad.BRUTO && faseBruto == FaseBruto.RUGIDO) {
            dibujarAnillo(g2, x + w / 2.0, y + h / 2.0,
                    (ahora - faseBrutoInicio) / (double) Config.BRUTO_ROAR_MS, Config.REY_AURA_RADIUS);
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

    public List<NubeAcido> getNubes() {
        return nubes;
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
