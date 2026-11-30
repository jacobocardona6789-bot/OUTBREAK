package Logic;

/**
 * Utilidades geometricas simples usadas por el juego: solapamiento de
 * rectangulos, separacion minima entre dos rectangulos y recorte de valores.
 */
public final class Geometry {

    private Geometry() {
    }

    // ------------------------------------------------------------------
    // Rectangulos
    // ------------------------------------------------------------------

    // True si los rectangulos (x, y, ancho, alto) se solapan
    public static boolean overlaps(double ax, double ay, double aw, double ah,
                                   double bx, double by, double bw, double bh) {
        return ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by;
    }

    // Si "a" y "b" se solapan, devuelve el desplazamiento minimo para sacar a "a"
    // fuera de "b" (el eje que menos haya que mover). Si no se solapan, null.
    public static double[] separate(double ax, double ay, double aw, double ah,
                                   double bx, double by, double bw, double bh) {
        if (!overlaps(ax, ay, aw, ah, bx, by, bw, bh)) {
            return null;
        }
        double toRight = (bx + bw) - ax;      // empujar "a" hacia la derecha
        double toLeft = (ax + aw) - bx;    // empujar "a" hacia la izquierda
        double towardsDown = (by + bh) - ay;      // empujar "a" hacia abajo
        double towardsUp = (ay + ah) - by;     // empujar "a" hacia arriba

        double dx = toRight < toLeft ? toRight : -toLeft;
        double dy = towardsDown < towardsUp ? towardsDown : -towardsUp;

        // Se anade 1 px para que quede claramente fuera (el jugador se dibuja
        // con la posicion redondeada y si no podria quedar medio pixel dentro).
        if (Math.abs(dx) <= Math.abs(dy)) {
            return new double[]{dx + Math.signum(dx), 0};
        }
        return new double[]{0, dy + Math.signum(dy)};
    }

    // ------------------------------------------------------------------
    // Utilidades
    // ------------------------------------------------------------------

    // Recorta v al rango [min, max]
    public static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
