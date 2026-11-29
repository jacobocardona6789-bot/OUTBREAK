package Visual;

import Eventos.Musica;
import Logica.Config;
import Logica.Puntaje;
import Logica.Records;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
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
 * nueva partida" se avisa con el nombre a traves de {@code alIniciar}.</p>
 *
 * <p>Todo se dibuja con la fuente del juego ({@link Fuente}) y los sprites de
 * {@code Assets/UI}, de modo que se puede reemplazar sin tocar el codigo.</p>
 */
public class MenuPanel extends JPanel {

    // Pantallas de la presentacion y del menu
    private enum Pantalla { INTRO_JAVA, INTRO_CREDITOS, INTRO_UAM, MENU, INSTRUCCIONES, RECORDS }

    private final int ancho;
    private final int alto;
    private final Records records;
    private final Consumer<String> alIniciar;

    private Pantalla pantalla = Pantalla.INTRO_JAVA;

    // Sprites de la interfaz
    private final BufferedImage fondo = Sprites.cargar(Config.UI_FONDO_ARBOL);
    private final BufferedImage logoJava = Sprites.cargar(Config.MENU_LOGO_JAVA);
    private final BufferedImage logoUam = Sprites.cargar(Config.MENU_LOGO_UAM);
    private final BufferedImage botonSprite = Sprites.cargar(Config.UI_BOTON);
    private final BufferedImage botonHoverSprite = Sprites.cargar(Config.UI_BOTON_HOVER);
    private final BufferedImage panelSprite = Sprites.cargar(Config.UI_PANEL);

    // Temporizadores: uno para la presentacion y otro para el parpadeo del cursor
    private final Timer avanceIntro;
    private final Timer parpadeoCursor;

    // Zonas pulsables
    private final Rectangle botonNueva = new Rectangle();
    private final Rectangle botonInstrucciones = new Rectangle();
    private final Rectangle botonRecords = new Rectangle();
    private final Rectangle botonVolver = new Rectangle();
    private final Rectangle cajaNombre = new Rectangle();

    // Nombre escrito por el jugador
    private String nombre = "";
    private long cursorDesde = System.currentTimeMillis();
    // Momento del ultimo salto de la intro con tecla (para no escribir ese char)
    private long ultimoSaltoTecla = 0;

    private int mouseX = -1;
    private int mouseY = -1;

    public MenuPanel(int ancho, int alto, Records records, Consumer<String> alIniciar) {
        this.ancho = ancho;
        this.alto = alto;
        this.records = records;
        this.alIniciar = alIniciar;

        setPreferredSize(new Dimension(ancho, alto));
        setFocusable(true);
        setBackground(new Color(16, 18, 24));

        // Empieza la musica tranquila del menu
        Musica.reproducir(Config.MUSICA_DESCANSO);

        calcularLayout();

        avanceIntro = new Timer((int) Config.MENU_INTRO_MS, e -> avanzarIntro());
        avanceIntro.start();
        parpadeoCursor = new Timer(500, e -> {
            if (pantalla == Pantalla.MENU) {
                repaint();
            }
        });
        parpadeoCursor.start();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                pulsar(e.getPoint());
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
                if (esIntro(pantalla)) {
                    ultimoSaltoTecla = System.currentTimeMillis();
                    avanzarIntro();
                    return;
                }
                if (pantalla == Pantalla.INSTRUCCIONES || pantalla == Pantalla.RECORDS) {
                    irAlMenu(e.getKeyCode());
                    return;
                }
                if (pantalla == Pantalla.MENU) {
                    if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
                        if (!nombre.isEmpty()) {
                            nombre = nombre.substring(0, nombre.length() - 1);
                        }
                        repaint();
                    } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        iniciarPartida();
                    } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                        nombre = "";
                        repaint();
                    }
                }
            }

            @Override
            public void keyTyped(KeyEvent e) {
                if (pantalla != Pantalla.MENU) {
                    return;
                }
                // La tecla que salto la presentacion no debe escribirse en el nombre
                if (System.currentTimeMillis() - ultimoSaltoTecla < 150) {
                    return;
                }
                char c = e.getKeyChar();
                if (c == KeyEvent.CHAR_UNDEFINED || c == '\b') {
                    return;   // el borrado ya se atiende en keyPressed
                }
                if ((Character.isLetterOrDigit(c) || c == ' ' || c == '_' || c == '-' || c == '.')
                        && nombre.length() < Config.MENU_NOMBRE_MAX) {
                    nombre += c;
                    repaint();
                }
            }
        });
    }

    // Calcula las zonas de los botones y de la caja de nombre
    private void calcularLayout() {
        int cx = ancho / 2;
        int bw = 440;
        int bh = 62;
        int gap = 20;

        cajaNombre.setBounds(cx - bw / 2, 210, bw, 56);

        int by = 330;
        botonNueva.setBounds(cx - bw / 2, by, bw, bh);
        botonInstrucciones.setBounds(cx - bw / 2, by + bh + gap, bw, bh);
        botonRecords.setBounds(cx - bw / 2, by + 2 * (bh + gap), bw, bh);

        botonVolver.setBounds(cx - 220, alto - 120, 440, bh);
    }

    // Al salir de la pantalla se detienen los temporizadores
    @Override
    public void removeNotify() {
        super.removeNotify();
        avanceIntro.stop();
        parpadeoCursor.stop();
    }

    // ------------------------------------------------------------------
    // Interaccion
    // ------------------------------------------------------------------

    private static boolean esIntro(Pantalla p) {
        return p == Pantalla.INTRO_JAVA || p == Pantalla.INTRO_CREDITOS || p == Pantalla.INTRO_UAM;
    }

    // Avanza una pantalla de la presentacion (clic, tecla o paso del tiempo)
    private void avanzarIntro() {
        switch (pantalla) {
            case INTRO_JAVA -> pantalla = Pantalla.INTRO_CREDITOS;
            case INTRO_CREDITOS -> pantalla = Pantalla.INTRO_UAM;
            case INTRO_UAM -> {
                pantalla = Pantalla.MENU;
                avanceIntro.stop();
            }
            default -> {
            }
        }
        repaint();
    }

    private void irAlMenu(int tecla) {
        if (tecla == KeyEvent.VK_ESCAPE || tecla == KeyEvent.VK_ENTER
                || tecla == KeyEvent.VK_BACK_SPACE) {
            pantalla = Pantalla.MENU;
            repaint();
        }
    }

    private void pulsar(Point p) {
        if (esIntro(pantalla)) {
            avanzarIntro();
            return;
        }
        switch (pantalla) {
            case MENU -> {
                if (botonNueva.contains(p)) {
                    iniciarPartida();
                } else if (botonInstrucciones.contains(p)) {
                    pantalla = Pantalla.INSTRUCCIONES;
                    repaint();
                } else if (botonRecords.contains(p)) {
                    pantalla = Pantalla.RECORDS;
                    repaint();
                }
            }
            case INSTRUCCIONES, RECORDS -> {
                if (botonVolver.contains(p)) {
                    pantalla = Pantalla.MENU;
                    repaint();
                }
            }
            default -> {
            }
        }
    }

    private void iniciarPartida() {
        avanceIntro.stop();
        parpadeoCursor.stop();
        Musica.detener();
        alIniciar.accept(nombre);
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

        switch (pantalla) {
            case INTRO_JAVA -> drawIntroJava(g2);
            case INTRO_CREDITOS -> drawIntroCreditos(g2);
            case INTRO_UAM -> drawIntroUam(g2);
            case MENU -> drawMenu(g2);
            case INSTRUCCIONES -> drawInstrucciones(g2);
            case RECORDS -> drawRecords(g2);
        }

        // Pista para saltar la presentacion
        if (esIntro(pantalla)) {
            g2.setColor(new Color(200, 205, 215));
            g2.setFont(Fuente.get(Font.PLAIN, 15));
            centrar(g2, Config.MENU_PISTA_CONTINUAR, ancho / 2, alto - 48);
        }
    }

    private void drawIntroJava(Graphics2D g2) {
        g2.setColor(new Color(245, 165, 60));
        g2.setFont(Fuente.get(Font.BOLD, 44));
        centrar(g2, Config.MENU_TEXTO_JAVA, ancho / 2, alto / 2 - 150);
        dibujarEscalado(g2, logoJava, ancho / 2, alto / 2 + 60, 420, 340);
    }

    private void drawIntroCreditos(Graphics2D g2) {
        g2.setColor(new Color(235, 238, 245));
        g2.setFont(Fuente.get(Font.BOLD, 40));
        centrar(g2, Config.MENU_TEXTO_CREDITOS, ancho / 2, alto / 2);
    }

    private void drawIntroUam(Graphics2D g2) {
        dibujarEscalado(g2, logoUam, ancho / 2, alto / 2 - 40, 820, 360);
        g2.setColor(new Color(120, 180, 240));
        g2.setFont(Fuente.get(Font.BOLD, 36));
        centrar(g2, Config.MENU_TEXTO_UAM, ancho / 2, alto / 2 + 220);
    }

    private void drawMenu(Graphics2D g2) {
        g2.setColor(new Color(235, 238, 245));
        g2.setFont(Fuente.get(Font.BOLD, 56));
        centrar(g2, Config.MENU_TITULO, ancho / 2, 110);

        // Caja del nombre
        g2.setFont(Fuente.get(Font.BOLD, 18));
        g2.setColor(new Color(200, 205, 215));
        centrar(g2, Config.MENU_ETIQUETA_NOMBRE, ancho / 2, cajaNombre.y - 12);

        dibujarCaja(g2, cajaNombre);
        String textoNombre = nombre.isEmpty() ? "" : nombre;
        boolean cursor = (System.currentTimeMillis() - cursorDesde) % 1000 < 500;
        g2.setFont(Fuente.get(Font.PLAIN, 24));
        int nombreW = g2.getFontMetrics().stringWidth(textoNombre);
        int nx = cajaNombre.x + cajaNombre.width / 2 - nombreW / 2;
        int ny = cajaNombre.y + cajaNombre.height / 2 + 8;
        if (nombre.isEmpty()) {
            g2.setColor(new Color(140, 145, 155));
            String ph = "Escribe tu nombre";
            int phW = g2.getFontMetrics().stringWidth(ph);
            g2.drawString(ph, cajaNombre.x + cajaNombre.width / 2 - phW / 2, ny);
        } else {
            g2.setColor(Color.WHITE);
            g2.drawString(textoNombre, nx, ny);
        }
        if (cursor) {
            int cx = nombre.isEmpty() ? cajaNombre.x + cajaNombre.width / 2 + 80 : nx + nombreW + 3;
            g2.setColor(new Color(235, 238, 245));
            g2.fillRect(cx, cajaNombre.y + 12, 3, cajaNombre.height - 24);
        }

        // Botones
        dibujarBoton(g2, botonNueva, Config.MENU_BOTON_NUEVA);
        dibujarBoton(g2, botonInstrucciones, Config.MENU_BOTON_INSTRUCCIONES);
        dibujarBoton(g2, botonRecords, Config.MENU_BOTON_RECORDS);

        // Resumen de records
        g2.setFont(Fuente.get(Font.PLAIN, 17));
        g2.setColor(new Color(200, 205, 215));
        String r1 = "Mejor puntaje: " + records.getMejorPuntaje()
                + (records.getNombrePuntaje().isEmpty() ? "" : "  (" + records.getNombrePuntaje() + ")");
        String r2 = "Mejor tiempo: " + Puntaje.formatear(records.getMejorTiempoSeg())
                + (records.getNombreTiempo().isEmpty() ? "" : "  (" + records.getNombreTiempo() + ")");
        centrar(g2, r1, ancho / 2, alto - 120);
        centrar(g2, r2, ancho / 2, alto - 94);
    }

    private void drawInstrucciones(Graphics2D g2) {
        g2.setColor(new Color(235, 238, 245));
        g2.setFont(Fuente.get(Font.BOLD, 40));
        centrar(g2, "INSTRUCCIONES", ancho / 2, 80);

        g2.setFont(Fuente.get(Font.PLAIN, 19));
        g2.setColor(new Color(220, 225, 235));
        int y = 150;
        int salto = 30;
        for (String linea : Config.MENU_INSTRUCCIONES) {
            centrar(g2, linea, ancho / 2, y);
            y += salto;
        }

        dibujarBoton(g2, botonVolver, Config.MENU_BOTON_VOLVER);
    }

    private void drawRecords(Graphics2D g2) {
        g2.setColor(new Color(235, 238, 245));
        g2.setFont(Fuente.get(Font.BOLD, 40));
        centrar(g2, Config.MENU_RECORDS_TITULO, ancho / 2, 100);

        if (!records.hayRecords()) {
            g2.setFont(Fuente.get(Font.PLAIN, 24));
            g2.setColor(new Color(200, 205, 215));
            centrar(g2, Config.MENU_RECORDS_VACIO, ancho / 2, alto / 2 - 40);
            dibujarBoton(g2, botonVolver, Config.MENU_BOTON_VOLVER);
            return;
        }

        // Dos columnas: mejores puntajes a la izquierda, mejores tiempos a la derecha
        int cxIzq = ancho / 4;
        int cxDer = ancho * 3 / 4;
        dibujarTabla(g2, Config.MENU_RECORDS_PUNTAJE, records.getMejoresPuntajes(), cxIzq,
                new Color(255, 205, 110), false);
        dibujarTabla(g2, Config.MENU_RECORDS_TIEMPO, records.getMejoresTiempos(), cxDer,
                new Color(180, 220, 255), true);

        dibujarBoton(g2, botonVolver, Config.MENU_BOTON_VOLVER);
    }

    // Dibuja una tabla del ranking (hasta Config.RECORDS_TOP entradas) centrada en cx
    private void dibujarTabla(Graphics2D g2, String titulo, List<Records.Entrada> entradas,
                              int cx, Color colorTitulo, boolean esTiempo) {
        g2.setFont(Fuente.get(Font.BOLD, 28));
        g2.setColor(colorTitulo);
        centrar(g2, titulo, cx, 200);

        if (entradas.isEmpty()) {
            g2.setFont(Fuente.get(Font.PLAIN, 22));
            g2.setColor(new Color(160, 165, 175));
            centrar(g2, Config.MENU_RECORDS_SIN_DATOS, cx, 262);
            return;
        }

        int y = 262;
        int salto = 56;
        int izquierda = cx - 240;   // borde izquierdo de la tabla
        int derecha = cx + 240;     // borde derecho de la tabla
        for (int i = 0; i < entradas.size(); i++) {
            Records.Entrada e = entradas.get(i);
            String valor = esTiempo ? Puntaje.formatear(e.getValor()) : String.valueOf(e.getValor());
            String nombre = e.getNombre().isEmpty() ? Config.MENU_RECORDS_ANONIMO : e.getNombre();

            g2.setFont(Fuente.get(Font.BOLD, 26));
            g2.setColor(colorTitulo);
            g2.drawString((i + 1) + ".", izquierda, y);

            g2.setFont(Fuente.get(Font.PLAIN, 24));
            g2.setColor(Color.WHITE);
            g2.drawString(nombre, izquierda + 50, y);

            g2.setFont(Fuente.get(Font.BOLD, 26));
            g2.setColor(new Color(230, 235, 245));
            g2.drawString(valor, derecha - g2.getFontMetrics().stringWidth(valor), y);

            y += salto;
        }
    }

    // ------------------------------------------------------------------
    // Ayudas de dibujo
    // ------------------------------------------------------------------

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

    private void dibujarCaja(Graphics2D g2, Rectangle r) {
        if (panelSprite != null) {
            Sprites.dibujar9(g2, panelSprite, r.x, r.y, r.width, r.height, Config.UI_PANEL_BORDE);
        } else {
            g2.setColor(new Color(10, 12, 16, 235));
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);
        }
        g2.setColor(new Color(120, 130, 150));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(r.x, r.y, r.width, r.height, 12, 12);
    }

    // Dibuja una imagen centrada en (cx, cy) escalada para caber en maxW x maxH
    private void dibujarEscalado(Graphics2D g2, BufferedImage img, int cx, int cy, int maxW, int maxH) {
        if (img == null) {
            return;
        }
        double esc = Math.min(maxW / (double) img.getWidth(), maxH / (double) img.getHeight());
        int w = (int) (img.getWidth() * esc);
        int h = (int) (img.getHeight() * esc);
        g2.setComposite(AlphaComposite.SrcOver);
        g2.drawImage(img, cx - w / 2, cy - h / 2, w, h, null);
    }

    private void centrar(Graphics2D g2, String texto, int cx, int y) {
        if (texto == null) {
            return;
        }
        int w = g2.getFontMetrics().stringWidth(texto);
        g2.drawString(texto, cx - w / 2, y);
    }
}
