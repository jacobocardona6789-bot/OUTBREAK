package Visual;

import Eventos.KeyHandler;
import Eventos.SoundPlayer;
import Logica.Arma;
import Logica.Config;
import Logica.Progreso;
import Logica.Entidades.Player;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

/**
 * Tienda del helicoptero.
 *
 * <p>Agrupa la logica de compra (teclas 1..4 para suministros y 5..8 para las
 * armas) y su dibujo a pantalla completa. {@link GamePanel} solo decide cuando
 * abrirla (durante el descanso, cerca del helicoptero) y le pasa las teclas.</p>
 */
public class Tienda {

    private final Progreso progreso;
    private final Player player;
    private final BufferedImage panelSprite = Sprites.cargar(Config.UI_PANEL);

    public Tienda(Progreso progreso, Player player) {
        this.progreso = progreso;
        this.player = player;
    }

    // ------------------------------------------------------------------
    // Interaccion
    // ------------------------------------------------------------------

    // Atiende las teclas de la tienda. Devuelve false si el jugador la cerro.
    public boolean actualizar(KeyHandler input) {
        if (input.wasPressed(Config.KEY_INTERACT, KeyEvent.VK_ESCAPE)) {
            SoundPlayer.play(Config.SOUND_TIENDA_CERRAR);
            return false;
        }

        // Cambiar de ranura activa (con Q): el arma que compres/equipes ira a esa
        // ranura y tambien es el arma a la que se le compra municion.
        if (input.wasPressed(Config.KEY_SWITCH_WEAPON)) {
            progreso.alternarRanura();
            player.alCambiarArma();
            return true;
        }

        // Consumibles: teclas 1..4
        for (int i = 0; i < 4; i++) {
            if (input.wasPressed(KeyEvent.VK_1 + i)) {
                comprar(i);
                return true;
            }
        }

        // Volver a la pistola: tecla 0
        if (input.wasPressed(KeyEvent.VK_0)) {
            equiparArma(0);
            return true;
        }

        // Armas: teclas 5..8 para las armas 1..4 (comprar o equipar)
        for (int i = 1; i < Arma.cantidad(); i++) {
            if (input.wasPressed(KeyEvent.VK_0 + 4 + i)) {
                comprarOEquiparArma(i);
                return true;
            }
        }
        return true;
    }

    // Compra el arma si no la tienes y la equipa; si ya la tienes, solo la equipa
    private void comprarOEquiparArma(int indice) {
        if (progreso.tieneArma(indice)) {
            equiparArma(indice);
        } else if (progreso.comprarArma(indice)) {
            SoundPlayer.play(Config.SOUND_TIENDA_COMPRAR);
            equiparArma(indice);
        }
    }

    private void equiparArma(int indice) {
        if (progreso.tieneArma(indice)) {
            progreso.equiparArma(indice);
            player.alCambiarArma();
        }
    }

    private int precio(int base) {
        return (int) Math.round(base * progreso.descuentoTienda());
    }

    // Compra un suministro: 0 curar, 1 municion, 2 vida maxima, 3 minas
    public void comprar(int opcion) {
        boolean ok = false;
        switch (opcion) {
            case 0 -> {
                int p = precio(Config.SHOP_PRICE_HEAL);
                if (progreso.getPuntos() >= p && player.getHp() < player.getMaxHp()) {
                    progreso.restarPuntos(p);
                    player.curar((int) Math.round(Config.SHOP_HEAL_AMOUNT * progreso.multiplicadorBotiquin()));
                    ok = true;
                }
            }
            case 1 -> {
                int p = precio(Config.SHOP_PRICE_AMMO);
                if (progreso.getPuntos() >= p && progreso.darPaqueteMunicion()) {
                    progreso.restarPuntos(p);
                    ok = true;
                }
            }
            case 2 -> {
                int p = precio(Config.SHOP_PRICE_MAXHP);
                if (progreso.getPuntos() >= p && player.puedeSubirMaxHp()) {
                    progreso.restarPuntos(p);
                    player.subirMaxHp(Config.SHOP_MAXHP_AMOUNT);
                    ok = true;
                }
            }
            case 3 -> {
                int p = precio(Config.SHOP_PRICE_MINES);
                if (progreso.getPuntos() >= p) {
                    progreso.restarPuntos(p);
                    player.addMinas(Config.SHOP_MINES_AMOUNT);
                    ok = true;
                }
            }
            default -> {
            }
        }
        if (ok) {
            SoundPlayer.play(Config.SOUND_TIENDA_COMPRAR);
        }
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------

    public void dibujar(Graphics2D g2, int screenW, int screenH) {
        g2.setColor(new Color(0, 0, 0, 190));
        g2.fillRect(0, 0, screenW, screenH);

        int w = 700;
        int h = 548;
        int x = (screenW - w) / 2;
        int y = (screenH - h) / 2;

        // Panel con sprite (9-slice)
        Sprites.dibujar9(g2, panelSprite, x, y, w, h, Config.UI_PANEL_BORDE);

        // Cabecera
        g2.setFont(Fuente.get(Font.BOLD, 26));
        g2.setColor(new Color(255, 255, 255));
        Ui.centrar(g2, "TIENDA  (Helicoptero)", x + w / 2, y + 46);

        g2.setFont(Fuente.get(Font.BOLD, 20));
        g2.setColor(new Color(255, 174, 174));
        Ui.centrar(g2, "Puntos: " + progreso.getPuntos(), x + w / 2, y + 78);

        int colIzq = x + 44;
        int colDer = x + w - 44;

        // --- Suministros ---
        g2.setFont(Fuente.get(Font.BOLD, 16));
        g2.setColor(new Color(188, 90, 90));
        g2.drawString("SUMINISTROS", colIzq, y + 112);

        int fy = y + 142;
        int salto = 32;
        fila(g2, colIzq, colDer, fy,
                "[1] Curar " + Config.SHOP_HEAL_AMOUNT + " de vida  (" + player.getHp() + "/" + player.getMaxHp() + ")",
                precio(Config.SHOP_PRICE_HEAL) + " pts");
        String textoMunicion;
        if (player.municionInfinita()) {
            textoMunicion = "[2] Municion  (Q: elige un arma con reserva)";
        } else {
            Arma activa = progreso.armaActual();
            textoMunicion = "[2] +" + activa.paqueteMunicion + " balas de " + activa.nombre
                    + "  (" + player.getReserva() + "/" + activa.reservaMax + ")";
        }
        fila(g2, colIzq, colDer, fy + salto, textoMunicion, precio(Config.SHOP_PRICE_AMMO) + " pts");
        fila(g2, colIzq, colDer, fy + salto * 2,
                "[3] +" + Config.SHOP_MAXHP_AMOUNT + " de vida maxima  (tope +" + Config.SHOP_MAXHP_CAP
                        + ", llevas +" + player.getMaxHpComprada() + ")",
                precio(Config.SHOP_PRICE_MAXHP) + " pts");
        fila(g2, colIzq, colDer, fy + salto * 3,
                "[4] +" + Config.SHOP_MINES_AMOUNT + " minas", precio(Config.SHOP_PRICE_MINES) + " pts");

        // --- Armas ---
        int seccionArmas = fy + salto * 3 + 30;
        g2.setFont(Fuente.get(Font.BOLD, 16));
        g2.setColor(new Color(188, 90, 90));
        g2.drawString("ARMAS  (2 ranuras: Q cambia la activa)", colIzq, seccionArmas);

        int filaArma = seccionArmas + 28;
        int saltoArma = 36;
        for (int i = 0; i < Arma.cantidad(); i++) {
            dibujarFilaArma(g2, x, w, filaArma + i * saltoArma, i);
        }

        // Pie
        g2.setFont(Fuente.get(Font.BOLD, 15));
        g2.setColor(new Color(200, 200, 200));
        Ui.centrar(g2, "Q cambia de ranura   \u00b7   E / ESC para salir", x + w / 2, y + h - 24);
    }

    // Dibuja una fila de suministro (texto a la izquierda, precio a la derecha)
    private void fila(Graphics2D g2, int xIzq, int xDer, int y, String izq, String der) {
        g2.setFont(Fuente.get(Font.PLAIN, 16));
        g2.setColor(Color.WHITE);
        g2.drawString(izq, xIzq, y);

        g2.setFont(Fuente.get(Font.BOLD, 16));
        g2.setColor(new Color(230, 235, 245));
        g2.drawString(der, xDer - g2.getFontMetrics().stringWidth(der), y);
    }

    // Dibuja una fila de arma: tecla, icono, nombre y estado/precio
    private void dibujarFilaArma(Graphics2D g2, int x, int w, int y, int indice) {
        Arma arma = Arma.porIndice(indice);
        String tecla = "[" + (indice == 0 ? "0" : String.valueOf(indice + 4)) + "]";

        g2.setFont(Fuente.get(Font.BOLD, 16));
        g2.setColor(new Color(255, 174, 174));
        g2.drawString(tecla, x + 44, y);

        if (arma.imagen != null) {
            g2.drawImage(arma.imagen, x + 84, y - 20, 26, 26, null);
        }

        g2.setFont(Fuente.get(Font.PLAIN, 16));
        g2.setColor(Color.WHITE);
        g2.drawString(arma.nombre, x + 122, y);

        int ranura = progreso.ranuraDeArma(indice);
        String estado;
        Color color;
        if (ranura >= 0 && ranura == progreso.getRanuraActiva()) {
            estado = "Ranura " + (ranura + 1) + " (activa)";
            color = new Color(255, 0, 0);
        } else if (ranura >= 0) {
            estado = "Ranura " + (ranura + 1);
            color = new Color(150, 210, 150);
        } else if (progreso.tieneArma(indice)) {
            estado = "Equipar";
            color = new Color(255, 255, 255);
        } else {
            int p = precio(arma.precio);
            estado = p + " pts";
            color = progreso.getPuntos() >= p ? new Color(230, 235, 245) : new Color(230, 130, 130);
        }

        g2.setFont(Fuente.get(Font.BOLD, 16));
        g2.setColor(color);
        g2.drawString(estado, x + w - 44 - g2.getFontMetrics().stringWidth(estado), y);
    }
}
