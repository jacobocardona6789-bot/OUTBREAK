package Visual;

import Logica.Config;
import Logica.Progreso;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/**
 * Ventana principal del juego.
 *
 * <p>Alterna entre el panel de juego y el arbol de habilidades. El progreso
 * ({@link Progreso}) vive aqui, de modo que se conserva al morir y volver a
 * empezar: los puntos y las mejoras no se pierden.</p>
 */
public class GameFrame {

    private final JFrame frame;
    private final Progreso progreso = new Progreso();

    private GamePanel gamePanel;

    public GameFrame() {
        frame = new JFrame("O.U.T.B.R.E.A.K");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setResizable(false);

        mostrarJuego();

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // Muestra (o reinicia) la partida desde la ronda 1
    public void mostrarJuego() {
        if (gamePanel != null) {
            gamePanel.stopGameThread();
        }
        gamePanel = new GamePanel(Config.SCREEN_WIDTH, Config.SCREEN_HEIGHT, Config.SCALE,
                progreso, this::alMorir);
        mostrar(gamePanel);
    }

    // Al morir se abre el arbol de habilidades
    private void alMorir() {
        if (gamePanel != null) {
            gamePanel.stopGameThread();
        }
        ArbolHabilidadesPanel arbol = new ArbolHabilidadesPanel(
                Config.SCREEN_WIDTH * Config.SCALE, Config.SCREEN_HEIGHT * Config.SCALE,
                progreso, this::mostrarJuego);
        mostrar(arbol);
    }

    private void mostrar(JPanel panel) {
        frame.setContentPane(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        panel.requestFocusInWindow();
    }
}
