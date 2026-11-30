package Logic;

import javax.swing.Timer;

/**
 * Puntaje de una partida: el marcador que solo sirve para batir records (a
 * diferencia de los puntos de {@link Progress}, que se gastan en la tienda y el
 * arbol) y el tiempo jugado.
 *
 * <p>El tiempo se cuenta con un {@link javax.swing.Timer} que se dispara una vez
 * por segundo mientras la partida esta activa.</p>
 */
public class Score {

    private final Timer timer;
    private int score;
    private volatile int seconds;

    public Score() {
        timer = new Timer(1000, e -> seconds++);
        timer.setCoalesce(true);
    }

    // ------------------------------------------------------------------
    // Ciclo de partida
    // ------------------------------------------------------------------

    // Empieza una partida nueva: marcador y tiempo a cero, y arranca el reloj
    public void start() {
        score = 0;
        seconds = 0;
        timer.start();
    }

    // Detiene el reloj (al morir)
    public void stop() {
        timer.stop();
    }

    // ------------------------------------------------------------------
    // Marcador y tiempo
    // ------------------------------------------------------------------

    // Suma al marcador (nunca resta)
    public void add(int amount) {
        score += Math.max(0, amount);
    }

    public int getScore() {
        return score;
    }

    public int getSeconds() {
        return seconds;
    }

    public boolean active() {
        return timer.isRunning();
    }

    // Tiempo jugado en formato mm:ss (o h:mm:ss si pasa de una hora)
    public String getFormattedTime() {
        return format(seconds);
    }

    public static String format(int totalSec) {
        int s = Math.max(0, totalSec);
        int h = s / 3600;
        int m = (s % 3600) / 60;
        int sec = s % 60;
        if (h > 0) {
            return String.format("%d:%02d:%02d", h, m, sec);
        }
        return String.format("%02d:%02d", m, sec);
    }
}
