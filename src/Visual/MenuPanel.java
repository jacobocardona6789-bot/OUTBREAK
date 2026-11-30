package Visual;

import Events.Music;
import Logic.Config;
import Logic.Score;
import Logic.Records;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.function.Consumer;

/**
 * Menu principal del juego.
 *
 * <p>Primero muestra la presentacion ("Hecho en Java" con el logo de Java, los
 * creditos con los autores y el logo de la UAM con "Tecnicas de Programacion").
 * Cada pantalla avanza sola tras {@link Config#MENU_INTRO_MS} y tambien se salta
 * con un clic o con cualquier tecla.</p>
 *
 * <p>Despues aparece el menu con tres opciones (nueva partida, instrucciones y
 * records) y una caja para escribir el nombre del jugador. Al pulsar "Iniciar
 * nueva partida" se avisa con el nombre a traves de {@code onStart}.</p>
 *
 * <p>Todo se dibuja con la fuente del juego ({@link GameFont}) y los sprites de
 * {@code Assets/UI}.</p>
 */
public class MenuPanel extends JPanel {

    // Pantallas de la presentacion y del menu
    private enum Screen { INTRO_JAVA, INTRO_CREDITS, INTRO_UAM, MENU, INSTRUCTIONS, RECORDS }

    private final int width;
    private final int height;
    private final Records records;
    private final Consumer<String> onStart;

    private Screen screen = Screen.INTRO_JAVA;

    // Sprites de la interfaz
    private final BufferedImage background = Sprites.load(Config.UI_TREE_BACKGROUND);
    private final BufferedImage logoJava = Sprites.load(Config.MENU_LOGO_JAVA);
    private final BufferedImage logoUam = Sprites.load(Config.MENU_LOGO_UAM);
    private final BufferedImage buttonSprite = Sprites.load(Config.UI_BUTTON);
    private final BufferedImage buttonHoverSprite = Sprites.load(Config.UI_BUTTON_HOVER);
    private final BufferedImage panelSprite = Sprites.load(Config.UI_PANEL);

    // Temporizadores: uno para la presentacion y otro para el parpadeo del cursor
    private final Timer advanceIntro;
    private final Timer blinkCursor;

    // Zonas pulsables
    private final Rectangle buttonNew = new Rectangle();
    private final Rectangle buttonInstructions = new Rectangle();
    private final Rectangle buttonRecords = new Rectangle();
    private final Rectangle buttonBack = new Rectangle();
    private final Rectangle boxName = new Rectangle();

    // Nombre escrito por el jugador
    private String name = "";
    private long cursorFrom = System.currentTimeMillis();
    // Momento del ultimo salto de la intro con tecla (para no escribir ese char)
    private long lastJumpKey = 0;

    private int mouseX = -1;
    private int mouseY = -1;

    public MenuPanel(int width, int height, Records records, Consumer<String> onStart) {
        this.width = width;
        this.height = height;
        this.records = records;
        this.onStart = onStart;

        setPreferredSize(new Dimension(width, height));
        setFocusable(true);
        setBackground(new Color(16, 18, 24));

        // Empieza la musica tranquila del menu
        Music.play(Config.MUSIC_REST);

        calculateLayout();

        advanceIntro = new Timer((int) Config.MENU_INTRO_MS, e -> advanceIntro());
        advanceIntro.start();
        blinkCursor = new Timer(500, e -> {
            if (screen == Screen.MENU) {
                repaint();
            }
        });
        blinkCursor.start();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                press(e.getPoint());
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
                if (isIntro(screen)) {
                    lastJumpKey = System.currentTimeMillis();
                    advanceIntro();
                    return;
                }
                if (screen == Screen.INSTRUCTIONS || screen == Screen.RECORDS) {
                    goToMenu(e.getKeyCode());
                    return;
                }
                if (screen == Screen.MENU) {
                    if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
                        if (!name.isEmpty()) {
                            name = name.substring(0, name.length() - 1);
                        }
                        repaint();
                    } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        startMatch();
                    } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                        name = "";
                        repaint();
                    }
                }
            }

            @Override
            public void keyTyped(KeyEvent e) {
                if (screen != Screen.MENU) {
                    return;
                }
                // La tecla que salto la presentacion no debe escribirse en el nombre
                if (System.currentTimeMillis() - lastJumpKey < 150) {
                    return;
                }
                char c = e.getKeyChar();
                if (c == KeyEvent.CHAR_UNDEFINED || c == '\b') {
                    return;   // el borrado ya se atiende en keyPressed
                }
                if ((Character.isLetterOrDigit(c) || c == ' ' || c == '_' || c == '-' || c == '.')
                        && name.length() < Config.MENU_NAME_MAX) {
                    name += c;
                    repaint();
                }
            }
        });
    }

    // Calcula las zonas de los botones y de la caja de nombre
    private void calculateLayout() {
        int cx = width / 2;
        int bw = 440;
        int bh = 62;
        int gap = 20;

        boxName.setBounds(cx - bw / 2, 210, bw, 56);

        int by = 330;
        buttonNew.setBounds(cx - bw / 2, by, bw, bh);
        buttonInstructions.setBounds(cx - bw / 2, by + bh + gap, bw, bh);
        buttonRecords.setBounds(cx - bw / 2, by + 2 * (bh + gap), bw, bh);

        buttonBack.setBounds(cx - 220, height - 120, 440, bh);
    }

    // Al salir de la pantalla se detienen los temporizadores
    @Override
    public void removeNotify() {
        super.removeNotify();
        advanceIntro.stop();
        blinkCursor.stop();
    }

    // ------------------------------------------------------------------
    // Interaccion
    // ------------------------------------------------------------------

    private static boolean isIntro(Screen p) {
        return p == Screen.INTRO_JAVA || p == Screen.INTRO_CREDITS || p == Screen.INTRO_UAM;
    }

    // Avanza una pantalla de la presentacion (clic, tecla o paso del tiempo)
    private void advanceIntro() {
        switch (screen) {
            case INTRO_JAVA -> screen = Screen.INTRO_CREDITS;
            case INTRO_CREDITS -> screen = Screen.INTRO_UAM;
            case INTRO_UAM -> {
                screen = Screen.MENU;
                advanceIntro.stop();
            }
            default -> {
            }
        }
        repaint();
    }

    private void goToMenu(int key) {
        if (key == KeyEvent.VK_ESCAPE || key == KeyEvent.VK_ENTER
                || key == KeyEvent.VK_BACK_SPACE) {
            screen = Screen.MENU;
            repaint();
        }
    }

    private void press(Point p) {
        if (isIntro(screen)) {
            advanceIntro();
            return;
        }
        switch (screen) {
            case MENU -> {
                if (buttonNew.contains(p)) {
                    startMatch();
                } else if (buttonInstructions.contains(p)) {
                    screen = Screen.INSTRUCTIONS;
                    repaint();
                } else if (buttonRecords.contains(p)) {
                    screen = Screen.RECORDS;
                    repaint();
                }
            }
            case INSTRUCTIONS, RECORDS -> {
                if (buttonBack.contains(p)) {
                    screen = Screen.MENU;
                    repaint();
                }
            }
            default -> {
            }
        }
    }

    private void startMatch() {
        advanceIntro.stop();
        blinkCursor.stop();
        Music.stop();
        onStart.accept(name);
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

        // Fondo
        if (background != null) {
            g2.drawImage(background, 0, 0, width, height, null);
        } else {
            g2.setColor(new Color(16, 18, 24));
            g2.fillRect(0, 0, width, height);
        }

        switch (screen) {
            case INTRO_JAVA -> drawIntroJava(g2);
            case INTRO_CREDITS -> drawCreditsIntro(g2);
            case INTRO_UAM -> drawIntroUam(g2);
            case MENU -> drawMenu(g2);
            case INSTRUCTIONS -> drawInstructions(g2);
            case RECORDS -> drawRecords(g2);
        }

        // Pista para saltar la presentacion
        if (isIntro(screen)) {
            g2.setColor(new Color(200, 205, 215));
            g2.setFont(GameFont.get(Font.PLAIN, 15));
            center(g2, Config.MENU_HINT_CONTINUE, width / 2, height - 48);
        }
    }

    private void drawIntroJava(Graphics2D g2) {
        g2.setColor(new Color(245, 165, 60));
        g2.setFont(GameFont.get(Font.BOLD, 44));
        center(g2, Config.MENU_TEXT_JAVA, width / 2, height / 2 - 150);
        drawScaled(g2, logoJava, width / 2, height / 2 + 60, 420, 340);
    }

    private void drawCreditsIntro(Graphics2D g2) {
        g2.setColor(new Color(235, 238, 245));
        g2.setFont(GameFont.get(Font.BOLD, 40));
        center(g2, Config.MENU_TEXT_CREDITS, width / 2, height / 2);
    }

    private void drawIntroUam(Graphics2D g2) {
        drawScaled(g2, logoUam, width / 2, height / 2 - 40, 820, 360);
        g2.setColor(new Color(120, 180, 240));
        g2.setFont(GameFont.get(Font.BOLD, 36));
        center(g2, Config.MENU_TEXT_UAM, width / 2, height / 2 + 220);
    }

    private void drawMenu(Graphics2D g2) {
        g2.setColor(new Color(235, 238, 245));
        g2.setFont(GameFont.get(Font.BOLD, 56));
        center(g2, Config.MENU_TITLE, width / 2, 110);

        // Caja del nombre
        g2.setFont(GameFont.get(Font.BOLD, 18));
        g2.setColor(new Color(200, 205, 215));
        center(g2, Config.MENU_LABEL_NAME, width / 2, boxName.y - 12);

        drawBox(g2, boxName);
        String textName = name.isEmpty() ? "" : name;
        boolean cursor = (System.currentTimeMillis() - cursorFrom) % 1000 < 500;
        g2.setFont(GameFont.get(Font.PLAIN, 24));
        int nameW = g2.getFontMetrics().stringWidth(textName);
        int nx = boxName.x + boxName.width / 2 - nameW / 2;
        int ny = boxName.y + boxName.height / 2 + 8;
        if (name.isEmpty()) {
            g2.setColor(new Color(140, 145, 155));
            String ph = "Escribe tu nombre";
            int phW = g2.getFontMetrics().stringWidth(ph);
            g2.drawString(ph, boxName.x + boxName.width / 2 - phW / 2, ny);
        } else {
            g2.setColor(Color.WHITE);
            g2.drawString(textName, nx, ny);
        }
        if (cursor) {
            int cx = name.isEmpty() ? boxName.x + boxName.width / 2 + 80 : nx + nameW + 3;
            g2.setColor(new Color(235, 238, 245));
            g2.fillRect(cx, boxName.y + 12, 3, boxName.height - 24);
        }

        // Botones
        drawButton(g2, buttonNew, Config.MENU_BUTTON_NEW);
        drawButton(g2, buttonInstructions, Config.MENU_BUTTON_INSTRUCTIONS);
        drawButton(g2, buttonRecords, Config.MENU_BUTTON_RECORDS);

        // Resumen de records
        g2.setFont(GameFont.get(Font.PLAIN, 17));
        g2.setColor(new Color(200, 205, 215));
        String r1 = "Mejor puntaje: " + records.getBestScore()
                + (records.getScoreName().isEmpty() ? "" : "  (" + records.getScoreName() + ")");
        String r2 = "Mejor tiempo: " + Score.format(records.getBestTimeSec())
                + (records.getTimeName().isEmpty() ? "" : "  (" + records.getTimeName() + ")");
        center(g2, r1, width / 2, height - 120);
        center(g2, r2, width / 2, height - 94);
    }

    private void drawInstructions(Graphics2D g2) {
        g2.setColor(new Color(235, 238, 245));
        g2.setFont(GameFont.get(Font.BOLD, 40));
        center(g2, "INSTRUCCIONES", width / 2, 80);

        g2.setFont(GameFont.get(Font.PLAIN, 19));
        g2.setColor(new Color(220, 225, 235));
        int y = 150;
        int jump = 30;
        for (String line : Config.MENU_INSTRUCTIONS) {
            center(g2, line, width / 2, y);
            y += jump;
        }

        drawButton(g2, buttonBack, Config.MENU_BUTTON_BACK);
    }

    private void drawRecords(Graphics2D g2) {
        g2.setColor(new Color(235, 238, 245));
        g2.setFont(GameFont.get(Font.BOLD, 40));
        center(g2, Config.MENU_RECORDS_TITLE, width / 2, 100);

        if (!records.hasRecords()) {
            g2.setFont(GameFont.get(Font.PLAIN, 24));
            g2.setColor(new Color(200, 205, 215));
            center(g2, Config.MENU_RECORDS_EMPTY, width / 2, height / 2 - 40);
            drawButton(g2, buttonBack, Config.MENU_BUTTON_BACK);
            return;
        }

        // Dos columnas: mejores puntajes a la izquierda, mejores tiempos a la derecha
        int cxLeft = width / 4;
        int cxRight = width * 3 / 4;
        drawTable(g2, Config.MENU_RECORDS_SCORE, records.getBestScores(), cxLeft,
                new Color(255, 205, 110), false);
        drawTable(g2, Config.MENU_RECORDS_TIME, records.getBestTimes(), cxRight,
                new Color(180, 220, 255), true);

        drawButton(g2, buttonBack, Config.MENU_BUTTON_BACK);
    }

    // Dibuja una tabla del ranking (hasta Config.RECORDS_TOP entradas) centrada en cx
    private void drawTable(Graphics2D g2, String title, List<Records.Entry> entries,
                              int cx, Color colorTitle, boolean isTime) {
        g2.setFont(GameFont.get(Font.BOLD, 28));
        g2.setColor(colorTitle);
        center(g2, title, cx, 200);

        if (entries.isEmpty()) {
            g2.setFont(GameFont.get(Font.PLAIN, 22));
            g2.setColor(new Color(160, 165, 175));
            center(g2, Config.MENU_RECORDS_WITHOUT_DATA, cx, 262);
            return;
        }

        int y = 262;
        int jump = 56;
        int left = cx - 240;   // borde izquierdo de la tabla
        int right = cx + 240;     // borde derecho de la tabla
        for (int i = 0; i < entries.size(); i++) {
            Records.Entry e = entries.get(i);
            String value = isTime ? Score.format(e.getValue()) : String.valueOf(e.getValue());
            String name = e.getName().isEmpty() ? Config.MENU_RECORDS_ANONYMOUS : e.getName();

            g2.setFont(GameFont.get(Font.BOLD, 26));
            g2.setColor(colorTitle);
            g2.drawString((i + 1) + ".", left, y);

            g2.setFont(GameFont.get(Font.PLAIN, 24));
            g2.setColor(Color.WHITE);
            g2.drawString(name, left + 50, y);

            g2.setFont(GameFont.get(Font.BOLD, 26));
            g2.setColor(new Color(230, 235, 245));
            g2.drawString(value, right - g2.getFontMetrics().stringWidth(value), y);

            y += jump;
        }
    }

    // ------------------------------------------------------------------
    // Ayudas de dibujo
    // ------------------------------------------------------------------

    private void drawButton(Graphics2D g2, Rectangle r, String text) {
        Ui.drawButton(g2, r, text, buttonSprite, buttonHoverSprite,
                r.contains(mouseX, mouseY), 22);
    }

    private void drawBox(Graphics2D g2, Rectangle r) {
        Ui.drawBox(g2, r, panelSprite);
    }

    private void drawScaled(Graphics2D g2, BufferedImage img, int cx, int cy, int maxW, int maxH) {
        Ui.drawScaled(g2, img, cx, cy, maxW, maxH);
    }

    private void center(Graphics2D g2, String text, int cx, int y) {
        Ui.center(g2, text, cx, y);
    }
}
