package Logica.Entidades;

/**
 * Ataque o comportamiento especial de un enemigo. Se guarda en
 * {@link TipoZombie#habilidad} y {@link Enemy} lo interpreta en su update().
 *
 * <p>Asi se pueden crear enemigos con ataques propios reutilizando la misma
 * clase, sin escribir una subclase por cada uno.</p>
 */
public enum Habilidad {
    NINGUNA,     // solo persigue (y dispara si TipoZombie.dispara)
    BRUTO,       // doble embestida, salto con escombros/onda y rugido que cura e invoca
    ESCUPIDOR,   // rafaga de escupitajos (dejan charca), bomba y nube de acido
    REY,         // invoca refuerzos, aura de ralentizacion, teletransporte con lluvia
    AGARRADOR,   // se lanza hacia el jugador y lo agarra (zafarse con A/D)
    FANTASMA     // se vuelve semi-transparente a intervalos
}
