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
    BRUTO,       // embestida en linea recta y luego salto con onda expansiva
    ESCUPIDOR,   // dispara y su proyectil deja una charca en el suelo
    REY,         // invoca zombies de refuerzo y ralentiza en area por pulsos
    AGARRADOR,   // se lanza hacia el jugador y lo agarra (zafarse con A/D)
    FANTASMA     // se vuelve semi-transparente a intervalos
}
