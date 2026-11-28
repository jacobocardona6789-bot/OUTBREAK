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
 * <p>La Pistola (indice 0) es el arma inicial: no cuesta nada y usa el sprite
 * original del jugador. Las demas se compran en la tienda del helicoptero y
 * cambian el sprite del jugador al equiparlas.</p>
 */
public final class Arma {

    /** Nombre visible en la tienda. */
    public final String nombre;
    /** Precio base en puntos (0 = arma inicial). */
    public final int precio;
    /** Sprite que se dibuja para el jugador con esta arma. */
    public final BufferedImage imagen;

    // Multiplicadores respecto a los valores de Config
    public final double multDano;        // dano por bala
    public final double multCadencia;    // >1 = dispara mas lento (multiplica el enfriamiento)
    public final double multCargador;    // tamano del cargador
    public final int perforacionExtra;   // zombies que la bala puede atravesar
    public final int balasExtra;         // balas adicionales por disparo (abanico)

    private static final List<Arma> ARMAS = crearArmas();

    private Arma(String nombre, int precio, String sprite, double multDano, double multCadencia,
                 double multCargador, int perforacionExtra, int balasExtra) {
        this.nombre = nombre;
        this.precio = precio;
        this.imagen = cargar(sprite);
        this.multDano = multDano;
        this.multCadencia = multCadencia;
        this.multCargador = multCargador;
        this.perforacionExtra = perforacionExtra;
        this.balasExtra = balasExtra;
    }

    // La lista de armas del juego, en el orden que se muestra en la tienda
    private static List<Arma> crearArmas() {
        List<Arma> lista = new ArrayList<>();
        //               nombre            precio  sprite                            dano  cadencia cargador perf balas
        lista.add(new Arma("Pistola", 0, Config.PLAYER_SPRITE, 1.0, 1.0, 1.0, 0, 0));
        lista.add(new Arma("Escopeta", 150, "/Assets/Armas/escopeta.png", 1.8, 1.7, 0.6, 0, 2));
        lista.add(new Arma("Rifle", 250, "/Assets/Armas/rifle.png", 1.3, 0.75, 1.2, 0, 0));
        lista.add(new Arma("Ametralladora", 350, "/Assets/Armas/ametralladora.png", 0.9, 0.5, 2.0, 0, 0));
        lista.add(new Arma("Francotirador", 450, "/Assets/Armas/francotirador.png", 2.5, 1.6, 0.5, 2, 0));
        return lista;
    }

    // Devuelve el arma del indice indicado (o la Pistola si el indice no existe)
    public static Arma porIndice(int indice) {
        if (indice < 0 || indice >= ARMAS.size()) {
            return ARMAS.get(0);
        }
        return ARMAS.get(indice);
    }

    // Todas las armas, en orden
    public static List<Arma> todas() {
        return ARMAS;
    }

    // Cuantas armas hay definidas
    public static int cantidad() {
        return ARMAS.size();
    }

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
