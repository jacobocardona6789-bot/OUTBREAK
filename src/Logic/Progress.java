package Logic;

import java.util.HashSet;
import java.util.Set;

/**
 * Progreso global del jugador: puntos y habilidades desbloqueadas, ademas de
 * los bonus calculados que se aplican al jugador. Se conserva entre partidas
 * mientras el juego siga abierto.
 */
public class Progress {

    private int points = 0;
    private final Set<Integer> unlocked = new HashSet<>();

    // --- Armas ---
    // Armas que posee el jugador (compradas en la tienda)
    private final Set<Integer> weaponsPurchased = new HashSet<>();
    // Las 2 ranuras que lleva encima (indice de arma, o -1 si esta vacia) y cual
    // esta en la mano
    private final int[] slots = {-1, -1};
    private int activeSlot = 0;
    // Municion por arma: balas en el cargador y balas de reserva
    private final int[] magazine = new int[Weapon.amount()];
    private final int[] reserve = new int[Weapon.amount()];

    public Progress() {
        unlocked.add(0);   // el Centro siempre esta desbloqueado
        weaponsPurchased.add(0);  // la Pistola es el arma inicial
        slots[0] = 0;         // empieza con la Pistola en la primera ranura
        newWeaponAmmo(0);
    }

    // ------------------------------------------------------------------
    // Puntos
    // ------------------------------------------------------------------

    public int getPoints() {
        return points;
    }

    public void addPoints(int amount) {
        points += Math.max(0, amount);
    }

    public void subtractPoints(int amount) {
        points = Math.max(0, points - amount);
    }

    // ------------------------------------------------------------------
    // Habilidades
    // ------------------------------------------------------------------

    public boolean has(int id) {
        return unlocked.contains(id);
    }

    public boolean canBuy(int id) {
        Skills.Node n = Skills.node(id);
        if (n == null || has(id) || points < n.cost) {
            return false;
        }
        return requirementsMet(id);
    }

    // True si se cumplen los requisitos. Los nodos con varios requisitos pueden
    // pedirlos todos entre si o bastar con uno (campo alternativo).
    public boolean requirementsMet(int id) {
        Skills.Node n = Skills.node(id);
        if (n == null) {
            return false;
        }
        if (n.requirements.length == 0) {
            return true;
        }
        if (n.alternate) {
            for (int r : n.requirements) {
                if (has(r)) {
                    return true;
                }
            }
            return false;
        }
        for (int r : n.requirements) {
            if (!has(r)) {
                return false;
            }
        }
        return true;
    }

    public boolean buy(int id) {
        if (!canBuy(id)) {
            return false;
        }
        points -= Skills.node(id).cost;
        unlocked.add(id);
        return true;
    }

    // ------------------------------------------------------------------
    // Armas
    // ------------------------------------------------------------------

    public boolean hasWeapon(int index) {
        return weaponsPurchased.contains(index);
    }

    // ------------------------------------------------------------------
    // Ranuras de armas (el jugador lleva 2)
    // ------------------------------------------------------------------

    // Indice de la ranura activa (0 o 1)
    public int getActiveSlot() {
        return activeSlot;
    }

    // Arma que ocupa la ranura indicada, o -1 si esta vacia
    public int weaponInSlot(int slot) {
        return slots[slot];
    }

    // Ranura en la que esta el arma indicada (0, 1 o -1 si no la lleva encima)
    public int weaponSlot(int index) {
        for (int r = 0; r < slots.length; r++) {
            if (slots[r] == index) {
                return r;
            }
        }
        return -1;
    }

    // Indice del arma activa (la Pistola si por lo que sea la ranura esta vacia)
    public int getCurrentWeapon() {
        int index = slots[activeSlot];
        return index < 0 ? 0 : index;
    }

    public Weapon currentWeapon() {
        return Weapon.byIndex(getCurrentWeapon());
    }

    // Alterna entre las 2 ranuras (solo si la otra tiene un arma)
    public void toggleSlot() {
        int other = 1 - activeSlot;
        if (slots[other] >= 0) {
            activeSlot = other;
        }
    }

    // Coloca un arma ya comprada en una ranura: si ya la lleva encima la activa;
    // si hay una ranura libre la ocupa; y si las dos estan llenas sustituye la
    // ranura activa.
    public void equipWeapon(int index) {
        if (!hasWeapon(index)) {
            return;
        }
        int alreadyIs = weaponSlot(index);
        if (alreadyIs >= 0) {
            activeSlot = alreadyIs;
            return;
        }
        for (int r = 0; r < slots.length; r++) {
            if (slots[r] < 0) {
                slots[r] = index;
                activeSlot = r;
                return;
            }
        }
        slots[activeSlot] = index;
    }

    // Precio de un arma aplicando el descuento de la habilidad "Negociante"
    public int weaponPrice(int index) {
        return (int) Math.round(Weapon.byIndex(index).price * shopDiscount());
    }

    // Compra un arma (queda disponible; el GamePanel la coloca en una ranura).
    public boolean buyWeapon(int index) {
        if (hasWeapon(index)) {
            return false;
        }
        int price = weaponPrice(index);
        if (points < price) {
            return false;
        }
        points -= price;
        weaponsPurchased.add(index);
        newWeaponAmmo(index);   // se estrena con cargador lleno y una reserva
        return true;
    }

    // ------------------------------------------------------------------
    // Municion (por arma, con reserva limitada)
    // ------------------------------------------------------------------

    // Tamano del cargador del arma indicada (con las mejoras aplicadas)
    public int magSize(int index) {
        return Math.max(1, (int) Math.round(Config.PLAYER_MAG_SIZE
                * Weapon.byIndex(index).multMagazine * magazineMultiplier()));
    }

    public int magSize() {
        return magSize(getCurrentWeapon());
    }

    public int getMagazine() {
        return magazine[getCurrentWeapon()];
    }

    public int getReserve() {
        return reserve[getCurrentWeapon()];
    }

    public int getReserve(int index) {
        return reserve[index];
    }

    public boolean infiniteAmmo() {
        return Weapon.byIndex(getCurrentWeapon()).infiniteAmmo;
    }

    // True si el arma activa puede recargar (tiene reserva, o es infinita)
    public boolean canReload() {
        return infiniteAmmo() || reserve[getCurrentWeapon()] > 0;
    }

    // Gasta una bala del cargador del arma activa
    public void consumeBullet() {
        int i = getCurrentWeapon();
        if (magazine[i] > 0) {
            magazine[i]--;
        }
    }

    // Termina una recarga: pasa balas de la reserva al cargador
    public void reload() {
        int i = getCurrentWeapon();
        int missing = magSize(i) - magazine[i];
        if (missing <= 0) {
            return;
        }
        if (Weapon.byIndex(i).infiniteAmmo) {
            magazine[i] = magSize(i);
            return;
        }
        int load = Math.min(missing, reserve[i]);
        reserve[i] -= load;
        magazine[i] += load;
    }

    // Compra un paquete de balas para el arma activa. Devuelve false si no hace
    // falta (municion infinita o reserva ya llena).
    public boolean giveAmmoPack() {
        int i = getCurrentWeapon();
        Weapon weapon = Weapon.byIndex(i);
        if (weapon.infiniteAmmo || reserve[i] >= weapon.reserveMax) {
            return false;
        }
        reserve[i] = Math.min(weapon.reserveMax, reserve[i] + weapon.packAmmo);
        return true;
    }

    // Reserva con la que se estrena un arma (una compra) y cargador lleno
    private void newWeaponAmmo(int index) {
        Weapon weapon = Weapon.byIndex(index);
        magazine[index] = magSize(index);
        reserve[index] = weapon.infiniteAmmo ? 0 : weapon.packAmmo;
    }

    // Al reiniciar la partida se pierde el armamento y se vuelve a la Pistola.
    // Los puntos y las habilidades del arbol se conservan.
    public void resetWeapons() {
        weaponsPurchased.clear();
        weaponsPurchased.add(0);
        slots[0] = 0;
        slots[1] = -1;
        activeSlot = 0;
        java.util.Arrays.fill(magazine, 0);
        java.util.Arrays.fill(reserve, 0);
        newWeaponAmmo(0);
    }

    // ------------------------------------------------------------------
    // Bonus calculados (atajo -> id del nodo)
    // ------------------------------------------------------------------

    public double fireRateMultiplier() {
        return has(1) ? 0.9 : 1.0;         // -10% enfriamiento de disparo
    }

    public double magazineMultiplier() {
        return has(2) ? 1.25 : 1.0;
    }

    public double damageMultiplier() {
        return has(3) ? 1.15 : 1.0;
    }

    public double reloadMultiplier() {
        return has(4) ? 0.8 : 1.0;
    }

    public int extraPenetration() {
        return has(5) ? 1 : 0;
    }

    public int extraLife() {
        return has(6) ? 20 : 0;
    }

    public double receivedDamageMultiplier() {
        return has(7) ? 0.9 : 1.0;
    }

    public boolean regeneration() {
        return has(8);
    }

    public double medkitMultiplier() {
        return has(9) ? 1.5 : 1.0;
    }

    public boolean secondChance() {
        return has(10);
    }

    public double speedMultiplier() {
        return has(11) ? 1.08 : 1.0;
    }

    public boolean dash() {
        return has(12);
    }

    public double dashReloadMultiplier() {
        return has(13) ? 0.7 : 1.0;
    }

    public double reductionBraking() {
        return has(14) ? 0.5 : 1.0;
    }

    public boolean dashInvulnerable() {
        return has(15);
    }

    public double pointsMultiplier() {
        double m = 1.0;
        if (has(16)) {
            m *= 1.10;   // Carronero
        }
        if (has(18)) {
            m *= 1.20;   // Botin
        }
        return m;
    }

    public double roundBonusMultiplier() {
        return has(17) ? 1.15 : 1.0;
    }

    public double latePointsMultiplier(int round) {
        return (has(20) && round >= 10) ? 1.5 : 1.0;
    }

    public double shopDiscount() {
        return has(19) ? 0.85 : 1.0;
    }

    public double visionMultiplier() {
        return has(21) ? 1.3 : 1.0;
    }

    public int extraBullets() {
        return has(22) ? 1 : 0;
    }

    public int initialMines() {
        return has(23) ? 2 : 0;
    }

    public boolean companion() {
        return has(24);
    }

    public boolean turret() {
        return has(25);
    }
}
