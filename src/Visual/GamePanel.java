package Visual;

import Eventos.KeyHandler;
import Logica.Entidades.Bullet;
import Logica.Entidades.Enemy;
import Logica.Entidades.Player;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class GamePanel extends JPanel implements Runnable {

    private final int screenW, screenH, scale;

    private BufferedImage drawingFrame;

    private KeyHandler input = new KeyHandler();

    private Thread gameThread;

    private Player player = new Player(0,0,11,11);
    private Enemy enemy = new Enemy(100,100,11,11,player);


    public GamePanel(int screenW, int screenH, int scale) {
        this.screenW = screenW;
        this.screenH = screenH;
        this.scale = scale;

        setPreferredSize(new Dimension(screenW*scale,screenH*scale));
        setFocusable(true);
        addKeyListener(input);

        drawingFrame = new BufferedImage(screenW,screenH,Image.SCALE_DEFAULT);

        startGameThread();


    }

    public void startGameThread(){
        gameThread = new Thread(this);
        gameThread.start();
    }

    public void run(){

        double drawInterval = 100000000/6;

        long currentTime;
        long lastTime = System.nanoTime();
        double delta = 0;
        long timer = 0;

        int currentFPS = 0;

        while (gameThread != null) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            timer += (currentTime - lastTime);


            lastTime = currentTime;

            if (delta >= 1) {

                update();
                render();
                delta--;
                currentFPS++;
            }
            if (timer > 1000000000) {
                timer = 0;
                //System.out.println(currentFPS);
                currentFPS = 0;
            }

        }


    }


    private void update(){
        player.update(input);
        enemy.update();

        for (Bullet b : player.getBullets()){
            b.update();
        }

    }

    private void render(){

        // Consigue el g2d del bufferedImage
        Graphics2D g2 = drawingFrame.createGraphics();

        //Limpia el fondo
        g2.setColor(Color.BLACK);
        g2.fillRect(0,0, screenW, screenH);

        // Aqui va lo que renderiza

        g2.translate(-player.getMiddlex() + screenW / 2,player.getMiddley() + screenH/2);
        player.draw(g2);
        enemy.draw(g2);
        for (Bullet b : player.getBullets()){
            b.draw(g2);
        }

        // Pinta el frame
        g2.dispose();
        repaint();


    }

    // Pone el buffered image en el panel
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.drawImage(drawingFrame,0,0, screenW *scale, screenH *scale,null);

    }

}
