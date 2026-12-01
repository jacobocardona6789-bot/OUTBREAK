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
 */
public final class SoundPlayer {

    // Audio ya leido por ruta
    private static final Map<String, byte[]> CACHE = new ConcurrentHashMap<>();
    private static final byte[] MISSING = new byte[0];

    private SoundPlayer() {
    }

    // Reproduccion

    // Reproduce el sonido indicado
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

    // Carga y reproduccion de audio

    // Lee el archivo de audio del classpath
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
            // audio invalido
        }
    }
}
