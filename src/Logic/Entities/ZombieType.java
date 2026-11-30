package Logic.Entities;

import Logic.Config;

/**
 * Datos de un tipo de enemigo: sprite, vida, velocidad, dano de contacto,
 * puntos que otorga, tamano, banderas de comportamiento, su ataque especial
 * ({@link Skill}) y sus sonidos.
 */
public final class ZombieType {

    public final String name;
    public final String sprite;
    public final int hp;
    public final double speed;
    public final int contactDamage;
    public final int points;
    public final int size;
    public final boolean boss;
    public final boolean shoots;   // lanza proyectiles
    public final boolean slows;     // ralentiza al jugador al tocarlo
    public final Skill skill;   // ataque/comportamiento especial

    // Sonidos propios del tipo (rutas de recursos .wav)
    public final String hitSound;    // al recibir dano
    public final String deathSound;   // al morir
    public final String ambientSound; // gruñido aleatorio mientras esta vivo

    public ZombieType(String name, String sprite, int hp, double speed,
                      int contactDamage, int points, int size,
                      boolean boss, boolean shoots, boolean slows, Skill skill,
                      String hitSound, String deathSound, String ambientSound) {
        this.name = name;
        this.sprite = sprite;
        this.hp = hp;
        this.speed = speed;
        this.contactDamage = contactDamage;
        this.points = points;
        this.size = size;
        this.boss = boss;
        this.shoots = shoots;
        this.slows = slows;
        this.skill = skill;
        this.hitSound = hitSound;
        this.deathSound = deathSound;
        this.ambientSound = ambientSound;
    }

    // ------------------------------------------------------------------
    // Tipos de oleada
    // ------------------------------------------------------------------

    public static ZombieType normal() {
        return new ZombieType("Zombie", Config.ENEMY_SPRITE, Config.ENEMY_HP, Config.ENEMY_SPEED,
                Config.ENEMY_CONTACT_DAMAGE, Config.ENEMY_POINTS, Config.ENEMY_SIZE, false, false, false,
                Skill.NONE,
                Config.SOUND_ZOMBIE_NORMAL_HIT, Config.SOUND_ZOMBIE_NORMAL_DEAD, Config.SOUND_ZOMBIE_NORMAL_IDLE);
    }

    public static ZombieType heavy() {
        return new ZombieType("Zombie blindado", Config.ENEMY_HEAVY_SPRITE, Config.ENEMY_HEAVY_HP,
                Config.ENEMY_HEAVY_SPEED, Config.ENEMY_HEAVY_CONTACT_DAMAGE, Config.ENEMY_HEAVY_POINTS,
                Config.ENEMY_SIZE, false, false, false, Skill.NONE,
                Config.SOUND_ZOMBIE_HEAVY_HIT, Config.SOUND_ZOMBIE_HEAVY_DEAD, Config.SOUND_ZOMBIE_HEAVY_IDLE);
    }

    public static ZombieType fast() {
        return new ZombieType("Zombie rapido", Config.ZOMBIE_FAST_SPRITE, Config.ZOMBIE_FAST_HP,
                Config.ZOMBIE_FAST_SPEED, Config.ZOMBIE_FAST_CONTACT_DAMAGE, Config.ZOMBIE_FAST_POINTS,
                Config.ENEMY_SIZE, false, false, false, Skill.NONE,
                Config.SOUND_ZOMBIE_FAST_HIT, Config.SOUND_ZOMBIE_FAST_DEAD, Config.SOUND_ZOMBIE_FAST_IDLE);
    }

    public static ZombieType tank() {
        return new ZombieType("Zombie tanque", Config.ZOMBIE_TANK_SPRITE, Config.ZOMBIE_TANK_HP,
                Config.ZOMBIE_TANK_SPEED, Config.ZOMBIE_TANK_CONTACT_DAMAGE, Config.ZOMBIE_TANK_POINTS,
                Config.ZOMBIE_TANK_SIZE, false, false, true, Skill.NONE,
                Config.SOUND_ZOMBIE_TANK_HIT, Config.SOUND_ZOMBIE_TANK_DEAD, Config.SOUND_ZOMBIE_TANK_IDLE);
    }

    // Zombie que se lanza y agarra al jugador (zafarse alternando A/D)
    public static ZombieType grabber() {
        return new ZombieType("Zombie agarrador", Config.ZOMBIE_GRABBER_SPRITE, Config.ZOMBIE_GRABBER_HP,
                Config.ZOMBIE_GRABBER_SPEED, Config.ZOMBIE_GRABBER_CONTACT_DAMAGE, Config.ZOMBIE_GRABBER_POINTS,
                Config.ENEMY_SIZE, false, false, false, Skill.GRABBER,
                Config.SOUND_ZOMBIE_GRABBER_HIT, Config.SOUND_ZOMBIE_GRABBER_DEAD, Config.SOUND_ZOMBIE_GRABBER_IDLE);
    }

    // Zombie que dispara como el escupidor pero sin dejar charca en el suelo
    public static ZombieType shooter() {
        return new ZombieType("Zombie tirador", Config.ZOMBIE_SHOOTER_SPRITE, Config.ZOMBIE_SHOOTER_HP,
                Config.ZOMBIE_SHOOTER_SPEED, Config.ZOMBIE_SHOOTER_CONTACT_DAMAGE, Config.ZOMBIE_SHOOTER_POINTS,
                Config.ENEMY_SIZE, false, true, false, Skill.NONE,
                Config.SOUND_ZOMBIE_SHOOTER_HIT, Config.SOUND_ZOMBIE_SHOOTER_DEAD, Config.SOUND_ZOMBIE_SHOOTER_IDLE);
    }

    // Zombie que se vuelve semi-transparente a intervalos (sigue recibiendo dano)
    public static ZombieType ghost() {
        return new ZombieType("Zombie fantasma", Config.ZOMBIE_GHOST_SPRITE, Config.ZOMBIE_GHOST_HP,
                Config.ZOMBIE_GHOST_SPEED, Config.ZOMBIE_GHOST_CONTACT_DAMAGE, Config.ZOMBIE_GHOST_POINTS,
                Config.ENEMY_SIZE, false, false, false, Skill.GHOST,
                Config.SOUND_ZOMBIE_GHOST_HIT, Config.SOUND_ZOMBIE_GHOST_DEAD, Config.SOUND_ZOMBIE_GHOST_IDLE);
    }

    // ------------------------------------------------------------------
    // Generacion
    // ------------------------------------------------------------------

    // Tipos que pueden salir en las oleadas. El indice coincide con las tablas
    // Config.ZOMBIE_SPAWN_WEIGHT y Config.ZOMBIE_SPAWN_ROUND_MIN.
    public static final int SPAWN_TYPES = 7;

    public static ZombieType spawn(int i) {
        switch (i) {
            case 1:
                return fast();
            case 2:
                return heavy();
            case 3:
                return grabber();
            case 4:
                return shooter();
            case 5:
                return tank();
            case 6:
                return ghost();
            default:
                return normal();
        }
    }

    // i: 0 = Bruto (embestida + onda), 1 = Escupidor (charcas), 2 = Rey (invoca + ralentiza)
    public static ZombieType miniboss(int i) {
        switch (i % 3) {
            case 0:
                return new ZombieType("Miniboss Bruto", Config.MINIBOSS_1_SPRITE, Config.MINIBOSS_1_HP,
                        Config.MINIBOSS_1_SPEED, Config.MINIBOSS_1_CONTACT_DAMAGE, Config.MINIBOSS_POINTS,
                        Config.MINIBOSS_SIZE, true, false, false, Skill.BRUTE,
                        Config.SOUND_MINIBOSS_1_HIT, Config.SOUND_MINIBOSS_1_DEAD, Config.SOUND_MINIBOSS_1_IDLE);
            case 1:
                return new ZombieType("Miniboss Escupidor", Config.MINIBOSS_2_SPRITE, Config.MINIBOSS_2_HP,
                        Config.MINIBOSS_2_SPEED, Config.MINIBOSS_2_CONTACT_DAMAGE, Config.MINIBOSS_POINTS,
                        Config.MINIBOSS_SIZE, true, true, false, Skill.SPITTER,
                        Config.SOUND_MINIBOSS_2_HIT, Config.SOUND_MINIBOSS_2_DEAD, Config.SOUND_MINIBOSS_2_IDLE);
            default:
                return new ZombieType("Miniboss Rey", Config.MINIBOSS_3_SPRITE, Config.MINIBOSS_3_HP,
                        Config.MINIBOSS_3_SPEED, Config.MINIBOSS_3_CONTACT_DAMAGE, Config.MINIBOSS_POINTS,
                        Config.MINIBOSS_SIZE, true, false, true, Skill.KING,
                        Config.SOUND_MINIBOSS_3_HIT, Config.SOUND_MINIBOSS_3_DEAD, Config.SOUND_MINIBOSS_3_IDLE);
        }
    }
}
