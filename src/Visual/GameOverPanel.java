package Visual;

import Logic.Config;
import Logic.Score;
import Logic.GameResult;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

/**
 * Pantalla de fin de partida.
 *
 * <p>Muestra el puntaje y el tiempo jugado de la run que acaba de terminar
 * (marcando si se batió algún record) y un boton para volver al menu
 * principal.</p>
 *
 * <p>Se llega aqui desde el boton "Terminar run y volver al menu" del arbol de
 * habilidades. Como en el resto de paneles, usa la fuente del juego
 * ({@link GameFont}) y los sprites de {@code Assets/UI}.</p>
 */
public class GameOverPanel extends JPanel {

    private final int width;
    private final int height;
    private final GameResult result;
    private final Runnable onMenu;

    // Sprites de la interfaz
    private final BufferedImage background = Sprites.load(Config.UI_TREE_BACKGROUND);
    private final BufferedImage buttonSprite = Sprites.load(Config.UI_BUTTON);
    private final BufferedImage buttonHoverSprite = Sprites.load(Config.UI_BUTTON_HOVER);
    private final BufferedImage panelSprite = Sprites.load(Config.UI_PANEL);

    private final Rectangle buttonMenu = new Rectangle();

    private int mouseX = -1;
    private int mouseY = -1;

    // ------------------------------------------------------------------
    // Inicializacion y eventos
    // ------------------------------------------------------------------

    public GameOverPanel(int width, int height, GameResult result, Runnable onMenu) {
        this.width = width;
        this.height = height;
        this.result = result;
        this.onMenu = onMenu;

        setPreferredSize(new Dimension(width, height));
        setFocusable(true);
        setBackground(new Color(16, 18, 24));

        calculateLayout();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (buttonMenu.contains(e.getPoint())) {
                    onMenu.run();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                mouseX = -1;
                mouseY = -1;
                repaint();
            }
        });

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
                repaint();
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    onMenu.run();
                }
            }
        });
    }

    // ------------------------------------------------------------------
    // Layout
    // ------------------------------------------------------------------

    private void calculateLayout() {
        int bw = 420;
        int bh = 62;
        buttonMenu.setBounds((width - bw) / 2, height - 120, bw, bh);
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Fondo con un velo para dar tono de derrota
        if (background != null) {
            g2.drawImage(background, 0, 0, width, height, null);
        } else {
            g2.setColor(new Color(16, 18, 24));
            g2.fillRect(0, 0, width, height);
        }
        g2.setColor(new Color(0, 0, 0, 90));
        g2.fillRect(0, 0, width, height);

        String name = result == null ? "" : result.getName();
        int points = result == null ? 0 : result.getScore();
        String time = result == null ? Score.format(0) : result.getFormattedTime();
        boolean recordScore = result != null && result.isNewScoreRecord();
        boolean recordTime = result != null && result.isNewTimeRecord();

        // Titulo
        g2.setColor(new Color(220, 60, 60));
        g2.setFont(GameFont.get(Font.BOLD, 68));
        center(g2, Config.GAMEOVER_TITLE, width / 2, 160);

        if (!name.isEmpty()) {
            g2.setColor(new Color(210, 215, 225));
            g2.setFont(GameFont.get(Font.PLAIN, 24));
            center(g2, "Jugador: " + name, width / 2, 212);
        }

        // Panel de estadisticas
        int pw = 640;
        int ph = 320;
        int px = (width - pw) / 2;
        int py = 260;
        Ui.drawBox(g2, new Rectangle(px, py, pw, ph), panelSprite);

        // Puntaje
        int row = py + 52;
        g2.setColor(new Color(255, 205, 110));
        g2.setFont(GameFont.get(Font.BOLD, 22));
        center(g2, "PUNTAJE", width / 2, row);
        g2.setColor(Color.WHITE);
        g2.setFont(GameFont.get(Font.BOLD, 46));
        center(g2, String.valueOf(points), width / 2, row + 50);
        if (recordScore) {
            g2.setColor(new Color(255, 225, 120));
            g2.setFont(GameFont.get(Font.BOLD, 18));
            center(g2, Config.GAMEOVER_NEW_RECORD, width / 2, row + 80);
        }

        // Tiempo
        row = py + 186;
        g2.setColor(new Color(180, 220, 255));
        g2.setFont(GameFont.get(Font.BOLD, 22));
        center(g2, "TIEMPO", width / 2, row);
        g2.setColor(Color.WHITE);
        g2.setFont(GameFont.get(Font.BOLD, 46));
        center(g2, time, width / 2, row + 50);
        if (recordTime) {
            g2.setColor(new Color(180, 220, 255));
            g2.setFont(GameFont.get(Font.BOLD, 18));
            center(g2, Config.GAMEOVER_NEW_RECORD, width / 2, row + 80);
        }

        // Boton para volver al menu
        drawButton(g2, buttonMenu, Config.GAMEOVER_BUTTON_MENU);
    }

    private void drawButton(Graphics2D g2, Rectangle r, String text) {
        Ui.drawButton(g2, r, text, buttonSprite, buttonHoverSprite,
                r.contains(mouseX, mouseY), 22);
    }

    private void center(Graphics2D g2, String text, int cx, int y) {
        Ui.center(g2, text, cx, y);
    }
}