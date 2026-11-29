package Visual;

import Logica.Config;
import Logica.Puntaje;
import Logica.ResultadoPartida;

import javax.swing.JPanel;
import java.awt.BasicStroke;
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
 * ({@link Fuente}) y los sprites de {@code Assets/UI}.</p>
 */
public class GameOverPanel extends JPanel {

    private final int ancho;
    private final int alto;
    private final ResultadoPartida resultado;
    private final Runnable alMenu;

    // Sprites de la interfaz
    private final BufferedImage fondo = Sprites.cargar(Config.UI_FONDO_ARBOL);
    private final BufferedImage botonSprite = Sprites.cargar(Config.UI_BOTON);
    private final BufferedImage botonHoverSprite = Sprites.cargar(Config.UI_BOTON_HOVER);
    private final BufferedImage panelSprite = Sprites.cargar(Config.UI_PANEL);

    private final Rectangle botonMenu = new Rectangle();

    private int mouseX = -1;
    private int mouseY = -1;

    public GameOverPanel(int ancho, int alto, ResultadoPartida resultado, Runnable alMenu) {
        this.ancho = ancho;
        this.alto = alto;
        this.resultado = resultado;
        this.alMenu = alMenu;

        setPreferredSize(new Dimension(ancho, alto));
        setFocusable(true);
        setBackground(new Color(16, 18, 24));

        calcularLayout();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (botonMenu.contains(e.getPoint())) {
                    alMenu.run();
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
                    alMenu.run();
                }
            }
        });
    }

    private void calcularLayout() {
        int bw = 420;
        int bh = 62;
        botonMenu.setBounds((ancho - bw) / 2, alto - 120, bw, bh);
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
        if (fondo != null) {
            g2.drawImage(fondo, 0, 0, ancho, alto, null);
        } else {
            g2.setColor(new Color(16, 18, 24));
            g2.fillRect(0, 0, ancho, alto);
        }
        g2.setColor(new Color(0, 0, 0, 90));
        g2.fillRect(0, 0, ancho, alto);

        String nombre = resultado == null ? "" : resultado.getNombre();
        int puntos = resultado == null ? 0 : resultado.getPuntaje();
        String tiempo = resultado == null ? Puntaje.formatear(0) : resultado.getTiempoFormateado();
        boolean recordPuntaje = resultado != null && resultado.isNuevoRecordPuntaje();
        boolean recordTiempo = resultado != null && resultado.isNuevoRecordTiempo();

        // Titulo
        g2.setColor(new Color(220, 60, 60));
        g2.setFont(Fuente.get(Font.BOLD, 68));
        centrar(g2, Config.GAMEOVER_TITULO, ancho / 2, 160);

        if (!nombre.isEmpty()) {
            g2.setColor(new Color(210, 215, 225));
            g2.setFont(Fuente.get(Font.PLAIN, 24));
            centrar(g2, "Jugador: " + nombre, ancho / 2, 212);
        }

        // Panel de estadisticas
        int pw = 640;
        int ph = 320;
        int px = (ancho - pw) / 2;
        int py = 260;
        if (panelSprite != null) {
            Sprites.dibujar9(g2, panelSprite, px, py, pw, ph, Config.UI_PANEL_BORDE);
        } else {
            g2.setColor(new Color(10, 12, 16, 235));
            g2.fillRoundRect(px, py, pw, ph, 12, 12);
        }
        g2.setColor(new Color(120, 130, 150));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(px, py, pw, ph, 12, 12);

        // Puntaje
        int fila = py + 52;
        g2.setColor(new Color(255, 205, 110));
        g2.setFont(Fuente.get(Font.BOLD, 22));
        centrar(g2, "PUNTAJE", ancho / 2, fila);
        g2.setColor(Color.WHITE);
        g2.setFont(Fuente.get(Font.BOLD, 46));
        centrar(g2, String.valueOf(puntos), ancho / 2, fila + 50);
        if (recordPuntaje) {
            g2.setColor(new Color(255, 225, 120));
            g2.setFont(Fuente.get(Font.BOLD, 18));
            centrar(g2, Config.GAMEOVER_NUEVO_RECORD, ancho / 2, fila + 80);
        }

        // Tiempo
        fila = py + 186;
        g2.setColor(new Color(180, 220, 255));
        g2.setFont(Fuente.get(Font.BOLD, 22));
        centrar(g2, "TIEMPO", ancho / 2, fila);
        g2.setColor(Color.WHITE);
        g2.setFont(Fuente.get(Font.BOLD, 46));
        centrar(g2, tiempo, ancho / 2, fila + 50);
        if (recordTiempo) {
            g2.setColor(new Color(180, 220, 255));
            g2.setFont(Fuente.get(Font.BOLD, 18));
            centrar(g2, Config.GAMEOVER_NUEVO_RECORD, ancho / 2, fila + 80);
        }

        // Boton para volver al menu
        dibujarBoton(g2, botonMenu, Config.GAMEOVER_BOTON_MENU);
    }

    private void dibujarBoton(Graphics2D g2, Rectangle r, String texto) {
        boolean hover = r.contains(mouseX, mouseY);
        BufferedImage sprite = hover ? botonHoverSprite : botonSprite;
        Sprites.dibujar9(g2, sprite, r.x, r.y, r.width, r.height, Config.UI_BOTON_BORDE);
        if (sprite == null) {
            g2.setColor(hover ? new Color(70, 78, 96) : new Color(44, 48, 58));
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);
        }
        g2.setColor(Color.WHITE);
        g2.setFont(Fuente.get(Font.BOLD, 22));
        centrar(g2, texto, r.x + r.width / 2, r.y + r.height / 2 + 8);
    }

    private void centrar(Graphics2D g2, String texto, int cx, int y) {
        if (texto == null) {
            return;
        }
        int w = g2.getFontMetrics().stringWidth(texto);
        g2.drawString(texto, cx - w / 2, y);
    }
}