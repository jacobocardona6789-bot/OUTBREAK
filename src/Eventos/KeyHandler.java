package Eventos;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;

/**
 * Registra el estado del teclado.
 *
 * <p>{@link #isDown} indica si una tecla esta pulsada ahora mismo y
 * {@link #wasPressed} si se pulso desde la ultima vez que se limpiaron.</p>
 */
public class KeyHandler extends KeyAdapter {

    private final Set<Integer> down = new HashSet<>();
    private final Set<Integer> pressed = new HashSet<>();

    // ------------------------------------------------------------------
    // Eventos del teclado
    // ------------------------------------------------------------------

    @Override
    public synchronized void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (!down.contains(code)) {
            pressed.add(code);
        }
        down.add(code);
    }

    @Override
    public synchronized void keyReleased(KeyEvent e) {
        down.remove(e.getKeyCode());
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    // Devuelve true si cualquiera de las teclas indicadas esta pulsada
    public synchronized boolean isDown(int... codes) {
        for (int c : codes) {
            if (down.contains(c)) {
                return true;
            }
        }
        return false;
    }

    // Devuelve true si cualquiera de las teclas indicadas se pulso
    public synchronized boolean wasPressed(int... codes) {
        for (int c : codes) {
            if (pressed.contains(c)) {
                return true;
            }
        }
        return false;
    }

    public synchronized void clearPressed() {
        pressed.clear();
    }
}
