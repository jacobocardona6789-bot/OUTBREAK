package Eventos;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;

public class KeyHandler extends KeyAdapter {
        private final Set<Integer> down = new HashSet<>();
        private final Set<Integer> pressed = new HashSet<>();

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

        public synchronized boolean isDown(int... codes) {
            for (int c : codes) if (down.contains(c)) return true;
            return false;
        }

        public synchronized boolean wasPressed(int... codes) {
            for (int c : codes) if (pressed.contains(c)) return true;
            return false;
        }

        public synchronized void clearPressed() {
            pressed.clear();
        }
}
