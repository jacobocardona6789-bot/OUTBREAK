package Logic;

/**
 * Reglas de las oleadas por rondas.
 *
 * <p>La ronda {@code r} lanza {@code 8 + 6r} zombies normales y, cada
 * {@link Config#MINIBOSS_EVERY} rondas, un miniboss (distinto cada vez).</p>
 */
public final class Waves {

    private Waves() {
    }


    // Reglas de la ronda


    // Numero de zombies (sin contar el miniboss) de la ronda indicada
    public static int totalZombies(int round) {
        if(round == 0){
            return 8;
        }

        return totalZombies(round - 1) + 6;
    }


    // Miniboss


    // True si la ronda toca miniboss
    public static boolean isRoundMiniboss(int round) {
        return round % Config.MINIBOSS_EVERY == 0;
    }

    // Indice del miniboss (0, 1, 2) que corresponde a la ronda
    public static int minibossOfRound(int round) {
        return ((round / Config.MINIBOSS_EVERY) - 1) % 3;
    }
}
