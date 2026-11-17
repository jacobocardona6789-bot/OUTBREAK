package Eventos;

import Logica.Entidades.Bullet;

public class DebriService {


    public static void removeBullet(int time, Bullet object) {
        new Thread(() -> {
            try {
                Thread.sleep((long) time * 1000);
                removeObject(object);
                object.setActive(false);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

        }).start();
    }

    public static void removeObject(Object object){
        object = null;
    }

}
