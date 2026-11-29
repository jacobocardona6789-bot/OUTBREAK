package Visual;

import Logica.Config;
import Logica.Habilidades;
import Logica.Progreso;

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
 * <p>Toda la interfaz usa la fuente del juego ({@link Fuente}) y los sprites de
 * {@code Assets/UI}, de modo que se pueden reemplazar sin tocar el codigo.</p>
 */
public class ArbolHabilidadesPanel extends JPanel {

    private static final Color[] COLOR_RAMA = {
            new Color(170, 170, 170),   // CENTRO
            new Color(205, 70, 70),     // ATAQUE
            new Color(75, 125, 220),    // DEFENSA
            new Color(85, 190, 95),     // MOVILIDAD
            new Color(220, 190, 60),    // ECONOMIA
            new Color(170, 95, 210)     // UTILIDAD
    };

    private final int ancho;
    private final int alto;
    private final Progreso progreso;
    private final Runnable alCerrar;
    private final Runnable alMenu;

    private final Map<Integer, BufferedImage> iconos = new HashMap<>();
    private final Rectangle botonVolver = new Rectangle();
    private final Rectangle botonMenu = new Rectangle();

    // Sprites de la interfaz
    private final BufferedImage fondo = Sprites.cargar(Config.UI_FONDO_ARBOL);
    private final BufferedImage panelSprite = Sprites.cargar(Config.UI_PANEL);
    private final BufferedImage botonSprite = Sprites.cargar(Config.UI_BOTON);
    private final BufferedImage botonHoverSprite = Sprites.cargar(Config.UI_BOTON_HOVER);

    // Variantes de los nodos tintadas por rama (se calculan una sola vez)
    private final BufferedImage[] llenoPorRama = new BufferedImage[COLOR_RAMA.length];
    private final BufferedImage[] anilloPorRama = new BufferedImage[COLOR_RAMA.length];
    private final BufferedImage[] glowPorRama = new BufferedImage[COLOR_RAMA.length];
    private BufferedImage llenoDisponible;
    private BufferedImage llenoBloqueado;
    private BufferedImage anilloBloqueado;
    private BufferedImage anilloHover;

    private double escala = 1;
    private double offsetX;
    private double offsetY;
    private int radio = 26;

    private int mouseX = -1;
    private int mouseY = -1;
    private int hoverId = -1;

    public ArbolHabilidadesPanel(int ancho, int alto, Progreso progreso, Runnable alCerrar) {
        this(ancho, alto, progreso, alCerrar, alCerrar);
    }

    public ArbolHabilidadesPanel(int ancho, int alto, Progreso progreso,
                                 Runnable alCerrar, Runnable alMenu) {
        this.ancho = ancho;
        this.alto = alto;
        this.progreso = progreso;
        this.alCerrar = alCerrar;
        this.alMenu = alMenu;

        setPreferredSize(new Dimension(ancho, alto));
        setFocusable(true);
        setBackground(new Color(16, 18, 24));

        cargarSprites();
        cargarIconos();
        calcularTransformacion();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (botonVolver.contains(e.getPoint())) {
                    alCerrar.run();
                    return;
                }
                if (botonMenu.contains(e.getPoint())) {
                    alMenu.run();
                    return;
                }
                if (hoverId >= 0 && progreso.puedeComprar(hoverId)) {
                    progreso.comprar(hoverId);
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
                hoverId = nodoEn(mouseX, mouseY);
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
                    alCerrar.run();
                }
            }
        });
    }

    // ------------------------------------------------------------------
    // Preparacion
    // ------------------------------------------------------------------

    // Prepara las variantes tintadas de los sprites de nodo para cada rama
    private void cargarSprites() {
        BufferedImage lleno = Sprites.cargar(Config.UI_NODO_LLENO);
        BufferedImage anillo = Sprites.cargar(Config.UI_NODO_ANILLO);
        BufferedImage glow = Sprites.cargar(Config.UI_NODO_GLOW);

        for (int i = 0; i < COLOR_RAMA.length; i++) {
            Color c = COLOR_RAMA[i];
            llenoPorRama[i] = Sprites.tint(lleno, c, 1f);
            anilloPorRama[i] = Sprites.tint(anillo, c, 1f);
            glowPorRama[i] = Sprites.tint(glow, c, 1f);
        }
        llenoDisponible = Sprites.tint(lleno, new Color(70, 78, 96), 1f);
        llenoBloqueado = Sprites.tint(lleno, new Color(46, 50, 60), 1f);
        anilloBloqueado = Sprites.tint(anillo, new Color(95, 100, 112), 1f);
        anilloHover = Sprites.tint(anillo, Color.WHITE, 1f);
    }

    private void cargarIconos() {
        for (Habilidades.Nodo n : Habilidades.nodos()) {
            try (InputStream in = ArbolHabilidadesPanel.class.getResourceAsStream(n.icono)) {
                if (in != null) {
                    iconos.put(n.id, ImageIO.read(in));
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // Calcula escala y desplazamiento para centrar el diagrama en el panel
    private void calcularTransformacion() {
        double minX = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;
        for (Habilidades.Nodo n : Habilidades.nodos()) {
            minX = Math.min(minX, n.x);
            maxX = Math.max(maxX, n.x);
            minY = Math.min(minY, n.y);
            maxY = Math.max(maxY, n.y);
        }

        int margenX = 150;
        int margenTop = 100;
        int margenBottom = 120;

        double dispW = ancho - margenX * 2.0;
        double dispH = alto - margenTop - margenBottom;

        double rangoX = Math.max(0.001, maxX - minX);
        double rangoY = Math.max(0.001, maxY - minY);
        escala = Math.min(dispW / rangoX, dispH / rangoY);

        offsetX = ancho / 2.0 - (minX + maxX) / 2.0 * escala;
        offsetY = margenTop + dispH / 2.0 - (minY + maxY) / 2.0 * escala;

        radio = (int) Math.max(20, Math.min(34, escala * 0.26));

        int bw = 390;
        int bh = 56;
        int separacion = 24;
        int x0 = (ancho - (bw * 2 + separacion)) / 2;
        int yBotones = alto - 86;
        botonVolver.setBounds(x0, yBotones, bw, bh);
        botonMenu.setBounds(x0 + bw + separacion, yBotones, bw, bh);
    }

    private int sx(Habilidades.Nodo n) {
        return (int) Math.round(offsetX + n.x * escala);
    }

    private int sy(Habilidades.Nodo n) {
        return (int) Math.round(offsetY + n.y * escala);
    }

    // Devuelve el id del nodo bajo el punto indicado, o -1
    private int nodoEn(int mx, int my) {
        List<Habilidades.Nodo> nodos = Habilidades.nodos();
        for (int i = nodos.size() - 1; i >= 0; i--) {
            Habilidades.Nodo n = nodos.get(i);
            double d = Math.hypot(mx - sx(n), my - sy(n));
            if (d <= radio) {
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
        if (fondo != null) {
            g2.drawImage(fondo, 0, 0, ancho, alto, null);
        } else {
            g2.setColor(new Color(16, 18, 24));
            g2.fillRect(0, 0, ancho, alto);
        }

        // Lineas hacia los requisitos (primero, para que queden debajo)
        g2.setStroke(new BasicStroke(3f));
        for (Habilidades.Nodo n : Habilidades.nodos()) {
            for (int req : n.requisitos) {
                Habilidades.Nodo r = Habilidades.nodo(req);
                if (r == null) {
                    continue;
                }
                boolean activo = progreso.tiene(req);
                g2.setColor(activo ? new Color(150, 190, 150) : new Color(70, 74, 84));
                g2.drawLine(sx(n), sy(n), sx(r), sy(r));
            }
        }

        // Nodos
        for (Habilidades.Nodo n : Habilidades.nodos()) {
            drawNodo(g2, n);
        }

        // Cabecera y botones
        drawCabecera(g2);
        drawBotones(g2);

        // Tooltip encima de todo
        if (hoverId >= 0) {
            drawTooltip(g2, Habilidades.nodo(hoverId));
        }
    }

    private void drawNodo(Graphics2D g2, Habilidades.Nodo n) {
        int cx = sx(n);
        int cy = sy(n);
        boolean tiene = progreso.tiene(n.id);
        boolean puede = progreso.puedeComprar(n.id);
        int r = n.rama.ordinal();

        // Halo para nodos disponibles
        if (puede) {
            dibujarCentrado(g2, glowPorRama[r], cx, cy, (int) (radio * 3.0));
        }

        // Cuerpo del circulo
        BufferedImage cuerpo = tiene ? llenoPorRama[r] : (puede ? llenoDisponible : llenoBloqueado);
        if (cuerpo != null) {
            dibujarCentrado(g2, cuerpo, cx, cy, radio * 2);
        } else {
            g2.setColor(tiene ? COLOR_RAMA[r] : new Color(34, 36, 44));
            g2.fillOval(cx - radio, cy - radio, radio * 2, radio * 2);
        }

        // Borde
        BufferedImage borde = (tiene || puede) ? anilloPorRama[r] : anilloBloqueado;
        dibujarCentrado(g2, borde, cx, cy, radio * 2);

        // Resalte al pasar el raton
        if (hoverId == n.id) {
            dibujarCentrado(g2, anilloHover, cx, cy, radio * 2 + 4);
        }

        // Icono
        BufferedImage icono = iconos.get(n.id);
        if (icono != null) {
            int tam = (int) (radio * 1.5);
            if (!tiene && !puede) {
                // Nodo bloqueado: icono atenuado
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
            }
            g2.drawImage(icono, cx - tam / 2, cy - tam / 2, tam, tam, null);
            g2.setComposite(AlphaComposite.SrcOver);
        }
    }

    // Dibuja una imagen centrada en (cx, cy) con el tamano indicado
    private void dibujarCentrado(Graphics2D g2, BufferedImage img, int cx, int cy, int tam) {
        if (img == null) {
            return;
        }
        g2.drawImage(img, cx - tam / 2, cy - tam / 2, tam, tam, null);
    }

    private void drawCabecera(Graphics2D g2) {
        g2.setColor(new Color(235, 238, 245));
        g2.setFont(Fuente.get(Font.BOLD, 30));
        drawCentrado(g2, "ARBOL DE HABILIDADES", ancho / 2, 46);

        g2.setFont(Fuente.get(Font.BOLD, 20));
        g2.setColor(new Color(255, 230, 120));
        drawCentrado(g2, "Puntos: " + progreso.getPuntos(), ancho / 2, 78);
    }

    private void drawBotones(Graphics2D g2) {
        dibujarBoton(g2, botonVolver, Config.ARBOL_BOTON_VOLVER);
        dibujarBoton(g2, botonMenu, Config.ARBOL_BOTON_MENU);
    }

    private void dibujarBoton(Graphics2D g2, Rectangle r, String texto) {
        boolean hover = r.contains(mouseX, mouseY);
        BufferedImage sprite = hover ? botonHoverSprite : botonSprite;
        Sprites.dibujar9(g2, sprite, r.x, r.y, r.width, r.height, Config.UI_BOTON_BORDE);

        g2.setColor(Color.WHITE);
        g2.setFont(Fuente.get(Font.BOLD, 18));
        int ty = r.y + r.height / 2 + 7;
        drawCentrado(g2, texto, r.x + r.width / 2, ty);
    }

    private void drawTooltip(Graphics2D g2, Habilidades.Nodo n) {
        String estado;
        Color colorEstado;
        if (progreso.tiene(n.id)) {
            estado = "Desbloqueado";
            colorEstado = new Color(140, 220, 140);
        } else if (progreso.puedeComprar(n.id)) {
            estado = "Comprar (" + n.costo + " pts)";
            colorEstado = new Color(255, 220, 110);
        } else {
            boolean requisitos = progreso.requisitosCumplidos(n.id);
            estado = requisitos ? "Faltan puntos (" + n.costo + " pts)" : "Requiere: " + nombreRequisitos(n);
            colorEstado = new Color(230, 130, 130);
        }

        String[] lineas = {
                n.nombre,
                n.rama.name() + "  -  Nivel " + n.nivel,
                n.efecto,
                estado
        };

        g2.setFont(Fuente.get(Font.BOLD, 16));
        FontMetrics fm = g2.getFontMetrics();

        int anchoTexto = 0;
        for (String l : lineas) {
            anchoTexto = Math.max(anchoTexto, fm.stringWidth(l));
        }

        int pad = 14;
        int linea = 22;
        int cajaW = anchoTexto + pad * 2;
        int cajaH = lineas.length * linea + pad * 2;

        int bx = mouseX + 18;
        int by = mouseY + 18;
        if (bx + cajaW > ancho) {
            bx = ancho - cajaW - 6;
        }
        if (by + cajaH > alto) {
            by = alto - cajaH - 6;
        }
        bx = Math.max(6, bx);
        by = Math.max(6, by);

        if (panelSprite != null) {
            Sprites.dibujar9(g2, panelSprite, bx, by, cajaW, cajaH, Config.UI_PANEL_BORDE);
        } else {
            g2.setColor(new Color(10, 12, 16, 235));
            g2.fillRoundRect(bx, by, cajaW, cajaH, 12, 12);
        }
        g2.setColor(new Color(120, 130, 150));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(bx, by, cajaW, cajaH, 12, 12);

        int ty = by + pad + 16;
        g2.setFont(Fuente.get(Font.BOLD, 16));
        g2.setColor(Color.WHITE);
        g2.drawString(lineas[0], bx + pad, ty);
        ty += linea;
        g2.setFont(Fuente.get(Font.PLAIN, 13));
        g2.setColor(new Color(190, 195, 205));
        g2.drawString(lineas[1], bx + pad, ty);
        ty += linea;
        g2.setFont(Fuente.get(Font.PLAIN, 14));
        g2.setColor(new Color(220, 225, 235));
        g2.drawString(lineas[2], bx + pad, ty);
        ty += linea;
        g2.setFont(Fuente.get(Font.BOLD, 14));
        g2.setColor(colorEstado);
        g2.drawString(lineas[3], bx + pad, ty);
    }

    private String nombreRequisitos(Habilidades.Nodo n) {
        StringBuilder sb = new StringBuilder();
        for (int r : n.requisitos) {
            Habilidades.Nodo req = Habilidades.nodo(r);
            if (req == null) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(" o ");
            }
            sb.append(req.nombre);
        }
        return sb.length() == 0 ? "Centro" : sb.toString();
    }

    private void drawCentrado(Graphics2D g2, String texto, int cx, int y) {
        int w = g2.getFontMetrics().stringWidth(texto);
        g2.drawString(texto, cx - w / 2, y);
    }
}
