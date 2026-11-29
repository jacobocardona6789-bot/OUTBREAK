package Logica;

import java.util.ArrayList;
import java.util.List;

/**
 * Definicion del arbol de habilidades: nodos, costos, requisitos y posicion en
 * el diagrama. Los datos reproducen el diseno del Excel del proyecto.
 *
 * <p>Estructura: un Centro y 5 ramas (Ataque, Defensa, Movilidad, Economia y
 * Utilidad), cada una con 5 nodos: nivel 1, nivel 2, dos opciones de nivel 3
 * (3a y 3b) y un nodo Especial.</p>
 */
public final class Habilidades {

    // ------------------------------------------------------------------
    // Datos del arbol
    // ------------------------------------------------------------------

    public enum Rama { CENTRO, ATAQUE, DEFENSA, MOVILIDAD, ECONOMIA, UTILIDAD }

    /** Un nodo del arbol. */
    public static final class Nodo {
        public final int id;
        public final Rama rama;
        public final String nivel;
        public final String nombre;
        public final String efecto;
        public final int costo;
        public final int[] requisitos;
        public final boolean alternativo;   // true = basta con UNO de los requisitos
        public final String icono;
        public final double x;   // posicion normalizada en el diagrama
        public final double y;

        Nodo(int id, Rama rama, String nivel, String nombre, String efecto, int costo,
             int[] requisitos, boolean alternativo, double x, double y) {
            this.id = id;
            this.rama = rama;
            this.nivel = nivel;
            this.nombre = nombre;
            this.efecto = efecto;
            this.costo = costo;
            this.requisitos = requisitos;
            this.alternativo = alternativo;
            this.icono = "/Assets/Habilidades/icon_" + id + ".png";
            this.x = x;
            this.y = y;
        }
    }

    private static final List<Nodo> NODOS = new ArrayList<>();
    private static final Nodo[] POR_ID = new Nodo[26];

    // ------------------------------------------------------------------
    // Definicion de nodos
    // ------------------------------------------------------------------

    static {
        agregar(0, Rama.CENTRO, "-", "Centro", "Punto de partida del arbol.", 0, new int[]{}, false, 0, 0);

        // Rama Ataque (arriba)
        agregarRama(Rama.ATAQUE, 1, -90,
                new String[]{"Gatillo agil", "Municion extra", "Balas perforantes", "Recarga veloz", "Perforacion total"},
                new String[]{"+10% cadencia de disparo", "+25% capacidad del cargador",
                        "+15% de dano por bala", "Recargar tarda 20% menos",
                        "Las balas atraviesan un zombie extra"});

        // Rama Defensa (arriba-derecha)
        agregarRama(Rama.DEFENSA, 6, -18,
                new String[]{"Piel dura", "Chaleco", "Regeneracion", "Botiquin mejorado", "Segunda oportunidad"},
                new String[]{"+20 de vida maxima", "Recibes 10% menos de dano",
                        "Recuperas vida por segundo fuera de combate",
                        "Los botiquines de la tienda curan 50% mas",
                        "Revives una vez por partida con 30% de vida"});

        // Rama Movilidad (abajo-derecha)
        agregarRama(Rama.MOVILIDAD, 11, 54,
                new String[]{"Zapatillas", "Esquiva", "Dash recargado", "Pies ligeros", "Fantasma"},
                new String[]{"+8% de velocidad al caminar", "Desbloquea un dash corto (SHIFT)",
                        "El dash se recarga 30% mas rapido",
                        "Los zombies lentos te frenan 50% menos",
                        "Eres invulnerable durante el dash"});

        // Rama Economia (abajo-izquierda)
        agregarRama(Rama.ECONOMIA, 16, 126,
                new String[]{"Carronero", "Bono de ronda", "Botin", "Negociante", "Superviviente nato"},
                new String[]{"+10% de puntos por zombie", "+15% de puntos al terminar cada ronda",
                        "Los zombies sueltan 20% mas puntos", "Las tiendas cuestan 15% menos",
                        "x1.5 de puntos desde la ronda 10"});

        // Rama Utilidad (arriba-izquierda)
        agregarRama(Rama.UTILIDAD, 21, 198,
                new String[]{"Linterna", "Mochila", "Minas", "Companero", "Torreta"},
                new String[]{"+30% de radio de vision", "+1 espacio de arma (disparas una bala extra)",
                        "Empiezas cada partida con 2 minas (tecla F)",
                        "Un perro te acompana y ataca a los zombies",
                        "Colocas una torreta cada 3 rondas"});
    }

    // ------------------------------------------------------------------
    // Construccion
    // ------------------------------------------------------------------

    // Agrega una rama completa: niveles 1, 2, 3a, 3b y Especial
    private static void agregarRama(Rama rama, int idBase, double angulo,
                                    String[] nombres, String[] efectos) {
        double rad = Math.toRadians(angulo);
        double dx = Math.cos(rad);
        double dy = Math.sin(rad);
        double px = Math.cos(rad + Math.PI / 2);   // perpendicular
        double py = Math.sin(rad + Math.PI / 2);

        agregar(idBase, rama, "1", nombres[0], efectos[0], 50, new int[]{0}, false, dx, dy);
        agregar(idBase + 1, rama, "2", nombres[1], efectos[1], 100, new int[]{idBase}, false, dx * 2, dy * 2);
        agregar(idBase + 2, rama, "3a", nombres[2], efectos[2], 200, new int[]{idBase + 1}, false,
                dx * 3 + px * 0.55, dy * 3 + py * 0.55);
        agregar(idBase + 3, rama, "3b", nombres[3], efectos[3], 200, new int[]{idBase + 1}, false,
                dx * 3 - px * 0.55, dy * 3 - py * 0.55);
        // El nodo Especial pide 3a O 3b (basta con uno de los dos)
        agregar(idBase + 4, rama, "Especial", nombres[4], efectos[4], 500,
                new int[]{idBase + 2, idBase + 3}, true, dx * 4, dy * 4);
    }

    private static void agregar(int id, Rama rama, String nivel, String nombre, String efecto,
                                int costo, int[] requisitos, boolean alternativo, double x, double y) {
        Nodo n = new Nodo(id, rama, nivel, nombre, efecto, costo, requisitos, alternativo, x, y);
        NODOS.add(n);
        POR_ID[id] = n;
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    public static List<Nodo> nodos() {
        return NODOS;
    }

    public static Nodo nodo(int id) {
        return POR_ID[id];
    }
}
