package Visual;

import Logica.Entidades.Player;

import javax.swing.*;

public class GameFrame {

    private JFrame frame;




    public GameFrame() {
        frame = new JFrame("O.U.T.B.R.E.A.K");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setResizable(false);

        GamePanel panel = new GamePanel(257,244,3);

        frame.add(panel);
        frame.pack();

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

    }
}
