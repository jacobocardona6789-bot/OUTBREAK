package Events;

import Logic.Config;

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
 * <p>Las pistas son archivos .wav incluidos en {@code Assets/Audio/Music}: cinco
 * para las rondas normales (ronda_1..5) y tres para los minibosses
 * (miniboss_1..3). Se pueden cambiar manteniendo esos nombres o ajustando las
 * rutas en {@link Config}.</p>
 */
public final class Music {

    private static final Map<String, byte[]> CACHE = new ConcurrentHashMap<>();
    private static final byte[] MISSING = new byte[0];

    private static Clip currentClip;
    private static String currentHint;

    private Music() {
    }

    // ------------------------------------------------------------------
    // Reproduccion
    // ------------------------------------------------------------------

    // Reproduce (en bucle) la pista indicada. Si ya suena, no hace nada.
    public static synchronized void play(String path) {
        if (!Config.MUSIC_ENABLED || path == null || path.isEmpty()) {
            return;
        }
        if (path.equals(currentHint) && currentClip != null && currentClip.isRunning()) {
            return;
        }

        stop();

        byte[] data = CACHE.computeIfAbsent(path, Music::load);
        if (data.length == 0) {
            return;
        }

        try (AudioInputStream in = AudioSystem.getAudioInputStream(new ByteArrayInputStream(data))) {
            Clip clip = AudioSystem.getClip();
            clip.open(in);
            applyVolume(clip);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            currentClip = clip;
            currentHint = path;
        } catch (Exception e) {
            // Sin tarjeta de sonido o audio invalido: se ignora
            currentClip = null;
            currentHint = null;
        }
    }

    // Detiene la musica que este sonando
    public static synchronized void stop() {
        if (currentClip != null) {
            try {
                currentClip.stop();
                currentClip.close();
            } catch (Exception ignored) {
                // se ignora
            }
            currentClip = null;
        }
        currentHint = null;
    }

    // ------------------------------------------------------------------
    // Seleccion de pista
    // ------------------------------------------------------------------

    // Devuelve la pista que corresponde a la ronda: los minibosses usan las 3
    // pistas de miniboss y las rondas normales rotan entre las 5.
    public static String hintForRound(int round, boolean miniboss) {
        if (miniboss) {
            int n = Config.MUSIC_MINIBOSS.length;
            int i = ((round / Config.MINIBOSS_EVERY) - 1) % n;
            if (i < 0) {
                i += n;
            }
            return Config.MUSIC_MINIBOSS[i];
        }
        int n = Config.MUSIC_ROUNDS.length;
        int i = (round - 1) % n;
        if (i < 0) {
            i += n;
        }
        return Config.MUSIC_ROUNDS[i];
    }

    // ------------------------------------------------------------------
    // Utilidades internas
    // ------------------------------------------------------------------

    // Aplica el volumen de Config al clip
    private static void applyVolume(Clip clip) {
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        try {
            FloatControl control = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float db = (float) (20.0 * Math.log10(Math.max(0.0001, Config.MUSIC_VOLUME)));
            control.setValue(Math.max(control.getMinimum(), Math.min(control.getMaximum(), db)));
        } catch (Exception ignored) {
            // se ignora
        }
    }

    private static byte[] load(String resourcePath) {
        try (InputStream in = Music.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                return MISSING;
            }
            return in.readAllBytes();
        } catch (Exception e) {
            return MISSING;
        }
    }
}
