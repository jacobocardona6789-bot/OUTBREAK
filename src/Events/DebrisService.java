package Events;

import Logic.Entities.Bullet;

/**
 * Servicio auxiliar que desactiva las balas despues de un tiempo, usando un
 * hilo aparte para no bloquear el bucle de juego.
 */
public class DebrisService {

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

    // Suelta la referencia recibida para que el objeto deje de usarse desde aqui
    public static void removeObject(Object object) {
        object = null;
    }
}
