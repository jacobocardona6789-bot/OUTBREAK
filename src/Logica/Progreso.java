package Logica;

import java.util.HashSet;
import java.util.Set;

/**
 * Progreso global del jugador: puntos y habilidades desbloqueadas, ademas de
 * los bonus calculados que se aplican al jugador. Se conserva entre partidas
 * mientras el juego siga abierto.
 */
public class Progreso {

    private int puntos = 0;
    private final Set<Integer> desbloqueadas = new HashSet<>();

    // --- Armas ---
    private final Set<Integer> armasCompradas = new HashSet<>();
    private int armaActual = 0;

    public Progreso() {
        desbloqueadas.add(0);   // el Centro siempre esta desbloqueado
        armasCompradas.add(0);  // la Pistola es el arma inicial
    }

    // ------------------------------------------------------------------
    // Puntos
    // ------------------------------------------------------------------

    public int getPuntos() {
        return puntos;
    }

    public void sumarPuntos(int cantidad) {
        puntos += Math.max(0, cantidad);
    }

    public void restarPuntos(int cantidad) {
        puntos = Math.max(0, puntos - cantidad);
    }

    // ------------------------------------------------------------------
    // Habilidades
    // ------------------------------------------------------------------

    public boolean tiene(int id) {
        return desbloqueadas.contains(id);
    }

    public boolean puedeComprar(int id) {
        Habilidades.Nodo n = Habilidades.nodo(id);
        if (n == null || tiene(id) || puntos < n.costo) {
            return false;
        }
        return requisitosCumplidos(id);
    }

    // True si se cumplen los requisitos. Los nodos con varios requisitos pueden
    // pedirlos todos entre si o bastar con uno (campo alternativo).
    public boolean requisitosCumplidos(int id) {
        Habilidades.Nodo n = Habilidades.nodo(id);
        if (n == null) {
            return false;
        }
        if (n.requisitos.length == 0) {
            return true;
        }
        if (n.alternativo) {
            for (int r : n.requisitos) {
                if (tiene(r)) {
                    return true;
                }
            }
            return false;
        }
        for (int r : n.requisitos) {
            if (!tiene(r)) {
                return false;
            }
        }
        return true;
    }

    public boolean comprar(int id) {
        if (!puedeComprar(id)) {
            return false;
        }
        puntos -= Habilidades.nodo(id).costo;
        desbloqueadas.add(id);
        return true;
    }

    // ------------------------------------------------------------------
    // Armas
    // ------------------------------------------------------------------

    public boolean tieneArma(int indice) {
        return armasCompradas.contains(indice);
    }

    // Indice del arma equipada actualmente
    public int getArmaActual() {
        return armaActual;
    }

    public Arma armaActual() {
        return Arma.porIndice(armaActual);
    }

    // Equipa un arma solo si ya se ha comprado
    public void equiparArma(int indice) {
        if (tieneArma(indice)) {
            armaActual = indice;
        }
    }

    // Precio de un arma aplicando el descuento de la habilidad "Negociante"
    public int precioArma(int indice) {
        return (int) Math.round(Arma.porIndice(indice).precio * descuentoTienda());
    }

    // Compra un arma. Devuelve true si se ha comprado.
    public boolean comprarArma(int indice) {
        if (tieneArma(indice)) {
            return false;
        }
        int precio = precioArma(indice);
        if (puntos < precio) {
            return false;
        }
        puntos -= precio;
        armasCompradas.add(indice);
        return true;
    }

    // Al reiniciar la partida se pierde el armamento y se vuelve a la Pistola.
    // Los puntos y las habilidades del arbol se conservan.
    public void reiniciarArmas() {
        armasCompradas.clear();
        armasCompradas.add(0);
        armaActual = 0;
    }

    // ------------------------------------------------------------------
    // Bonus calculados (atajo -> id del nodo)
    // ------------------------------------------------------------------

    public double multiplicadorCadencia() {
        return tiene(1) ? 0.9 : 1.0;         // -10% enfriamiento de disparo
    }

    public double multiplicadorCargador() {
        return tiene(2) ? 1.25 : 1.0;
    }

    public double multiplicadorDano() {
        return tiene(3) ? 1.15 : 1.0;
    }

    public double multiplicadorRecarga() {
        return tiene(4) ? 0.8 : 1.0;
    }

    public int perforacionExtra() {
        return tiene(5) ? 1 : 0;
    }

    public int vidaExtra() {
        return tiene(6) ? 20 : 0;
    }

    public double multiplicadorDanoRecibido() {
        return tiene(7) ? 0.9 : 1.0;
    }

    public boolean regeneracion() {
        return tiene(8);
    }

    public double multiplicadorBotiquin() {
        return tiene(9) ? 1.5 : 1.0;
    }

    public boolean segundaOportunidad() {
        return tiene(10);
    }

    public double multiplicadorVelocidad() {
        return tiene(11) ? 1.08 : 1.0;
    }

    public boolean dash() {
        return tiene(12);
    }

    public double multiplicadorRecargaDash() {
        return tiene(13) ? 0.7 : 1.0;
    }

    public double reduccionFrenado() {
        return tiene(14) ? 0.5 : 1.0;
    }

    public boolean dashInvulnerable() {
        return tiene(15);
    }

    public double multiplicadorPuntos() {
        double m = 1.0;
        if (tiene(16)) {
            m *= 1.10;   // Carronero
        }
        if (tiene(18)) {
            m *= 1.20;   // Botin
        }
        return m;
    }

    public double multiplicadorBonoRonda() {
        return tiene(17) ? 1.15 : 1.0;
    }

    public double multiplicadorPuntosTardio(int ronda) {
        return (tiene(20) && ronda >= 10) ? 1.5 : 1.0;
    }

    public double descuentoTienda() {
        return tiene(19) ? 0.85 : 1.0;
    }

    public double multiplicadorVision() {
        return tiene(21) ? 1.3 : 1.0;
    }

    public int balasExtra() {
        return tiene(22) ? 1 : 0;
    }

    public int minasIniciales() {
        return tiene(23) ? 2 : 0;
    }

    public boolean companero() {
        return tiene(24);
    }

    public boolean torreta() {
        return tiene(25);
    }
}
