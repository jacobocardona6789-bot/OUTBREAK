package Visual;

import Logica.Config;

import javax.swing.JFrame;
import javax.swing.WindowConstants;

/**
 * Ventana principal del juego. Crea el panel y lo muestra.
 */
public class GameFrame {

    private final JFrame frame;

    public GameFrame() {
        frame = new JFrame("O.U.T.B.R.E.A.K");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setResizable(false);

        GamePanel panel = new GamePanel(Config.SCREEN_WIDTH, Config.SCREEN_HEIGHT, Config.SCALE);

        frame.add(panel);
        frame.pack();

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
