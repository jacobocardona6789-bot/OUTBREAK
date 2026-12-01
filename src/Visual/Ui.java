package Visual;

import Logic.Config;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/**
 * Ayudas de dibujo compartidas por los paneles
 */
public final class Ui {

    private Ui() {
    }

    // Textos

    // Dibuja un texto centrado horizontalmente en cx
    public static void center(Graphics2D g2, String text, int cx, int y) {
        if (text == null) {
            return;
        }
        int w = g2.getFontMetrics().stringWidth(text);
        g2.drawString(text, cx - w / 2, y);
    }

    // Botones y cajas

    // Dibuja un boton con sprite 9-slice y el texto centrado
    public static void drawButton(Graphics2D g2, Rectangle r, String text,
                                    BufferedImage sprite, BufferedImage hoverSprite,
                                    boolean hover, int sizeFont) {
        BufferedImage img = hover ? hoverSprite : sprite;
        Sprites.dibujar9(g2, img, r.x, r.y, r.width, r.height, Config.UI_BUTTON_EDGE);
        if (img == null) {
            g2.setColor(hover ? new Color(70, 78, 96) : new Color(44, 48, 58));
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);
        }
        g2.setColor(Color.WHITE);
        g2.setFont(GameFont.get(Font.BOLD, sizeFont));
        center(g2, text, r.x + r.width / 2, r.y + r.height / 2 + 7);
    }

    // Dibuja una caja con el sprite de panel
    public static void drawBox(Graphics2D g2, Rectangle r, BufferedImage panelSprite) {
        if (panelSprite != null) {
            Sprites.dibujar9(g2, panelSprite, r.x, r.y, r.width, r.height, Config.UI_PANEL_EDGE);
        } else {
            g2.setColor(new Color(10, 12, 16, 235));
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);
        }
        g2.setColor(new Color(120, 130, 150));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(r.x, r.y, r.width, r.height, 12, 12);
    }

    // Imagenes

    // Dibuja una imagen centrada
    public static void drawCentered(Graphics2D g2, BufferedImage img, int cx, int cy, int size) {
        if (img == null) {
            return;
        }
        g2.drawImage(img, cx - size / 2, cy - size / 2, size, size, null);
    }

    // Dibuja una imagen centrada
    public static void drawScaled(Graphics2D g2, BufferedImage img, int cx, int cy,
                                       int maxW, int maxH) {
        if (img == null) {
            return;
        }
        double esc = Math.min(maxW / (double) img.getWidth(), maxH / (double) img.getHeight());
        int w = (int) (img.getWidth() * esc);
        int h = (int) (img.getHeight() * esc);
        g2.setComposite(AlphaComposite.SrcOver);
        g2.drawImage(img, cx - w / 2, cy - h / 2, w, h, null);
    }
}
