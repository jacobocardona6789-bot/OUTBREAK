package Visual;

import Logica.Config;
import Logica.Progreso;
import Logica.Records;
import Logica.ResultadoPartida;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/**
 * Ventana principal del juego.
 *
 * <p>Alterna entre el menu principal, el panel de juego y el arbol de
 * habilidades. El progreso ({@link Progreso}) y los records ({@link Records})
 * viven aqui, de modo que se conservan al morir y volver a empezar: los puntos,
 * las mejoras y los records no se pierden.</p>
 */
public class GameFrame {

    private final JFrame frame;
    private final Progreso progreso = new Progreso();
    private final Records records = new Records();

    private String nombreJugador = Config.MENU_NOMBRE_DEFECTO;
    private GamePanel gamePanel;

    public GameFrame() {
        frame = new JFrame("O.U.T.B.R.E.A.K");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setResizable(false);

        mostrarMenu();

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // ------------------------------------------------------------------
    // Navegacion entre pantallas
    // ------------------------------------------------------------------

    // Menu principal (presentacion + opciones + nombre del jugador)
    public void mostrarMenu() {
        detenerJuego();
        MenuPanel menu = new MenuPanel(Config.SCREEN_WIDTH * Config.SCALE,
                Config.SCREEN_HEIGHT * Config.SCALE, records, this::iniciarPartida);
        mostrar(menu);
    }

    // Empieza una partida con el nombre indicado
    public void iniciarPartida(String nombre) {
        if (nombre != null && !nombre.isBlank()) {
            nombreJugador = nombre.trim();
        }
        mostrarJuego();
    }

    // Muestra (o reinicia) la partida desde la ronda 1
    public void mostrarJuego() {
        detenerJuego();
        gamePanel = new GamePanel(Config.SCREEN_WIDTH, Config.SCREEN_HEIGHT, Config.SCALE,
                progreso, this::alMorir, nombreJugador, records);
        mostrar(gamePanel);
    }

    // Al morir se abre el arbol de habilidades
    private void alMorir() {
        ResultadoPartida resultado = gamePanel != null ? gamePanel.resultado() : null;
        detenerJuego();
        ArbolHabilidadesPanel arbol = new ArbolHabilidadesPanel(
                Config.SCREEN_WIDTH * Config.SCALE, Config.SCREEN_HEIGHT * Config.SCALE,
                progreso, this::mostrarJuego, () -> mostrarGameOver(resultado));
        mostrar(arbol);
    }

    // Pantalla de fin de partida: muestra el puntaje y el tiempo y deja volver al menu
    private void mostrarGameOver(ResultadoPartida resultado) {
        detenerJuego();
        GameOverPanel fin = new GameOverPanel(Config.SCREEN_WIDTH * Config.SCALE,
                Config.SCREEN_HEIGHT * Config.SCALE, resultado, this::mostrarMenu);
        mostrar(fin);
    }

    // ------------------------------------------------------------------
    // Utilidades
    // ------------------------------------------------------------------

    // Para los hilos del juego antes de cambiar de panel
    private void detenerJuego() {
        if (gamePanel != null) {
            gamePanel.stopGameThread();
            gamePanel = null;
        }
    }

    private void mostrar(JPanel panel) {
        frame.setContentPane(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        panel.requestFocusInWindow();
    }
}
