package Logica.Entidades;

import Logica.Config;

/**
 * Datos de un tipo de enemigo: sprite, vida, velocidad, dano de contacto,
 * puntos que otorga, tamano y banderas de comportamiento.
 */
public final class TipoZombie {

    public final String nombre;
    public final String sprite;
    public final int hp;
    public final double velocidad;
    public final int danoContacto;
    public final int puntos;
    public final int tamano;
    public final boolean boss;
    public final boolean dispara;   // lanza proyectiles
    public final boolean frena;     // ralentiza al jugador al tocarlo

    public TipoZombie(String nombre, String sprite, int hp, double velocidad,
                      int danoContacto, int puntos, int tamano,
                      boolean boss, boolean dispara, boolean frena) {
        this.nombre = nombre;
        this.sprite = sprite;
        this.hp = hp;
        this.velocidad = velocidad;
        this.danoContacto = danoContacto;
        this.puntos = puntos;
        this.tamano = tamano;
        this.boss = boss;
        this.dispara = dispara;
        this.frena = frena;
    }

    public static TipoZombie normal() {
        return new TipoZombie("Zombie", Config.ENEMY_SPRITE, Config.ENEMY_HP, Config.ENEMY_SPEED,
                Config.ENEMY_CONTACT_DAMAGE, Config.ENEMY_POINTS, Config.ENEMY_SIZE, false, false, false);
    }

    public static TipoZombie pesado() {
        return new TipoZombie("Zombie blindado", Config.ENEMY_HEAVY_SPRITE, Config.ENEMY_HEAVY_HP,
                Config.ENEMY_HEAVY_SPEED, Config.ENEMY_HEAVY_CONTACT_DAMAGE, Config.ENEMY_HEAVY_POINTS,
                Config.ENEMY_SIZE, false, false, false);
    }

    public static TipoZombie rapido() {
        return new TipoZombie("Zombie rapido", Config.ZOMBIE_FAST_SPRITE, Config.ZOMBIE_FAST_HP,
                Config.ZOMBIE_FAST_SPEED, Config.ZOMBIE_FAST_CONTACT_DAMAGE, Config.ZOMBIE_FAST_POINTS,
                Config.ENEMY_SIZE, false, false, false);
    }

    public static TipoZombie tanque() {
        return new TipoZombie("Zombie tanque", Config.ZOMBIE_TANK_SPRITE, Config.ZOMBIE_TANK_HP,
                Config.ZOMBIE_TANK_SPEED, Config.ZOMBIE_TANK_CONTACT_DAMAGE, Config.ZOMBIE_TANK_POINTS,
                Config.ZOMBIE_TANK_SIZE, false, false, true);
    }

    // i: 0 = Bruto, 1 = Escupidor (dispara), 2 = Rey
    public static TipoZombie miniboss(int i) {
        switch (i % 3) {
            case 0:
                return new TipoZombie("Miniboss Bruto", Config.MINIBOSS_1_SPRITE, Config.MINIBOSS_1_HP,
                        Config.MINIBOSS_1_SPEED, Config.MINIBOSS_1_CONTACT_DAMAGE, Config.MINIBOSS_POINTS,
                        Config.MINIBOSS_SIZE, true, false, false);
            case 1:
                return new TipoZombie("Miniboss Escupidor", Config.MINIBOSS_2_SPRITE, Config.MINIBOSS_2_HP,
                        Config.MINIBOSS_2_SPEED, Config.MINIBOSS_2_CONTACT_DAMAGE, Config.MINIBOSS_POINTS,
                        Config.MINIBOSS_SIZE, true, true, false);
            default:
                return new TipoZombie("Miniboss Rey", Config.MINIBOSS_3_SPRITE, Config.MINIBOSS_3_HP,
                        Config.MINIBOSS_3_SPEED, Config.MINIBOSS_3_CONTACT_DAMAGE, Config.MINIBOSS_POINTS,
                        Config.MINIBOSS_SIZE, true, false, true);
        }
    }
}
