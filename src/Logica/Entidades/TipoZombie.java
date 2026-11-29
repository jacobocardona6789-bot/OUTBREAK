package Logica.Entidades;

import Logica.Config;

/**
 * Datos de un tipo de enemigo: sprite, vida, velocidad, dano de contacto,
 * puntos que otorga, tamano, banderas de comportamiento, su ataque especial
 * ({@link Habilidad}) y sus sonidos.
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
    public final Habilidad habilidad;   // ataque/comportamiento especial

    // Sonidos propios del tipo (rutas de recursos .wav)
    public final String sonidoGolpe;    // al recibir dano
    public final String sonidoMuerte;   // al morir
    public final String sonidoAmbiente; // gruñido aleatorio mientras esta vivo

    public TipoZombie(String nombre, String sprite, int hp, double velocidad,
                      int danoContacto, int puntos, int tamano,
                      boolean boss, boolean dispara, boolean frena, Habilidad habilidad,
                      String sonidoGolpe, String sonidoMuerte, String sonidoAmbiente) {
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
        this.habilidad = habilidad;
        this.sonidoGolpe = sonidoGolpe;
        this.sonidoMuerte = sonidoMuerte;
        this.sonidoAmbiente = sonidoAmbiente;
    }

    // ------------------------------------------------------------------
    // Tipos de oleada
    // ------------------------------------------------------------------

    public static TipoZombie normal() {
        return new TipoZombie("Zombie", Config.ENEMY_SPRITE, Config.ENEMY_HP, Config.ENEMY_SPEED,
                Config.ENEMY_CONTACT_DAMAGE, Config.ENEMY_POINTS, Config.ENEMY_SIZE, false, false, false,
                Habilidad.NINGUNA,
                Config.SOUND_ZOMBIE_NORMAL_HIT, Config.SOUND_ZOMBIE_NORMAL_DEAD, Config.SOUND_ZOMBIE_NORMAL_IDLE);
    }

    public static TipoZombie pesado() {
        return new TipoZombie("Zombie blindado", Config.ENEMY_HEAVY_SPRITE, Config.ENEMY_HEAVY_HP,
                Config.ENEMY_HEAVY_SPEED, Config.ENEMY_HEAVY_CONTACT_DAMAGE, Config.ENEMY_HEAVY_POINTS,
                Config.ENEMY_SIZE, false, false, false, Habilidad.NINGUNA,
                Config.SOUND_ZOMBIE_PESADO_HIT, Config.SOUND_ZOMBIE_PESADO_DEAD, Config.SOUND_ZOMBIE_PESADO_IDLE);
    }

    public static TipoZombie rapido() {
        return new TipoZombie("Zombie rapido", Config.ZOMBIE_FAST_SPRITE, Config.ZOMBIE_FAST_HP,
                Config.ZOMBIE_FAST_SPEED, Config.ZOMBIE_FAST_CONTACT_DAMAGE, Config.ZOMBIE_FAST_POINTS,
                Config.ENEMY_SIZE, false, false, false, Habilidad.NINGUNA,
                Config.SOUND_ZOMBIE_RAPIDO_HIT, Config.SOUND_ZOMBIE_RAPIDO_DEAD, Config.SOUND_ZOMBIE_RAPIDO_IDLE);
    }

    public static TipoZombie tanque() {
        return new TipoZombie("Zombie tanque", Config.ZOMBIE_TANK_SPRITE, Config.ZOMBIE_TANK_HP,
                Config.ZOMBIE_TANK_SPEED, Config.ZOMBIE_TANK_CONTACT_DAMAGE, Config.ZOMBIE_TANK_POINTS,
                Config.ZOMBIE_TANK_SIZE, false, false, true, Habilidad.NINGUNA,
                Config.SOUND_ZOMBIE_TANQUE_HIT, Config.SOUND_ZOMBIE_TANQUE_DEAD, Config.SOUND_ZOMBIE_TANQUE_IDLE);
    }

    // Zombie que se lanza y agarra al jugador (zafarse alternando A/D)
    public static TipoZombie agarrador() {
        return new TipoZombie("Zombie agarrador", Config.ZOMBIE_GRABBER_SPRITE, Config.ZOMBIE_GRABBER_HP,
                Config.ZOMBIE_GRABBER_SPEED, Config.ZOMBIE_GRABBER_CONTACT_DAMAGE, Config.ZOMBIE_GRABBER_POINTS,
                Config.ENEMY_SIZE, false, false, false, Habilidad.AGARRADOR,
                Config.SOUND_ZOMBIE_AGARRADOR_HIT, Config.SOUND_ZOMBIE_AGARRADOR_DEAD, Config.SOUND_ZOMBIE_AGARRADOR_IDLE);
    }

    // Zombie que dispara como el escupidor pero sin dejar charca en el suelo
    public static TipoZombie tirador() {
        return new TipoZombie("Zombie tirador", Config.ZOMBIE_SHOOTER_SPRITE, Config.ZOMBIE_SHOOTER_HP,
                Config.ZOMBIE_SHOOTER_SPEED, Config.ZOMBIE_SHOOTER_CONTACT_DAMAGE, Config.ZOMBIE_SHOOTER_POINTS,
                Config.ENEMY_SIZE, false, true, false, Habilidad.NINGUNA,
                Config.SOUND_ZOMBIE_TIRADOR_HIT, Config.SOUND_ZOMBIE_TIRADOR_DEAD, Config.SOUND_ZOMBIE_TIRADOR_IDLE);
    }

    // Zombie que se vuelve semi-transparente a intervalos (sigue recibiendo dano)
    public static TipoZombie fantasma() {
        return new TipoZombie("Zombie fantasma", Config.ZOMBIE_GHOST_SPRITE, Config.ZOMBIE_GHOST_HP,
                Config.ZOMBIE_GHOST_SPEED, Config.ZOMBIE_GHOST_CONTACT_DAMAGE, Config.ZOMBIE_GHOST_POINTS,
                Config.ENEMY_SIZE, false, false, false, Habilidad.FANTASMA,
                Config.SOUND_ZOMBIE_FANTASMA_HIT, Config.SOUND_ZOMBIE_FANTASMA_DEAD, Config.SOUND_ZOMBIE_FANTASMA_IDLE);
    }

    // ------------------------------------------------------------------
    // Generacion
    // ------------------------------------------------------------------

    // Tipos que pueden salir en las oleadas. El indice coincide con las tablas
    // Config.ZOMBIE_SPAWN_PESO y Config.ZOMBIE_SPAWN_RONDA_MIN.
    public static final int SPAWN_TIPOS = 7;

    public static TipoZombie spawn(int i) {
        switch (i) {
            case 1:
                return rapido();
            case 2:
                return pesado();
            case 3:
                return agarrador();
            case 4:
                return tirador();
            case 5:
                return tanque();
            case 6:
                return fantasma();
            default:
                return normal();
        }
    }

    // i: 0 = Bruto (embestida + onda), 1 = Escupidor (charcas), 2 = Rey (invoca + ralentiza)
    public static TipoZombie miniboss(int i) {
        switch (i % 3) {
            case 0:
                return new TipoZombie("Miniboss Bruto", Config.MINIBOSS_1_SPRITE, Config.MINIBOSS_1_HP,
                        Config.MINIBOSS_1_SPEED, Config.MINIBOSS_1_CONTACT_DAMAGE, Config.MINIBOSS_POINTS,
                        Config.MINIBOSS_SIZE, true, false, false, Habilidad.BRUTO,
                        Config.SOUND_MINIBOSS_1_HIT, Config.SOUND_MINIBOSS_1_DEAD, Config.SOUND_MINIBOSS_1_IDLE);
            case 1:
                return new TipoZombie("Miniboss Escupidor", Config.MINIBOSS_2_SPRITE, Config.MINIBOSS_2_HP,
                        Config.MINIBOSS_2_SPEED, Config.MINIBOSS_2_CONTACT_DAMAGE, Config.MINIBOSS_POINTS,
                        Config.MINIBOSS_SIZE, true, true, false, Habilidad.ESCUPIDOR,
                        Config.SOUND_MINIBOSS_2_HIT, Config.SOUND_MINIBOSS_2_DEAD, Config.SOUND_MINIBOSS_2_IDLE);
            default:
                return new TipoZombie("Miniboss Rey", Config.MINIBOSS_3_SPRITE, Config.MINIBOSS_3_HP,
                        Config.MINIBOSS_3_SPEED, Config.MINIBOSS_3_CONTACT_DAMAGE, Config.MINIBOSS_POINTS,
                        Config.MINIBOSS_SIZE, true, false, true, Habilidad.REY,
                        Config.SOUND_MINIBOSS_3_HIT, Config.SOUND_MINIBOSS_3_DEAD, Config.SOUND_MINIBOSS_3_IDLE);
        }
    }
}
