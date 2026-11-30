package Logic.Entities;

/**
 * Ataque o comportamiento especial de un enemigo. Se guarda en
 * {@link ZombieType#skill} y {@link Enemy} lo interpreta en su update().
 *
 * <p>Asi se pueden crear enemigos con ataques propios reutilizando la misma
 * clase, sin escribir una subclase por cada uno.</p>
 */
public enum Skill {
    NONE,     // solo persigue (y dispara si ZombieType.shoots)
    BRUTE,       // doble embestida, salto con escombros/onda y rugido que cura e invoca
    SPITTER,   // rafaga de escupitajos (dejan charca), bomba y nube de acido
    KING,         // invoca refuerzos, aura de ralentizacion, teletransporte con lluvia
    GRABBER,   // se lanza hacia el jugador y lo agarra (zafarse con A/D)
    GHOST     // se vuelve semi-transparente a intervalos
}
