package Logic;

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
public final class Skills {

    // ------------------------------------------------------------------
    // Datos del arbol
    // ------------------------------------------------------------------

    public enum Branch { CENTER, ATTACK, DEFENSE, MOBILITY, ECONOMY, UTILITY }

    /** Un nodo del arbol. */
    public static final class Node {
        public final int id;
        public final Branch branch;
        public final String level;
        public final String name;
        public final String effect;
        public final int cost;
        public final int[] requirements;
        public final boolean alternate;   // true = basta con UNO de los requisitos
        public final String icon;
        public final double x;   // posicion normalizada en el diagrama
        public final double y;

        Node(int id, Branch branch, String level, String name, String effect, int cost,
             int[] requirements, boolean alternate, double x, double y) {
            this.id = id;
            this.branch = branch;
            this.level = level;
            this.name = name;
            this.effect = effect;
            this.cost = cost;
            this.requirements = requirements;
            this.alternate = alternate;
            this.icon = "/Assets/Skills/icon_" + id + ".png";
            this.x = x;
            this.y = y;
        }
    }

    private static final List<Node> NODES = new ArrayList<>();
    private static final Node[] BY_ID = new Node[26];

    // ------------------------------------------------------------------
    // Definicion de nodos
    // ------------------------------------------------------------------

    static {
        add(0, Branch.CENTER, "-", "Centro", "Punto de partida del arbol.", 0, new int[]{}, false, 0, 0);

        // Rama Ataque (arriba)
        addBranch(Branch.ATTACK, 1, -90,
                new String[]{"Gatillo agil", "Municion extra", "Balas perforantes", "Recarga veloz", "Perforacion total"},
                new String[]{"+10% cadencia de disparo", "+25% capacidad del cargador",
                        "+15% de dano por bala", "Recargar tarda 20% menos",
                        "Las balas atraviesan un zombie extra"});

        // Rama Defensa (arriba-derecha)
        addBranch(Branch.DEFENSE, 6, -18,
                new String[]{"Piel dura", "Chaleco", "Regeneracion", "Botiquin mejorado", "Segunda oportunidad"},
                new String[]{"+20 de vida maxima", "Recibes 10% menos de dano",
                        "Recuperas vida por segundo fuera de combate",
                        "Los botiquines de la tienda curan 50% mas",
                        "Revives una vez por partida con 30% de vida"});

        // Rama Movilidad (abajo-derecha)
        addBranch(Branch.MOBILITY, 11, 54,
                new String[]{"Zapatillas", "Esquiva", "Dash recargado", "Pies ligeros", "Fantasma"},
                new String[]{"+8% de velocidad al caminar", "Desbloquea un dash corto (SHIFT)",
                        "El dash se recarga 30% mas rapido",
                        "Los zombies lentos te frenan 50% menos",
                        "Eres invulnerable durante el dash"});

        // Rama Economia (abajo-izquierda)
        addBranch(Branch.ECONOMY, 16, 126,
                new String[]{"Carronero", "Bono de ronda", "Botin", "Negociante", "Superviviente nato"},
                new String[]{"+10% de puntos por zombie", "+15% de puntos al terminar cada ronda",
                        "Los zombies sueltan 20% mas puntos", "Las tiendas cuestan 15% menos",
                        "x1.5 de puntos desde la ronda 10"});

        // Rama Utilidad (arriba-izquierda)
        addBranch(Branch.UTILITY, 21, 198,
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
    private static void addBranch(Branch branch, int idBase, double angle,
                                    String[] names, String[] effects) {
        double rad = Math.toRadians(angle);
        double dx = Math.cos(rad);
        double dy = Math.sin(rad);
        double px = Math.cos(rad + Math.PI / 2);   // perpendicular
        double py = Math.sin(rad + Math.PI / 2);

        add(idBase, branch, "1", names[0], effects[0], 50, new int[]{0}, false, dx, dy);
        add(idBase + 1, branch, "2", names[1], effects[1], 100, new int[]{idBase}, false, dx * 2, dy * 2);
        add(idBase + 2, branch, "3a", names[2], effects[2], 200, new int[]{idBase + 1}, false,
                dx * 3 + px * 0.55, dy * 3 + py * 0.55);
        add(idBase + 3, branch, "3b", names[3], effects[3], 200, new int[]{idBase + 1}, false,
                dx * 3 - px * 0.55, dy * 3 - py * 0.55);
        // El nodo Especial pide 3a O 3b (basta con uno de los dos)
        add(idBase + 4, branch, "Especial", names[4], effects[4], 500,
                new int[]{idBase + 2, idBase + 3}, true, dx * 4, dy * 4);
    }

    private static void add(int id, Branch branch, String level, String name, String effect,
                                int cost, int[] requirements, boolean alternate, double x, double y) {
        Node n = new Node(id, branch, level, name, effect, cost, requirements, alternate, x, y);
        NODES.add(n);
        BY_ID[id] = n;
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    public static List<Node> nodes() {
        return NODES;
    }

    public static Node node(int id) {
        return BY_ID[id];
    }
}
