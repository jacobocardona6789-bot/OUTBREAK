package Logic;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Modelo de las armas de fuego.
 *
 * <p>Cada arma es solo un conjunto de datos: su nombre, el sprite con el que se
 * dibuja el jugador, su precio en la tienda y los multiplicadores que aplica a
 * los valores base de {@link Config} (dano, cadencia, cargador...). Anadir un
 * arma nueva es tan simple como agregar una linea en {@link #createWeapons()}.</p>
 *
 * <p>La Pistola (indice 0) es el arma inicial: no cuesta nada, usa el sprite
 * original del jugador y su municion es infinita. Las demas se compran en la
 * tienda del helicoptero, cambian el sprite del jugador al equiparlas y gastan
 * una reserva de balas limitada (se repone comprando municion en la tienda).</p>
 */
public final class Weapon {

    // --- Datos ---
    /** Nombre visible en la tienda. */
    public final String name;
    /** Precio base en puntos (0 = arma inicial). */
    public final int price;
    /** Sprite que se dibuja para el jugador con esta arma. */
    public final BufferedImage image;
    /** Sonido que suena al disparar (ruta de recurso .wav). */
    public final String soundShot;

    // Multiplicadores respecto a los valores de Config
    public final double multDamage;        // dano por bala
    public final double multFireRate;    // >1 = dispara mas lento (multiplica el enfriamiento)
    public final double multMagazine;    // tamano del cargador
    public final int extraPenetration;   // zombies que la bala puede atravesar
    public final int extraBullets;         // balas adicionales por disparo (abanico)

    // --- Municion limitada ---
    /** Balas de reserva que da cada compra en la tienda (y reserva inicial). */
    public final int packAmmo;
    /** Tope maximo de la reserva de balas. */
    public final int reserveMax;
    /** True si no gasta reserva (la Pistola): recarga siempre sin consumir balas. */
    public final boolean infiniteAmmo;

    private static final List<Weapon> WEAPONS = createWeapons();

    private Weapon(String name, int price, String sprite, String soundShot, double multDamage,
                 double multFireRate, double multMagazine, int extraPenetration, int extraBullets,
                 int packAmmo, int reserveMax, boolean infiniteAmmo) {
        this.name = name;
        this.price = price;
        this.image = load(sprite);
        this.soundShot = soundShot;
        this.multDamage = multDamage;
        this.multFireRate = multFireRate;
        this.multMagazine = multMagazine;
        this.extraPenetration = extraPenetration;
        this.extraBullets = extraBullets;
        this.packAmmo = packAmmo;
        this.reserveMax = reserveMax;
        this.infiniteAmmo = infiniteAmmo;
    }

    // --- Armas disponibles ---
    // La lista de armas del juego, en el orden que se muestra en la tienda
    private static List<Weapon> createWeapons() {
        List<Weapon> list = new ArrayList<>();
        //               nombre            precio  sprite                            sonido                             dano cadencia cargador perf balas  paquete reservaMax infinita
        list.add(new Weapon("Pistola", 0, Config.PLAYER_SPRITE, Config.SOUND_SHOOT_PISTOL, 1.0, 1.0, 1.0, 0, 0, 0, 0, true));
        list.add(new Weapon("Escopeta", 150, "/Assets/Weapons/shotgun.png", Config.SOUND_SHOOT_SHOTGUN, 1.8, 1.7, 0.6, 0, 2, 40, 120, false));
        list.add(new Weapon("Rifle", 250, "/Assets/Weapons/rifle.png", Config.SOUND_SHOOT_RIFLE, 1.3, 0.75, 1.2, 0, 0, 60, 210, false));
        list.add(new Weapon("Ametralladora", 350, "/Assets/Weapons/machinegun.png", Config.SOUND_SHOOT_MACHINEGUN, 0.9, 0.5, 2.0, 0, 0, 80, 300, false));
        list.add(new Weapon("Francotirador", 450, "/Assets/Weapons/sniper.png", Config.SOUND_SHOOT_SNIPER, 2.5, 1.6, 0.5, 2, 0, 30, 90, false));
        return list;
    }

    // --- Consultas ---
    // Devuelve el arma del indice indicado (o la Pistola si el indice no existe)
    public static Weapon byIndex(int index) {
        if (index < 0 || index >= WEAPONS.size()) {
            return WEAPONS.get(0);
        }
        return WEAPONS.get(index);
    }

    // Cuantas armas hay definidas
    public static int amount() {
        return WEAPONS.size();
    }

    // --- Recursos ---
    private static BufferedImage load(String path) {
        try (InputStream in = Weapon.class.getResourceAsStream(path)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
