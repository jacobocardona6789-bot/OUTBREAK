package Eventos;

import Logica.Entidades.Bullet;

/**
 * Servicio auxiliar que desactiva objetos (por ahora balas) despues de un
 * tiempo, usando un hilo aparte para no bloquear el bucle de juego.
 */
public class DebriService {

    // Desactiva la bala cuando pasan los segundos indicados
    public static void removeBullet(int seconds, Bullet object) {
        new Thread(() -> {
            try {
                Thread.sleep((long) seconds * 1000);
                removeObject(object);
                object.setActive(false);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }).start();
    }

    // Quita la referencia al objeto (no hace nada mas por ahora)
    public static void removeObject(Object object) {
        object = null;
    }
}
