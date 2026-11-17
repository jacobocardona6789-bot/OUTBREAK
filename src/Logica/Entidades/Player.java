package Logica.Entidades;

import Eventos.KeyHandler;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.List;

public class Player extends Entity {

    private long lastShotTime = 0;
    private static final long FIRE_COOLDOWN_MS = 250;

    private int rotationAngle = 0;

    private List<Bullet> bullets = new ArrayList<>();

    private int middlex,middley;
    private double diagonal;

    public Player(double x, double y, int h, int w) {
        super(x, y, h, w);
        diagonal = w * Math.sqrt(2) / 2;
    }


    public void update(KeyHandler in) {
        boolean leftDown = in.isDown(KeyEvent.VK_A, KeyEvent.VK_LEFT);
        boolean rightDown = in.isDown(KeyEvent.VK_D, KeyEvent.VK_RIGHT);
        boolean upDown = in.isDown(KeyEvent.VK_W, KeyEvent.VK_UP);
        boolean downDown = in.isDown(KeyEvent.VK_S, KeyEvent.VK_DOWN);

        boolean fire = in.isDown(KeyEvent.VK_SPACE);
        long now = System.currentTimeMillis();

        if (fire && now - lastShotTime >= FIRE_COOLDOWN_MS) {
            fireBullet();
            lastShotTime = now;
        }

        if (rightDown) {
            rotationAngle += 5;
        }

        if (leftDown) {
            rotationAngle += -5;
        }

        /*
        if (leftDown) {
            vx += -1 * Math.cos(Math.toRadians(rotationAngle));
            vy += -1 * -Math.sin(Math.toRadians(rotationAngle));
        }

        if (rightDown) {
            vx += 1 * Math.cos(Math.toRadians(rotationAngle));
            vy += -1 * Math.sin(Math.toRadians(rotationAngle));
        }
    */

        if (upDown) {
            vx += 1 * Math.sin(Math.toRadians(rotationAngle));
            vy += 1 * Math.cos(Math.toRadians(rotationAngle));
        }

        if (downDown) {
            vx += -1 * Math.sin(Math.toRadians(rotationAngle));
            vy += -1 * Math.cos(Math.toRadians(rotationAngle));
        }

        x += vx;
        y += vy;

        vx = 0;
        vy = 0;
    }

    @Override
    public void draw(Graphics2D g2) {
        g2.setColor(Color.BLUE);

        middlex = ((int) x + w/2);
        middley = ((int) y + w/2);

        int[] puntosX = new int[4];

        for (int i = 0; i < puntosX.length; i++) {
            puntosX[i] = (int) (diagonal * Math.cos(Math.toRadians(rotationAngle + 45 + 90*i))) + middlex;
        }

        int[] puntosY = new int[4];

        for (int i = 0; i < puntosY.length; i++) {
            puntosY[i] = (int) (diagonal * Math.sin(Math.toRadians(rotationAngle + 45 + 90*i))) - middley;
        }
        
        int[] frentesX = new int[2];
        int[] frentesY = new int[2];

        for (int i = 0; i < frentesX.length; i++) {
            frentesX[i] = (int) (diagonal * Math.cos(Math.toRadians(rotationAngle + 180 + 45 + 90*i))) + middlex;
        }
        for (int i = 0; i < frentesY.length; i++) {
            frentesY[i] = (int) (diagonal * Math.sin(Math.toRadians(rotationAngle + 180 + 45 + 90*i))) - middley;
        }


        
        Polygon rectangulo = new Polygon(puntosX,puntosY,4);
        g2.draw(rectangulo);
        
        g2.setColor(Color.RED);
        g2.drawLine(frentesX[0],frentesY[0],frentesX[1],frentesY[1]);


        //int puntoAx =  (int) (diagonal * Math.cos(Math.toRadians(45))) + middlex;
        //int puntoAy =  (int) (diagonal * Math.sin(Math.toRadians(45))) - middley;

        /*
        g2.setColor(Color.RED);
        Rectangle middle = new Rectangle(middlex,middley, 1,1 );
        g2.fill(middle);
        Rectangle puntoA = new Rectangle(puntoAx,puntoAy,1,1);
        g2.fill(puntoA);
        */
    }

    public List<Bullet> getBullets() {
        return bullets;
    }

    public void fireBullet(){
        double bulletvx = 3 * Math.sin(Math.toRadians(rotationAngle));
        double bulletvy = -3 * Math.cos(Math.toRadians(rotationAngle));
        bullets.add(new Bullet(middlex,-middley,2,2,bulletvx,bulletvy));


    }

    public int getMiddlex() {
        return middlex;
    }

    public int getMiddley() {
        return middley;
    }
}
