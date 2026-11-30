package Visual;

import Events.KeyHandler;
import Events.SoundPlayer;
import Logic.Weapon;
import Logic.Config;
import Logic.Progress;
import Logic.Entities.Player;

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
public class Shop {

    private final Progress progress;
    private final Player player;
    private final BufferedImage panelSprite = Sprites.load(Config.UI_PANEL);

    public Shop(Progress progress, Player player) {
        this.progress = progress;
        this.player = player;
    }

    // ------------------------------------------------------------------
    // Interaccion
    // ------------------------------------------------------------------

    // Atiende las teclas de la tienda. Devuelve false si el jugador la cerro.
    public boolean update(KeyHandler input) {
        if (input.wasPressed(Config.KEY_INTERACT, KeyEvent.VK_ESCAPE)) {
            SoundPlayer.play(Config.SOUND_SHOP_CLOSE);
            return false;
        }

        // Cambiar de ranura activa (con Q): el arma que compres/equipes ira a esa
        // ranura y tambien es el arma a la que se le compra municion.
        if (input.wasPressed(Config.KEY_SWITCH_WEAPON)) {
            progress.toggleSlot();
            player.onWeaponChange();
            return true;
        }

        // Consumibles: teclas 1..4
        for (int i = 0; i < 4; i++) {
            if (input.wasPressed(KeyEvent.VK_1 + i)) {
                buy(i);
                return true;
            }
        }

        // Volver a la pistola: tecla 0
        if (input.wasPressed(KeyEvent.VK_0)) {
            equipWeapon(0);
            return true;
        }

        // Armas: teclas 5..8 para las armas 1..4 (comprar o equipar)
        for (int i = 1; i < Weapon.amount(); i++) {
            if (input.wasPressed(KeyEvent.VK_0 + 4 + i)) {
                buyOrEquipWeapon(i);
                return true;
            }
        }
        return true;
    }

    // Compra el arma si no la tienes y la equipa; si ya la tienes, solo la equipa
    private void buyOrEquipWeapon(int index) {
        if (progress.hasWeapon(index)) {
            equipWeapon(index);
        } else if (progress.buyWeapon(index)) {
            SoundPlayer.play(Config.SOUND_SHOP_BUY);
            equipWeapon(index);
        }
    }

    private void equipWeapon(int index) {
        if (progress.hasWeapon(index)) {
            progress.equipWeapon(index);
            player.onWeaponChange();
        }
    }

    private int price(int base) {
        return (int) Math.round(base * progress.shopDiscount());
    }

    // Compra un suministro: 0 curar, 1 municion, 2 vida maxima, 3 minas
    public void buy(int option) {
        boolean ok = false;
        switch (option) {
            case 0 -> {
                int p = price(Config.SHOP_PRICE_HEAL);
                if (progress.getPoints() >= p && player.getHp() < player.getMaxHp()) {
                    progress.subtractPoints(p);
                    player.heal((int) Math.round(Config.SHOP_HEAL_AMOUNT * progress.medkitMultiplier()));
                    ok = true;
                }
            }
            case 1 -> {
                int p = price(Config.SHOP_PRICE_AMMO);
                if (progress.getPoints() >= p && progress.giveAmmoPack()) {
                    progress.subtractPoints(p);
                    ok = true;
                }
            }
            case 2 -> {
                int p = price(Config.SHOP_PRICE_MAXHP);
                if (progress.getPoints() >= p && player.canIncreaseMaxHp()) {
                    progress.subtractPoints(p);
                    player.increaseMaxHp(Config.SHOP_MAXHP_AMOUNT);
                    ok = true;
                }
            }
            case 3 -> {
                int p = price(Config.SHOP_PRICE_MINES);
                if (progress.getPoints() >= p) {
                    progress.subtractPoints(p);
                    player.addMines(Config.SHOP_MINES_AMOUNT);
                    ok = true;
                }
            }
            default -> {
            }
        }
        if (ok) {
            SoundPlayer.play(Config.SOUND_SHOP_BUY);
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
        Sprites.dibujar9(g2, panelSprite, x, y, w, h, Config.UI_PANEL_EDGE);

        // Cabecera
        g2.setFont(GameFont.get(Font.BOLD, 26));
        g2.setColor(new Color(255, 255, 255));
        Ui.center(g2, "TIENDA  (Helicoptero)", x + w / 2, y + 46);

        g2.setFont(GameFont.get(Font.BOLD, 20));
        g2.setColor(new Color(255, 174, 174));
        Ui.center(g2, "Puntos: " + progress.getPoints(), x + w / 2, y + 78);

        int colLeft = x + 44;
        int colRight = x + w - 44;

        // --- Suministros ---
        g2.setFont(GameFont.get(Font.BOLD, 16));
        g2.setColor(new Color(188, 90, 90));
        g2.drawString("SUMINISTROS", colLeft, y + 112);

        int fy = y + 142;
        int jump = 32;
        row(g2, colLeft, colRight, fy,
                "[1] Curar " + Config.SHOP_HEAL_AMOUNT + " de vida  (" + player.getHp() + "/" + player.getMaxHp() + ")",
                price(Config.SHOP_PRICE_HEAL) + " pts");
        String textAmmo;
        if (player.infiniteAmmo()) {
            textAmmo = "[2] Municion  (Q: elige un arma con reserva)";
        } else {
            Weapon active = progress.currentWeapon();
            textAmmo = "[2] +" + active.packAmmo + " balas de " + active.name
                    + "  (" + player.getReserve() + "/" + active.reserveMax + ")";
        }
        row(g2, colLeft, colRight, fy + jump, textAmmo, price(Config.SHOP_PRICE_AMMO) + " pts");
        row(g2, colLeft, colRight, fy + jump * 2,
                "[3] +" + Config.SHOP_MAXHP_AMOUNT + " de vida maxima  (tope +" + Config.SHOP_MAXHP_CAP
                        + ", llevas +" + player.getPurchasedMaxHp() + ")",
                price(Config.SHOP_PRICE_MAXHP) + " pts");
        row(g2, colLeft, colRight, fy + jump * 3,
                "[4] +" + Config.SHOP_MINES_AMOUNT + " minas", price(Config.SHOP_PRICE_MINES) + " pts");

        // --- Armas ---
        int sectionWeapons = fy + jump * 3 + 30;
        g2.setFont(GameFont.get(Font.BOLD, 16));
        g2.setColor(new Color(188, 90, 90));
        g2.drawString("ARMAS  (2 ranuras: Q cambia la activa)", colLeft, sectionWeapons);

        int rowWeapon = sectionWeapons + 28;
        int jumpWeapon = 36;
        for (int i = 0; i < Weapon.amount(); i++) {
            drawWeaponRow(g2, x, w, rowWeapon + i * jumpWeapon, i);
        }

        // Pie
        g2.setFont(GameFont.get(Font.BOLD, 15));
        g2.setColor(new Color(200, 200, 200));
        Ui.center(g2, "Q cambia de ranura   ·   E / ESC para salir", x + w / 2, y + h - 24);
    }

    // Dibuja una fila de suministro (texto a la izquierda, precio a la derecha)
    private void row(Graphics2D g2, int xLeft, int xRight, int y, String left, String right) {
        g2.setFont(GameFont.get(Font.PLAIN, 16));
        g2.setColor(Color.WHITE);
        g2.drawString(left, xLeft, y);

        g2.setFont(GameFont.get(Font.BOLD, 16));
        g2.setColor(new Color(230, 235, 245));
        g2.drawString(right, xRight - g2.getFontMetrics().stringWidth(right), y);
    }

    // Dibuja una fila de arma: tecla, icono, nombre y estado/precio
    private void drawWeaponRow(Graphics2D g2, int x, int w, int y, int index) {
        Weapon weapon = Weapon.byIndex(index);
        String key = "[" + (index == 0 ? "0" : String.valueOf(index + 4)) + "]";

        g2.setFont(GameFont.get(Font.BOLD, 16));
        g2.setColor(new Color(255, 174, 174));
        g2.drawString(key, x + 44, y);

        if (weapon.image != null) {
            g2.drawImage(weapon.image, x + 84, y - 20, 26, 26, null);
        }

        g2.setFont(GameFont.get(Font.PLAIN, 16));
        g2.setColor(Color.WHITE);
        g2.drawString(weapon.name, x + 122, y);

        int slot = progress.weaponSlot(index);
        String state;
        Color color;
        if (slot >= 0 && slot == progress.getActiveSlot()) {
            state = "Ranura " + (slot + 1) + " (activa)";
            color = new Color(255, 0, 0);
        } else if (slot >= 0) {
            state = "Ranura " + (slot + 1);
            color = new Color(150, 210, 150);
        } else if (progress.hasWeapon(index)) {
            state = "Equipar";
            color = new Color(255, 255, 255);
        } else {
            int p = price(weapon.price);
            state = p + " pts";
            color = progress.getPoints() >= p ? new Color(230, 235, 245) : new Color(230, 130, 130);
        }

        g2.setFont(GameFont.get(Font.BOLD, 16));
        g2.setColor(color);
        g2.drawString(state, x + w - 44 - g2.getFontMetrics().stringWidth(state), y);
    }
}
