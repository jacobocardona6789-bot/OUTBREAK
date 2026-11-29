package Logica;

import javax.swing.Timer;

/**
 * Puntaje de una partida: el marcador que solo sirve para batir records (a
 * diferencia de los puntos de {@link Progreso}, que se gastan en la tienda y el
 * arbol) y el tiempo jugado.
 *
 * <p>El tiempo se cuenta con un {@link javax.swing.Timer} que se dispara una vez
 * por segundo mientras la partida esta activa.</p>
 */
public class Puntaje {

    private final Timer timer;
    private int puntaje;
    private volatile int segundos;

    public Puntaje() {
        timer = new Timer(1000, e -> segundos++);
        timer.setCoalesce(true);
    }

    // ------------------------------------------------------------------
    // Ciclo de partida
    // ------------------------------------------------------------------

    // Empieza una partida nueva: marcador y tiempo a cero, y arranca el reloj
    public void iniciar() {
        puntaje = 0;
        segundos = 0;
        timer.start();
    }

    // Detiene el reloj (al morir)
    public void detener() {
        timer.stop();
    }

    // ------------------------------------------------------------------
    // Marcador y tiempo
    // ------------------------------------------------------------------

    // Suma al marcador (nunca resta)
    public void sumar(int cantidad) {
        puntaje += Math.max(0, cantidad);
    }

    public int getPuntaje() {
        return puntaje;
    }

    public int getSegundos() {
        return segundos;
    }

    public boolean activo() {
        return timer.isRunning();
    }

    // Tiempo jugado en formato mm:ss (o h:mm:ss si pasa de una hora)
    public String getTiempoFormateado() {
        return formatear(segundos);
    }

    public static String formatear(int totalSeg) {
        int s = Math.max(0, totalSeg);
        int h = s / 3600;
        int m = (s % 3600) / 60;
        int seg = s % 60;
        if (h > 0) {
            return String.format("%d:%02d:%02d", h, m, seg);
        }
        return String.format("%02d:%02d", m, seg);
    }
}
