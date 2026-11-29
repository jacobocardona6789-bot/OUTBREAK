package Eventos;

import Logica.Config;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Reproductor de musica de fondo.
 *
 * <p>Reproduce en bucle una pista y la cambia solo cuando la pista pedida es
 * distinta de la que ya suena. Hay 5 pistas para las rondas normales y 3 para
 * los minibosses (rutas en {@link Config}); las pistas se rotan segun la ronda.
 * Si un archivo no existe o no hay tarjeta de sonido, se ignora en silencio.</p>
 *
 * <p>Los audios actuales son placeholders (.wav): reemplazalos por tu musica
 * manteniendo los nombres (ronda_1..5 y miniboss_1..3).</p>
 */
public final class Musica {

    private static final Map<String, byte[]> CACHE = new ConcurrentHashMap<>();
    private static final byte[] MISSING = new byte[0];

    private static Clip clipActual;
    private static String pistaActual;

    private Musica() {
    }

    // ------------------------------------------------------------------
    // Reproduccion
    // ------------------------------------------------------------------

    // Reproduce (en bucle) la pista indicada. Si ya suena, no hace nada.
    public static synchronized void reproducir(String ruta) {
        if (!Config.MUSICA_ENABLED || ruta == null || ruta.isEmpty()) {
            return;
        }
        if (ruta.equals(pistaActual) && clipActual != null && clipActual.isRunning()) {
            return;
        }

        detener();

        byte[] data = CACHE.computeIfAbsent(ruta, Musica::load);
        if (data.length == 0) {
            return;
        }

        try (AudioInputStream in = AudioSystem.getAudioInputStream(new ByteArrayInputStream(data))) {
            Clip clip = AudioSystem.getClip();
            clip.open(in);
            aplicarVolumen(clip);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            clipActual = clip;
            pistaActual = ruta;
        } catch (Exception e) {
            // Sin tarjeta de sonido o audio invalido: se ignora
            clipActual = null;
            pistaActual = null;
        }
    }

    // Detiene la musica que este sonando
    public static synchronized void detener() {
        if (clipActual != null) {
            try {
                clipActual.stop();
                clipActual.close();
            } catch (Exception ignored) {
                // se ignora
            }
            clipActual = null;
        }
        pistaActual = null;
    }

    // ------------------------------------------------------------------
    // Seleccion de pista
    // ------------------------------------------------------------------

    // Devuelve la pista que corresponde a la ronda: los minibosses usan las 3
    // pistas de miniboss y las rondas normales rotan entre las 5.
    public static String pistaParaRonda(int ronda, boolean miniboss) {
        if (miniboss) {
            int n = Config.MUSICA_MINIBOSS.length;
            int i = ((ronda / Config.MINIBOSS_EVERY) - 1) % n;
            if (i < 0) {
                i += n;
            }
            return Config.MUSICA_MINIBOSS[i];
        }
        int n = Config.MUSICA_RONDAS.length;
        int i = (ronda - 1) % n;
        if (i < 0) {
            i += n;
        }
        return Config.MUSICA_RONDAS[i];
    }

    // ------------------------------------------------------------------
    // Utilidades internas
    // ------------------------------------------------------------------

    // Aplica el volumen de Config al clip
    private static void aplicarVolumen(Clip clip) {
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        try {
            FloatControl control = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float db = (float) (20.0 * Math.log10(Math.max(0.0001, Config.MUSICA_VOLUMEN)));
            control.setValue(Math.max(control.getMinimum(), Math.min(control.getMaximum(), db)));
        } catch (Exception ignored) {
            // se ignora
        }
    }

    private static byte[] load(String resourcePath) {
        try (InputStream in = Musica.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                return MISSING;
            }
            return in.readAllBytes();
        } catch (Exception e) {
            return MISSING;
        }
    }
}
