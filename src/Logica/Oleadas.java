package Logica;

/**
 * Reglas de las oleadas por rondas.
 *
 * <p>La ronda {@code r} lanza {@code 8 + 6r} zombies normales y, cada
 * {@link Config#MINIBOSS_EVERY} rondas, un miniboss (distinto cada vez).</p>
 */
public final class Oleadas {

    private Oleadas() {
    }

    // ------------------------------------------------------------------
    // Reglas de la ronda
    // ------------------------------------------------------------------

    // Numero de zombies (sin contar el miniboss) de la ronda indicada
    public static int totalZombies(int ronda) {
        return 8 + 6 * ronda;
    }

    // ------------------------------------------------------------------
    // Miniboss
    // ------------------------------------------------------------------

    // True si la ronda toca miniboss
    public static boolean esRondaMiniboss(int ronda) {
        return ronda % Config.MINIBOSS_EVERY == 0;
    }

    // Indice del miniboss (0, 1, 2) que corresponde a la ronda
    public static int minibossDeRonda(int ronda) {
        return ((ronda / Config.MINIBOSS_EVERY) - 1) % 3;
    }
}
