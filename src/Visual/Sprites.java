package Visual;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * Utilidades de sprites para la interfaz: carga imagenes, las tinta con un color
 * (para reutilizar un mismo sprite en distintas ramas del arbol) y las dibuja
 * con "9-slice" para que paneles y botones se estiren sin deformar las esquinas.
 */
public final class Sprites {

    private Sprites() {
    }

    // ------------------------------------------------------------------
    // Carga y tinte
    // ------------------------------------------------------------------

    // Carga una imagen del classpath. Devuelve null si no existe.
    public static BufferedImage cargar(String ruta) {
        try (InputStream in = Sprites.class.getResourceAsStream(ruta)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Tinta una imagen clara con un color, usando su luminosidad como
     * intensidad y respetando la transparencia. Permite tener un unico sprite
     * (por ejemplo, un anillo blanco) y colorearlo por rama.
     */
    public static BufferedImage tint(BufferedImage src, Color color, float alpha) {
        if (src == null) {
            return null;
        }
        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a == 0) {
                    continue;
                }
                int lr = (argb >> 16) & 0xFF;
                int lg = (argb >> 8) & 0xFF;
                int lb = argb & 0xFF;
                float lum = (lr + lg + lb) / (3f * 255f);

                int r = (int) (color.getRed() * lum);
                int g = (int) (color.getGreen() * lum);
                int b = (int) (color.getBlue() * lum);
                int na = (int) (a * alpha);
                out.setRGB(x, y, (na << 24) | (r << 16) | (g << 8) | b);
            }
        }
        return out;
    }

    // ------------------------------------------------------------------
    // Dibujo 9-slice
    // ------------------------------------------------------------------

    /**
     * Dibuja una imagen "9-slice" en el rectangulo indicado. Los bordes
     * (de tamano {@code b}) mantienen su forma y el centro se estira.
     */
    public static void dibujar9(Graphics2D g2, BufferedImage img, int x, int y, int w, int h, int b) {
        if (img == null) {
            return;
        }
        int iw = img.getWidth();
        int ih = img.getHeight();
        if (b * 2 >= iw || b * 2 >= ih || w < b * 2 || h < b * 2) {
            g2.drawImage(img, x, y, w, h, null);
            return;
        }

        // Esquinas
        g2.drawImage(img, x, y, x + b, y + b, 0, 0, b, b, null);
        g2.drawImage(img, x + w - b, y, x + w, y + b, iw - b, 0, iw, b, null);
        g2.drawImage(img, x, y + h - b, x + b, y + h, 0, ih - b, b, ih, null);
        g2.drawImage(img, x + w - b, y + h - b, x + w, y + h, iw - b, ih - b, iw, ih, null);
        // Bordes
        g2.drawImage(img, x + b, y, x + w - b, y + b, b, 0, iw - b, b, null);
        g2.drawImage(img, x + b, y + h - b, x + w - b, y + h, b, ih - b, iw - b, ih, null);
        g2.drawImage(img, x, y + b, x + b, y + h - b, 0, b, b, ih - b, null);
        g2.drawImage(img, x + w - b, y + b, x + w, y + h - b, iw - b, b, iw, ih - b, null);
        // Centro
        g2.drawImage(img, x + b, y + b, x + w - b, y + h - b, b, b, iw - b, ih - b, null);
    }
}
