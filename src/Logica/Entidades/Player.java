package Logica.Entidades;

import Eventos.KeyHandler;
import Eventos.SoundPlayer;
import Logica.Arma;
import Logica.Config;
import Logica.Progreso;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Jugador controlado por teclado: gira, se mueve hacia donde apunta y dispara
 * balas desde su frente.
 *
 * <p>Todas sus mejoras (vida, velocidad, dano, cadencia, cargador, dash...)
 * dependen de {@link Progreso}, de modo que el arbol de habilidades modifica el
 * comportamiento sin tocar esta clase.</p>
 */
public class Player extends Entity {

    private final List<Bullet> bullets = new ArrayList<>();
    private final Progreso progreso;

    private long lastShotTime = 0;
    private long lastDamageTime = 0;
    private long lastWalkSoundTime = 0;
    private long lastCombatTime = 0;
    private long lastRegenTime = 0;

    private int maxHp;
    private int hp;

    // Vida maxima comprada en la tienda esta partida (para aplicar el tope)
    private int maxHpComprada = 0;

    private boolean recargando = false;
    private long inicioRecarga = 0;

    private long dashUntil = 0;
    private long dashReadyAt = 0;
    private boolean dashing = false;

    private long slowUntil = 0;
    private double slowFactor = 1.0;

    // True mientras un zombie lo tiene agarrado (no puede moverse ni disparar)
    private boolean agarrado = false;

    private int minas = 0;

    private boolean dead = false;
    private boolean yaRevivio = false;
    private int rotationAngle = 0;

    // Copia del sprite con tinte rojo (se crea la primera vez que recibe dano)
    private BufferedImage tintedSprite;
    // Sprite base del que se calculo el tinte (para rehacerlo al cambiar de arma)
    private BufferedImage tintedSpriteBase;

    // Centro del jugador en el mundo, recalculado cada frame
    private int middlex, middley;

    // Radio del cuadrado usado por el dibujo de respaldo
    private final double diagonal;

    public Player(double x, double y, int h, int w, Progreso progreso) {
        super(x, y, h, w);
        this.progreso = progreso;
        diagonal = w * Math.sqrt(2) / 2;

        this.maxHp = Config.PLAYER_HP + progreso.vidaExtra();
        this.hp = maxHp;
        this.minas = progreso.minasIniciales();
        updateCenter();
    }

    // ------------------------------------------------------------------
    // Logica
    // ------------------------------------------------------------------

    public void update(KeyHandler in) {
        long now = System.currentTimeMillis();

        // Inmovilizado mientras un zombie lo tiene agarrado: no se mueve, no gira
        // ni dispara. GamePanel resuelve el zafado (alternar A/D).
        if (agarrado) {
            dashing = false;
            vx = 0;
            vy = 0;
            updateCenter();
            return;
        }

        // --- Cambio de arma (2 ranuras) ---
        if (in.wasPressed(Config.KEY_SWITCH_WEAPON)) {
            progreso.alternarRanura();
            recargando = false;   // cambiar de arma cancela la recarga en curso
        }

        // --- Recarga (gasta balas de la reserva del arma activa) ---
        if (recargando) {
            if (now - inicioRecarga >= duracionRecarga()) {
                recargando = false;
                progreso.recargar();
            }
        } else if (in.wasPressed(Config.KEY_RELOAD)
                && progreso.getCargador() < progreso.magSize()
                && progreso.puedeRecargar()) {
            iniciarRecarga(now);
        }

        // --- Disparo ---
        boolean fire = in.isDown(Config.KEY_FIRE);
        if (fire && !recargando && progreso.getCargador() > 0
                && now - lastShotTime >= cooldownDisparo()) {
            disparar();
            lastShotTime = now;
            progreso.consumirBala();
            if (progreso.getCargador() == 0 && Config.AUTO_RELOAD && progreso.puedeRecargar()) {
                iniciarRecarga(now);
            }
        } else if (fire && !recargando && progreso.getCargador() == 0
                && Config.AUTO_RELOAD && progreso.puedeRecargar()) {
            iniciarRecarga(now);
        }

        // --- Rotacion ---
        if (in.isDown(Config.KEY_ROTATE_RIGHT, Config.KEY_ROTATE_RIGHT_ALT)) {
            rotationAngle += Config.PLAYER_ROTATION_STEP;
        }
        if (in.isDown(Config.KEY_ROTATE_LEFT, Config.KEY_ROTATE_LEFT_ALT)) {
            rotationAngle -= Config.PLAYER_ROTATION_STEP;
        }

        // --- Dash (nodo "Esquiva") ---
        if (progreso.dash() && in.wasPressed(Config.KEY_DASH) && now >= dashReadyAt) {
            dashUntil = now + Config.DASH_DURATION_MS;
            dashReadyAt = now + (long) (Config.DASH_COOLDOWN_MS * progreso.multiplicadorRecargaDash());
        }
        dashing = now < dashUntil;

        // --- Movimiento ---
        boolean upDown = in.isDown(Config.KEY_MOVE_UP, Config.KEY_MOVE_UP_ALT);
        boolean downDown = in.isDown(Config.KEY_MOVE_DOWN, Config.KEY_MOVE_DOWN_ALT);

        double speed = Config.PLAYER_SPEED * progreso.multiplicadorVelocidad();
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
        if (progreso.regeneracion() && !dead && hp < maxHp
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

        long now = System.currentTimeMillis();

        // Invulnerable durante el dash (nodo "Fantasma")
        if (now < dashUntil && progreso.dashInvulnerable()) {
            return false;
        }

        if (now - lastDamageTime < Config.PLAYER_DAMAGE_COOLDOWN_MS) {
            return false;
        }
        lastDamageTime = now;
        lastCombatTime = now;

        int dmg = (int) Math.round(amount * progreso.multiplicadorDanoRecibido());
        hp -= dmg;
        flash();
        SoundPlayer.play(Config.SOUND_PLAYER_HIT);

        if (hp <= 0) {
            // Segunda oportunidad: revive una vez por partida con 30% de vida
            if (progreso.segundaOportunidad() && !yaRevivio) {
                yaRevivio = true;
                hp = Math.max(1, (int) (maxHp * 0.3));
                return true;
            }
            hp = 0;
            dead = true;
        }
        return true;
    }

    // Ralentiza al jugador (por ejemplo, al tocar un zombie tanque)
    public void ralentizar(double factor, long duracionMs) {
        slowFactor = Math.max(0.1, factor);
        slowUntil = System.currentTimeMillis() + duracionMs;
    }

    // Marca al jugador como agarrado por un zombie (lo inmoviliza)
    public void setAgarrado(boolean agarrado) {
        this.agarrado = agarrado;
    }

    public boolean isAgarrado() {
        return agarrado;
    }

    // ------------------------------------------------------------------
    // Recarga y municion
    // ------------------------------------------------------------------

    private void iniciarRecarga(long now) {
        recargando = true;
        inicioRecarga = now;
    }

    private long duracionRecarga() {
        return (long) (Config.PLAYER_RELOAD_MS * progreso.multiplicadorRecarga());
    }

    private long cooldownDisparo() {
        return (long) (Config.PLAYER_FIRE_COOLDOWN_MS * progreso.armaActual().multCadencia
                * progreso.multiplicadorCadencia());
    }

    public int magSize() {
        return progreso.magSize();
    }

    // ------------------------------------------------------------------
    // Curacion, minas y consultas para la tienda
    // ------------------------------------------------------------------

    public void curar(int cantidad) {
        hp = Math.min(maxHp, hp + cantidad);
    }

    // True si la tienda todavia puede subirle la vida maxima (no ha llegado al tope)
    public boolean puedeSubirMaxHp() {
        return maxHpComprada < Config.SHOP_MAXHP_CAP;
    }

    // Sube la vida maxima respetando el tope total comprable. Devuelve true si
    // realmente subio algo.
    public boolean subirMaxHp(int cantidad) {
        int margen = Config.SHOP_MAXHP_CAP - maxHpComprada;
        if (margen <= 0) {
            return false;
        }
        int real = Math.min(cantidad, margen);
        maxHpComprada += real;
        maxHp += real;
        hp += real;
        return true;
    }

    public int getMaxHpComprada() {
        return maxHpComprada;
    }

    // Se llama al cambiar de arma: cancela la recarga en curso (cada arma
    // conserva su propio cargador y reserva en Progreso).
    public void alCambiarArma() {
        recargando = false;
    }

    public void addMinas(int cantidad) {
        minas += cantidad;
    }

    public boolean usarMina() {
        if (minas <= 0) {
            return false;
        }
        minas--;
        return true;
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------

    @Override
    public void draw(Graphics2D g2) {
        updateCenter();

        BufferedImage sprite = progreso.armaActual().imagen;
        if (sprite != null) {
            drawSprite(g2, sprite);
        } else {
            drawFallbackShape(g2);
        }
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
    // Disparo
    // ------------------------------------------------------------------

    public void disparar() {
        Arma arma = progreso.armaActual();
        int numeroBalas = 1 + arma.balasExtra + progreso.balasExtra();
        int dano = (int) Math.round(Config.BULLET_DAMAGE * arma.multDano * progreso.multiplicadorDano());
        int perforaciones = arma.perforacionExtra + progreso.perforacionExtra();

        for (int i = 0; i < numeroBalas; i++) {
            // Las balas extra salen con un pequeno abanico
            double desvio = numeroBalas == 1 ? 0 : Math.toRadians((i - (numeroBalas - 1) / 2.0) * 6);
            double rad = Math.toRadians(rotationAngle) + desvio;

            double spawnX = middlex + Config.BULLET_SPAWN_DISTANCE * Math.sin(rad);
            double spawnY = -middley - Config.BULLET_SPAWN_DISTANCE * Math.cos(rad);

            double bulletvx = Config.BULLET_SPEED * Math.sin(rad);
            double bulletvy = -Config.BULLET_SPEED * Math.cos(rad);

            bullets.add(new Bullet(spawnX, spawnY, bulletvx, bulletvy, dano, perforaciones));
        }
        SoundPlayer.play(arma.sonidoDisparo);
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
    public void setCentro(double cx, double cy) {
        x = Math.round(cx) - w / 2;
        y = -Math.round(cy) - w / 2;
        updateCenter();
    }

    // Desplaza al jugador en coordenadas del mundo (+y hacia abajo). Se usa para
    // resolver colisiones conservando la posicion subpixel (no se redondea).
    public void desplazar(double dx, double dy) {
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

    public int getMunicion() {
        return progreso.getCargador();
    }

    // Balas de reserva del arma activa (la Pistola no gasta reserva)
    public int getReserva() {
        return progreso.getReserva();
    }

    public boolean municionInfinita() {
        return progreso.municionInfinita();
    }

    public boolean isRecargando() {
        return recargando;
    }

    public int getMinas() {
        return minas;
    }

    public double getProgresoRecarga() {
        if (!recargando) {
            return 0;
        }
        return Math.min(1, (System.currentTimeMillis() - inicioRecarga) / (double) duracionRecarga());
    }

    public boolean isDashListo() {
        return System.currentTimeMillis() >= dashReadyAt;
    }

    public boolean isDashing() {
        return dashing;
    }

    public int getRotationAngle() {
        return rotationAngle;
    }

    public boolean isDead() {
        return dead;
    }
}
