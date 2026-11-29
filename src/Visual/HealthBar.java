package Visual;

import Logica.Config;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;

/**
 * Barra de vida dibujada sobre el juego (HUD).
 *
 * <p>Usa un sprite que trae el marco, los separadores y el corazon (ver
 * {@link Config#HEALTHBAR_SPRITE}). El relleno se calcula a partir de la vida
 * actual y se pinta solo en el interior del marco, respetando su forma.</p>
 */
public class HealthBar {

    private final BufferedImage sprite = loadSprite();

    // Mapa de pixeles del sprite que son "interior" (donde va el relleno)
    private boolean[] interior;
    private int interiorMinX;
    private int interiorMaxX;

    public HealthBar() {
        if (sprite != null) {
            buildInteriorMask();
        }
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------

    // Dibuja la barra en coordenadas de pantalla. ratio: vida actual (0..1)
    public void draw(Graphics2D g2, double ratio, int x, int y, double scale) {
        if (sprite == null) {
            return;
        }

        int dw = (int) (sprite.getWidth() * scale);
        int dh = (int) (sprite.getHeight() * scale);

        g2.drawImage(buildFill(ratio), x, y, dw, dh, null);
        g2.drawImage(sprite, x, y, dw, dh, null);
    }

    // Crea la imagen de relleno: pinta el interior hasta el ancho indicado
    private BufferedImage buildFill(double ratio) {
        BufferedImage fill = new BufferedImage(sprite.getWidth(), sprite.getHeight(), BufferedImage.TYPE_INT_ARGB);

        if (ratio <= 0) {
            return fill;
        }
        double r = Math.min(1, ratio);

        int span = interiorMaxX - interiorMinX + 1;
        int fillX = interiorMinX + (int) Math.round(span * r);
        int color = Config.HEALTHBAR_FILL_COLOR.getRGB();

        int w = sprite.getWidth();
        for (int yy = 0; yy < sprite.getHeight(); yy++) {
            for (int xx = interiorMinX; xx < fillX; xx++) {
                if (interior[yy * w + xx]) {
                    fill.setRGB(xx, yy, color);
                }
            }
        }
        return fill;
    }

    // ------------------------------------------------------------------
    // Mascara del interior
    // ------------------------------------------------------------------

    // Marca como "interior" los pixeles transparentes que NO dan al borde, es
    // decir, los que quedan encerrados por el marco y los separadores.
    private void buildInteriorMask() {
        int w = sprite.getWidth();
        int h = sprite.getHeight();

        boolean[] outside = new boolean[w * h];
        ArrayDeque<Integer> stack = new ArrayDeque<>();

        // Arranca el relleno desde todo el borde
        for (int xx = 0; xx < w; xx++) {
            markOutside(stack, outside, xx, 0, w, h);
            markOutside(stack, outside, xx, h - 1, w, h);
        }
        for (int yy = 0; yy < h; yy++) {
            markOutside(stack, outside, 0, yy, w, h);
            markOutside(stack, outside, w - 1, yy, w, h);
        }

        while (!stack.isEmpty()) {
            int idx = stack.pop();
            int xx = idx % w;
            int yy = idx / w;
            markOutside(stack, outside, xx - 1, yy, w, h);
            markOutside(stack, outside, xx + 1, yy, w, h);
            markOutside(stack, outside, xx, yy - 1, w, h);
            markOutside(stack, outside, xx, yy + 1, w, h);
        }

        interior = new boolean[w * h];
        interiorMinX = Integer.MAX_VALUE;
        interiorMaxX = -1;

        for (int yy = 0; yy < h; yy++) {
            for (int xx = 0; xx < w; xx++) {
                int idx = yy * w + xx;
                if (isTransparent(xx, yy) && !outside[idx]) {
                    interior[idx] = true;
                    if (xx < interiorMinX) {
                        interiorMinX = xx;
                    }
                    if (xx > interiorMaxX) {
                        interiorMaxX = xx;
                    }
                }
            }
        }

        // Sin interior valido: evita valores raros
        if (interiorMaxX < 0) {
            interiorMinX = 0;
            interiorMaxX = 0;
        }
    }

    // Marca (si procede) un pixel transparente como "exterior" y lo apila
    private void markOutside(ArrayDeque<Integer> stack, boolean[] outside, int xx, int yy, int w, int h) {
        if (xx < 0 || yy < 0 || xx >= w || yy >= h) {
            return;
        }
        int idx = yy * w + xx;
        if (outside[idx] || !isTransparent(xx, yy)) {
            return;
        }
        outside[idx] = true;
        stack.push(idx);
    }

    private boolean isTransparent(int xx, int yy) {
        return ((sprite.getRGB(xx, yy) >>> 24) & 0xFF) == 0;
    }

    // ------------------------------------------------------------------
    // Recursos
    // ------------------------------------------------------------------

    private static BufferedImage loadSprite() {
        try (InputStream in = HealthBar.class.getResourceAsStream(Config.HEALTHBAR_SPRITE)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
