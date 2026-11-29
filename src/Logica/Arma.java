package Logica;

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
 * arma nueva es tan simple como agregar una linea en {@link #crearArmas()}.</p>
 *
 * <p>La Pistola (indice 0) es el arma inicial: no cuesta nada, usa el sprite
 * original del jugador y su municion es infinita. Las demas se compran en la
 * tienda del helicoptero, cambian el sprite del jugador al equiparlas y gastan
 * una reserva de balas limitada (se repone comprando municion en la tienda).</p>
 */
public final class Arma {

    // --- Datos ---
    /** Nombre visible en la tienda. */
    public final String nombre;
    /** Precio base en puntos (0 = arma inicial). */
    public final int precio;
    /** Sprite que se dibuja para el jugador con esta arma. */
    public final BufferedImage imagen;
    /** Sonido que suena al disparar (ruta de recurso .wav). */
    public final String sonidoDisparo;

    // Multiplicadores respecto a los valores de Config
    public final double multDano;        // dano por bala
    public final double multCadencia;    // >1 = dispara mas lento (multiplica el enfriamiento)
    public final double multCargador;    // tamano del cargador
    public final int perforacionExtra;   // zombies que la bala puede atravesar
    public final int balasExtra;         // balas adicionales por disparo (abanico)

    // --- Municion limitada ---
    /** Balas de reserva que da cada compra en la tienda (y reserva inicial). */
    public final int paqueteMunicion;
    /** Tope maximo de la reserva de balas. */
    public final int reservaMax;
    /** True si no gasta reserva (la Pistola): recarga siempre sin consumir balas. */
    public final boolean municionInfinita;

    private static final List<Arma> ARMAS = crearArmas();

    private Arma(String nombre, int precio, String sprite, String sonidoDisparo, double multDano,
                 double multCadencia, double multCargador, int perforacionExtra, int balasExtra,
                 int paqueteMunicion, int reservaMax, boolean municionInfinita) {
        this.nombre = nombre;
        this.precio = precio;
        this.imagen = cargar(sprite);
        this.sonidoDisparo = sonidoDisparo;
        this.multDano = multDano;
        this.multCadencia = multCadencia;
        this.multCargador = multCargador;
        this.perforacionExtra = perforacionExtra;
        this.balasExtra = balasExtra;
        this.paqueteMunicion = paqueteMunicion;
        this.reservaMax = reservaMax;
        this.municionInfinita = municionInfinita;
    }

    // --- Armas disponibles ---
    // La lista de armas del juego, en el orden que se muestra en la tienda
    private static List<Arma> crearArmas() {
        List<Arma> lista = new ArrayList<>();
        //               nombre            precio  sprite                            sonido                             dano cadencia cargador perf balas  paquete reservaMax infinita
        lista.add(new Arma("Pistola", 0, Config.PLAYER_SPRITE, Config.SOUND_SHOOT_PISTOLA, 1.0, 1.0, 1.0, 0, 0, 0, 0, true));
        lista.add(new Arma("Escopeta", 150, "/Assets/Armas/escopeta.png", Config.SOUND_SHOOT_ESCOPETA, 1.8, 1.7, 0.6, 0, 2, 40, 120, false));
        lista.add(new Arma("Rifle", 250, "/Assets/Armas/rifle.png", Config.SOUND_SHOOT_RIFLE, 1.3, 0.75, 1.2, 0, 0, 60, 210, false));
        lista.add(new Arma("Ametralladora", 350, "/Assets/Armas/ametralladora.png", Config.SOUND_SHOOT_AMETRALLADORA, 0.9, 0.5, 2.0, 0, 0, 80, 300, false));
        lista.add(new Arma("Francotirador", 450, "/Assets/Armas/francotirador.png", Config.SOUND_SHOOT_FRANCOTIRADOR, 2.5, 1.6, 0.5, 2, 0, 30, 90, false));
        return lista;
    }

    // --- Consultas ---
    // Devuelve el arma del indice indicado (o la Pistola si el indice no existe)
    public static Arma porIndice(int indice) {
        if (indice < 0 || indice >= ARMAS.size()) {
            return ARMAS.get(0);
        }
        return ARMAS.get(indice);
    }

    // Cuantas armas hay definidas
    public static int cantidad() {
        return ARMAS.size();
    }

    // --- Recursos ---
    private static BufferedImage cargar(String ruta) {
        try (InputStream in = Arma.class.getResourceAsStream(ruta)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
