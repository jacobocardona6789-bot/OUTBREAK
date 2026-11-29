package Visual;

import Logica.Config;

import java.awt.Font;
import java.awt.FontFormatException;
import java.io.IOException;
import java.io.InputStream;

/**
 * Fuente del juego.
 *
 * <p>Carga la fuente KiwiSoda (ver {@link Config#FUENTE_PATH}) una sola vez y la
 * entrega ya escalada. Si no se puede cargar, usa una fuente de respaldo para
 * que el juego siga funcionando.</p>
 */
public final class Fuente {

    private static final Font BASE;

    // ------------------------------------------------------------------
    // Carga de la fuente
    // ------------------------------------------------------------------

    static {
        Font f = null;
        try (InputStream in = Fuente.class.getResourceAsStream(Config.FUENTE_PATH)) {
            if (in != null) {
                f = Font.createFont(Font.TRUETYPE_FONT, in);
            }
        } catch (FontFormatException | IOException e) {
            e.printStackTrace();
        }
        if (f == null) {
            f = new Font("SansSerif", Font.PLAIN, 12);
        }
        BASE = f;
    }

    private Fuente() {
    }

    // ------------------------------------------------------------------
    // Uso
    // ------------------------------------------------------------------

    // Devuelve la fuente del juego con el estilo y tamano indicados
    public static Font get(int estilo, float tamano) {
        return BASE.deriveFont(estilo, tamano);
    }
}
