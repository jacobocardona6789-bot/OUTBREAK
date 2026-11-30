package Visual;

import Logic.Config;
import Logic.Progress;
import Logic.Records;
import Logic.GameResult;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/**
 * Ventana principal del juego.
 *
 * <p>Alterna entre el menu principal, el panel de juego y el arbol de
 * habilidades. El progreso ({@link Progress}) y los records ({@link Records})
 * viven aqui, de modo que se conservan al morir y volver a empezar: los puntos,
 * las mejoras y los records no se pierden.</p>
 */
public class GameFrame {

    private final JFrame frame;
    private final Progress progress = new Progress();
    private final Records records = new Records();

    private String namePlayer = Config.MENU_NAME_DEFAULT;
    private GamePanel gamePanel;

    public GameFrame() {
        frame = new JFrame("O.U.T.B.R.E.A.K");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setResizable(false);

        showMenu();

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // ------------------------------------------------------------------
    // Navegacion entre pantallas
    // ------------------------------------------------------------------

    // Menu principal (presentacion + opciones + nombre del jugador)
    public void showMenu() {
        stopGame();
        MenuPanel menu = new MenuPanel(Config.SCREEN_WIDTH * Config.SCALE,
                Config.SCREEN_HEIGHT * Config.SCALE, records, this::startMatch);
        show(menu);
    }

    // Empieza una partida con el nombre indicado
    public void startMatch(String name) {
        if (name != null && !name.isBlank()) {
            namePlayer = name.trim();
        }
        showGame();
    }

    // Muestra (o reinicia) la partida desde la ronda 1
    public void showGame() {
        stopGame();
        gamePanel = new GamePanel(Config.SCREEN_WIDTH, Config.SCREEN_HEIGHT, Config.SCALE,
                progress, this::onDeath, namePlayer, records);
        show(gamePanel);
    }

    // Al morir se abre el arbol de habilidades
    private void onDeath() {
        GameResult result = gamePanel != null ? gamePanel.result() : null;
        stopGame();
        SkillTreePanel tree = new SkillTreePanel(
                Config.SCREEN_WIDTH * Config.SCALE, Config.SCREEN_HEIGHT * Config.SCALE,
                progress, this::showGame, () -> showGameOver(result));
        show(tree);
    }

    // Pantalla de fin de partida: muestra el puntaje y el tiempo y deja volver al menu
    private void showGameOver(GameResult result) {
        stopGame();
        GameOverPanel end = new GameOverPanel(Config.SCREEN_WIDTH * Config.SCALE,
                Config.SCREEN_HEIGHT * Config.SCALE, result, this::showMenu);
        show(end);
    }

    // ------------------------------------------------------------------
    // Utilidades
    // ------------------------------------------------------------------

    // Para los hilos del juego antes de cambiar de panel
    private void stopGame() {
        if (gamePanel != null) {
            gamePanel.stopGameThread();
            gamePanel = null;
        }
    }

    private void show(JPanel panel) {
        frame.setContentPane(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        panel.requestFocusInWindow();
    }
}
