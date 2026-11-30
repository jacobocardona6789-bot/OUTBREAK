package Visual;

import Logic.Config;
import Logic.Skills;
import Logic.Progress;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Panel a pantalla completa con el arbol de habilidades.
 *
 * <p>Dibuja los nodos con sprites (circulo + anillo + halo) que se tinen por
 * rama, unidos a sus requisitos por lineas. Al pasar el raton por encima de un
 * nodo aparece un cuadro con su efecto, su costo y su estado. Al hacer clic se
 * compra si hay puntos y se cumplen los requisitos. El boton inferior vuelve al
 * juego desde la ronda 1.</p>
 *
 * <p>Toda la interfaz usa la fuente del juego ({@link GameFont}) y los sprites de
 * {@code Assets/UI}.</p>
 */
public class SkillTreePanel extends JPanel {

    private static final Color[] COLOR_BRANCH = {
            new Color(170, 170, 170),   // CENTRO
            new Color(205, 70, 70),     // ATAQUE
            new Color(75, 125, 220),    // DEFENSA
            new Color(85, 190, 95),     // MOVILIDAD
            new Color(220, 190, 60),    // ECONOMIA
            new Color(170, 95, 210)     // UTILIDAD
    };

    private final int width;
    private final int height;
    private final Progress progress;
    private final Runnable onClose;
    private final Runnable onMenu;

    private final Map<Integer, BufferedImage> icons = new HashMap<>();
    private final Rectangle buttonBack = new Rectangle();
    private final Rectangle buttonMenu = new Rectangle();

    // Sprites de la interfaz
    private final BufferedImage background = Sprites.load(Config.UI_TREE_BACKGROUND);
    private final BufferedImage panelSprite = Sprites.load(Config.UI_PANEL);
    private final BufferedImage buttonSprite = Sprites.load(Config.UI_BUTTON);
    private final BufferedImage buttonHoverSprite = Sprites.load(Config.UI_BUTTON_HOVER);

    // Variantes de los nodos tintadas por rama (se calculan una sola vez)
    private final BufferedImage[] filledByBranch = new BufferedImage[COLOR_BRANCH.length];
    private final BufferedImage[] ringByBranch = new BufferedImage[COLOR_BRANCH.length];
    private final BufferedImage[] glowByBranch = new BufferedImage[COLOR_BRANCH.length];
    private BufferedImage filledAvailable;
    private BufferedImage filledLocked;
    private BufferedImage ringLocked;
    private BufferedImage ringHover;

    private double scale = 1;
    private double offsetX;
    private double offsetY;
    private int radius = 26;

    private int mouseX = -1;
    private int mouseY = -1;
    private int hoverId = -1;

    public SkillTreePanel(int width, int height, Progress progress, Runnable onClose) {
        this(width, height, progress, onClose, onClose);
    }

    public SkillTreePanel(int width, int height, Progress progress,
                                 Runnable onClose, Runnable onMenu) {
        this.width = width;
        this.height = height;
        this.progress = progress;
        this.onClose = onClose;
        this.onMenu = onMenu;

        setPreferredSize(new Dimension(width, height));
        setFocusable(true);
        setBackground(new Color(16, 18, 24));

        loadSprites();
        loadIcons();
        calculateTransformation();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (buttonBack.contains(e.getPoint())) {
                    onClose.run();
                    return;
                }
                if (buttonMenu.contains(e.getPoint())) {
                    onMenu.run();
                    return;
                }
                if (hoverId >= 0 && progress.canBuy(hoverId)) {
                    progress.buy(hoverId);
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                mouseX = -1;
                mouseY = -1;
                hoverId = -1;
                repaint();
            }
        });

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
                hoverId = nodeIn(mouseX, mouseY);
                repaint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                mouseMoved(e);
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    onClose.run();
                }
            }
        });
    }

    // ------------------------------------------------------------------
    // Preparacion
    // ------------------------------------------------------------------

    // Prepara las variantes tintadas de los sprites de nodo para cada rama
    private void loadSprites() {
        BufferedImage filled = Sprites.load(Config.UI_NODE_FILLED);
        BufferedImage ring = Sprites.load(Config.UI_NODE_RING);
        BufferedImage glow = Sprites.load(Config.UI_NODE_GLOW);

        for (int i = 0; i < COLOR_BRANCH.length; i++) {
            Color c = COLOR_BRANCH[i];
            filledByBranch[i] = Sprites.tint(filled, c, 1f);
            ringByBranch[i] = Sprites.tint(ring, c, 1f);
            glowByBranch[i] = Sprites.tint(glow, c, 1f);
        }
        filledAvailable = Sprites.tint(filled, new Color(70, 78, 96), 1f);
        filledLocked = Sprites.tint(filled, new Color(46, 50, 60), 1f);
        ringLocked = Sprites.tint(ring, new Color(95, 100, 112), 1f);
        ringHover = Sprites.tint(ring, Color.WHITE, 1f);
    }

    private void loadIcons() {
        for (Skills.Node n : Skills.nodes()) {
            try (InputStream in = SkillTreePanel.class.getResourceAsStream(n.icon)) {
                if (in != null) {
                    icons.put(n.id, ImageIO.read(in));
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // Calcula escala y desplazamiento para centrar el diagrama en el panel
    private void calculateTransformation() {
        double minX = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;
        for (Skills.Node n : Skills.nodes()) {
            minX = Math.min(minX, n.x);
            maxX = Math.max(maxX, n.x);
            minY = Math.min(minY, n.y);
            maxY = Math.max(maxY, n.y);
        }

        int marginX = 150;
        int marginTop = 100;
        int marginBottom = 120;

        double dispW = width - marginX * 2.0;
        double dispH = height - marginTop - marginBottom;

        double rangeX = Math.max(0.001, maxX - minX);
        double rangeY = Math.max(0.001, maxY - minY);
        scale = Math.min(dispW / rangeX, dispH / rangeY);

        offsetX = width / 2.0 - (minX + maxX) / 2.0 * scale;
        offsetY = marginTop + dispH / 2.0 - (minY + maxY) / 2.0 * scale;

        radius = (int) Math.max(20, Math.min(34, scale * 0.26));

        int bw = 390;
        int bh = 56;
        int separation = 24;
        int x0 = (width - (bw * 2 + separation)) / 2;
        int yButtons = height - 86;
        buttonBack.setBounds(x0, yButtons, bw, bh);
        buttonMenu.setBounds(x0 + bw + separation, yButtons, bw, bh);
    }

    private int sx(Skills.Node n) {
        return (int) Math.round(offsetX + n.x * scale);
    }

    private int sy(Skills.Node n) {
        return (int) Math.round(offsetY + n.y * scale);
    }

    // Devuelve el id del nodo bajo el punto indicado, o -1
    private int nodeIn(int mx, int my) {
        List<Skills.Node> nodes = Skills.nodes();
        for (int i = nodes.size() - 1; i >= 0; i--) {
            Skills.Node n = nodes.get(i);
            double d = Math.hypot(mx - sx(n), my - sy(n));
            if (d <= radius) {
                return n.id;
            }
        }
        return -1;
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

        // Lineas hacia los requisitos (primero, para que queden debajo)
        g2.setStroke(new BasicStroke(3f));
        for (Skills.Node n : Skills.nodes()) {
            for (int req : n.requirements) {
                Skills.Node r = Skills.node(req);
                if (r == null) {
                    continue;
                }
                boolean active = progress.has(req);
                g2.setColor(active ? new Color(150, 190, 150) : new Color(70, 74, 84));
                g2.drawLine(sx(n), sy(n), sx(r), sy(r));
            }
        }

        // Nodos
        for (Skills.Node n : Skills.nodes()) {
            drawNode(g2, n);
        }

        // Cabecera y botones
        drawHeader(g2);
        drawButtons(g2);

        // Tooltip encima de todo
        if (hoverId >= 0) {
            drawTooltip(g2, Skills.node(hoverId));
        }
    }

    private void drawNode(Graphics2D g2, Skills.Node n) {
        int cx = sx(n);
        int cy = sy(n);
        boolean has = progress.has(n.id);
        boolean can = progress.canBuy(n.id);
        int r = n.branch.ordinal();

        // Halo para nodos disponibles
        if (can) {
            drawCentered(g2, glowByBranch[r], cx, cy, (int) (radius * 3.0));
        }

        // Cuerpo del circulo
        BufferedImage body = has ? filledByBranch[r] : (can ? filledAvailable : filledLocked);
        if (body != null) {
            drawCentered(g2, body, cx, cy, radius * 2);
        } else {
            g2.setColor(has ? COLOR_BRANCH[r] : new Color(34, 36, 44));
            g2.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
        }

        // Borde
        BufferedImage edge = (has || can) ? ringByBranch[r] : ringLocked;
        drawCentered(g2, edge, cx, cy, radius * 2);

        // Resalte al pasar el raton
        if (hoverId == n.id) {
            drawCentered(g2, ringHover, cx, cy, radius * 2 + 4);
        }

        // Icono
        BufferedImage icon = icons.get(n.id);
        if (icon != null) {
            int size = (int) (radius * 1.5);
            if (!has && !can) {
                // Nodo bloqueado: icono atenuado
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
            }
            g2.drawImage(icon, cx - size / 2, cy - size / 2, size, size, null);
            g2.setComposite(AlphaComposite.SrcOver);
        }
    }

    // Dibuja una imagen centrada en (cx, cy) con el tamano indicado
    private void drawCentered(Graphics2D g2, BufferedImage img, int cx, int cy, int size) {
        Ui.drawCentered(g2, img, cx, cy, size);
    }

    private void drawHeader(Graphics2D g2) {
        g2.setColor(new Color(235, 238, 245));
        g2.setFont(GameFont.get(Font.BOLD, 30));
        drawCentered(g2, "ARBOL DE HABILIDADES", width / 2, 46);

        g2.setFont(GameFont.get(Font.BOLD, 20));
        g2.setColor(new Color(255, 230, 120));
        drawCentered(g2, "Puntos: " + progress.getPoints(), width / 2, 78);
    }

    private void drawButtons(Graphics2D g2) {
        drawButton(g2, buttonBack, Config.TREE_BUTTON_BACK);
        drawButton(g2, buttonMenu, Config.TREE_BUTTON_MENU);
    }

    private void drawButton(Graphics2D g2, Rectangle r, String text) {
        Ui.drawButton(g2, r, text, buttonSprite, buttonHoverSprite,
                r.contains(mouseX, mouseY), 18);
    }

    private void drawTooltip(Graphics2D g2, Skills.Node n) {
        String state;
        Color colorState;
        if (progress.has(n.id)) {
            state = "Desbloqueado";
            colorState = new Color(140, 220, 140);
        } else if (progress.canBuy(n.id)) {
            state = "Comprar (" + n.cost + " pts)";
            colorState = new Color(255, 220, 110);
        } else {
            boolean requirements = progress.requirementsMet(n.id);
            state = requirements ? "Faltan puntos (" + n.cost + " pts)" : "Requiere: " + requirementsName(n);
            colorState = new Color(230, 130, 130);
        }

        String[] lines = {
                n.name,
                n.branch.name() + "  -  Nivel " + n.level,
                n.effect,
                state
        };

        g2.setFont(GameFont.get(Font.BOLD, 16));
        FontMetrics fm = g2.getFontMetrics();

        int widthText = 0;
        for (String l : lines) {
            widthText = Math.max(widthText, fm.stringWidth(l));
        }

        int pad = 14;
        int line = 22;
        int boxW = widthText + pad * 2;
        int boxH = lines.length * line + pad * 2;

        int bx = mouseX + 18;
        int by = mouseY + 18;
        if (bx + boxW > width) {
            bx = width - boxW - 6;
        }
        if (by + boxH > height) {
            by = height - boxH - 6;
        }
        bx = Math.max(6, bx);
        by = Math.max(6, by);

        Ui.drawBox(g2, new Rectangle(bx, by, boxW, boxH), panelSprite);

        int ty = by + pad + 16;
        g2.setFont(GameFont.get(Font.BOLD, 16));
        g2.setColor(Color.WHITE);
        g2.drawString(lines[0], bx + pad, ty);
        ty += line;
        g2.setFont(GameFont.get(Font.PLAIN, 13));
        g2.setColor(new Color(190, 195, 205));
        g2.drawString(lines[1], bx + pad, ty);
        ty += line;
        g2.setFont(GameFont.get(Font.PLAIN, 14));
        g2.setColor(new Color(220, 225, 235));
        g2.drawString(lines[2], bx + pad, ty);
        ty += line;
        g2.setFont(GameFont.get(Font.BOLD, 14));
        g2.setColor(colorState);
        g2.drawString(lines[3], bx + pad, ty);
    }

    private String requirementsName(Skills.Node n) {
        StringBuilder sb = new StringBuilder();
        for (int r : n.requirements) {
            Skills.Node req = Skills.node(r);
            if (req == null) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(" o ");
            }
            sb.append(req.name);
        }
        return sb.length() == 0 ? "Centro" : sb.toString();
    }

    private void drawCentered(Graphics2D g2, String text, int cx, int y) {
        Ui.center(g2, text, cx, y);
    }
}
