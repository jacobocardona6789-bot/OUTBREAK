package Events;

import Logic.Config;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Reproductor de efectos de sonido.
 *
 * <p>Carga los audios desde el classpath (rutas en {@link Config}) y los
 * reproduce en un hilo aparte para no bloquear el juego. Si un archivo no
 * existe o el audio falla, se ignora en silencio: el juego sigue funcionando.</p>
 *
 * <p>Los audios son archivos .wav incluidos en {@code Assets/Audio}; se pueden
 * cambiar manteniendo los nombres o ajustando las rutas en {@link Config}.</p>
 */
public final class SoundPlayer {

    // Audio ya leido por ruta (cache). Un byte[0] marca "no encontrado".
    private static final Map<String, byte[]> CACHE = new ConcurrentHashMap<>();
    private static final byte[] MISSING = new byte[0];

    private SoundPlayer() {
    }

    // ------------------------------------------------------------------
    // Reproduccion
    // ------------------------------------------------------------------

    // Reproduce el sonido indicado (ruta de recurso, ej. "/Assets/Audio/player_shoot.wav")
    public static void play(String resourcePath) {
        if (!Config.SOUND_ENABLED || resourcePath == null || resourcePath.isEmpty()) {
            return;
        }

        byte[] data = CACHE.computeIfAbsent(resourcePath, SoundPlayer::load);
        if (data.length == 0) {
            return;
        }

        new Thread(() -> playBytes(data), "sfx").start();
    }

    // ------------------------------------------------------------------
    // Carga y reproduccion de audio
    // ------------------------------------------------------------------

    // Lee el archivo de audio del classpath (una sola vez por ruta)
    private static byte[] load(String resourcePath) {
        try (InputStream in = SoundPlayer.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                return MISSING;
            }
            return in.readAllBytes();
        } catch (Exception e) {
            return MISSING;
        }
    }

    // Abre un Clip nuevo por reproduccion para permitir sonidos solapados
    private static void playBytes(byte[] data) {
        try (AudioInputStream in = AudioSystem.getAudioInputStream(new ByteArrayInputStream(data))) {
            Clip clip = AudioSystem.getClip();
            clip.open(in);
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });
            clip.start();
        } catch (Exception e) {
            // Sin tarjeta de sonido o audio invalido: se ignora
        }
    }
}
