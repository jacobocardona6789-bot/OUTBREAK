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
    // Armas que posee el jugador (compradas en la tienda)
    private final Set<Integer> armasCompradas = new HashSet<>();
    // Las 2 ranuras que lleva encima (indice de arma, o -1 si esta vacia) y cual
    // esta en la mano
    private final int[] ranuras = {-1, -1};
    private int ranuraActiva = 0;
    // Municion por arma: balas en el cargador y balas de reserva
    private final int[] cargador = new int[Arma.cantidad()];
    private final int[] reserva = new int[Arma.cantidad()];

    public Progreso() {
        desbloqueadas.add(0);   // el Centro siempre esta desbloqueado
        armasCompradas.add(0);  // la Pistola es el arma inicial
        ranuras[0] = 0;         // empieza con la Pistola en la primera ranura
        municionDeArmaNueva(0);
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

    // ------------------------------------------------------------------
    // Ranuras de armas (el jugador lleva 2)
    // ------------------------------------------------------------------

    // Indice de la ranura activa (0 o 1)
    public int getRanuraActiva() {
        return ranuraActiva;
    }

    // Arma que ocupa la ranura indicada, o -1 si esta vacia
    public int armaEnRanura(int ranura) {
        return ranuras[ranura];
    }

    // Ranura en la que esta el arma indicada (0, 1 o -1 si no la lleva encima)
    public int ranuraDeArma(int indice) {
        for (int r = 0; r < ranuras.length; r++) {
            if (ranuras[r] == indice) {
                return r;
            }
        }
        return -1;
    }

    // Indice del arma activa (la Pistola si por lo que sea la ranura esta vacia)
    public int getArmaActual() {
        int indice = ranuras[ranuraActiva];
        return indice < 0 ? 0 : indice;
    }

    public Arma armaActual() {
        return Arma.porIndice(getArmaActual());
    }

    // Alterna entre las 2 ranuras (solo si la otra tiene un arma)
    public void alternarRanura() {
        int otra = 1 - ranuraActiva;
        if (ranuras[otra] >= 0) {
            ranuraActiva = otra;
        }
    }

    // Coloca un arma ya comprada en una ranura: si ya la lleva encima la activa;
    // si hay una ranura libre la ocupa; y si las dos estan llenas sustituye la
    // ranura activa.
    public void equiparArma(int indice) {
        if (!tieneArma(indice)) {
            return;
        }
        int yaEsta = ranuraDeArma(indice);
        if (yaEsta >= 0) {
            ranuraActiva = yaEsta;
            return;
        }
        for (int r = 0; r < ranuras.length; r++) {
            if (ranuras[r] < 0) {
                ranuras[r] = indice;
                ranuraActiva = r;
                return;
            }
        }
        ranuras[ranuraActiva] = indice;
    }

    // Precio de un arma aplicando el descuento de la habilidad "Negociante"
    public int precioArma(int indice) {
        return (int) Math.round(Arma.porIndice(indice).precio * descuentoTienda());
    }

    // Compra un arma (queda disponible; el GamePanel la coloca en una ranura).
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
        municionDeArmaNueva(indice);   // se estrena con cargador lleno y una reserva
        return true;
    }

    // ------------------------------------------------------------------
    // Municion (por arma, con reserva limitada)
    // ------------------------------------------------------------------

    // Tamano del cargador del arma indicada (con las mejoras aplicadas)
    public int magSize(int indice) {
        return Math.max(1, (int) Math.round(Config.PLAYER_MAG_SIZE
                * Arma.porIndice(indice).multCargador * multiplicadorCargador()));
    }

    public int magSize() {
        return magSize(getArmaActual());
    }

    public int getCargador() {
        return cargador[getArmaActual()];
    }

    public int getReserva() {
        return reserva[getArmaActual()];
    }

    public int getReserva(int indice) {
        return reserva[indice];
    }

    public boolean municionInfinita() {
        return Arma.porIndice(getArmaActual()).municionInfinita;
    }

    // True si el arma activa puede recargar (tiene reserva, o es infinita)
    public boolean puedeRecargar() {
        return municionInfinita() || reserva[getArmaActual()] > 0;
    }

    // Gasta una bala del cargador del arma activa
    public void consumirBala() {
        int i = getArmaActual();
        if (cargador[i] > 0) {
            cargador[i]--;
        }
    }

    // Termina una recarga: pasa balas de la reserva al cargador
    public void recargar() {
        int i = getArmaActual();
        int falta = magSize(i) - cargador[i];
        if (falta <= 0) {
            return;
        }
        if (Arma.porIndice(i).municionInfinita) {
            cargador[i] = magSize(i);
            return;
        }
        int cargar = Math.min(falta, reserva[i]);
        reserva[i] -= cargar;
        cargador[i] += cargar;
    }

    // Compra un paquete de balas para el arma activa. Devuelve false si no hace
    // falta (municion infinita o reserva ya llena).
    public boolean darPaqueteMunicion() {
        int i = getArmaActual();
        Arma arma = Arma.porIndice(i);
        if (arma.municionInfinita || reserva[i] >= arma.reservaMax) {
            return false;
        }
        reserva[i] = Math.min(arma.reservaMax, reserva[i] + arma.paqueteMunicion);
        return true;
    }

    // Reserva con la que se estrena un arma (una compra) y cargador lleno
    private void municionDeArmaNueva(int indice) {
        Arma arma = Arma.porIndice(indice);
        cargador[indice] = magSize(indice);
        reserva[indice] = arma.municionInfinita ? 0 : arma.paqueteMunicion;
    }

    // Al reiniciar la partida se pierde el armamento y se vuelve a la Pistola.
    // Los puntos y las habilidades del arbol se conservan.
    public void reiniciarArmas() {
        armasCompradas.clear();
        armasCompradas.add(0);
        ranuras[0] = 0;
        ranuras[1] = -1;
        ranuraActiva = 0;
        java.util.Arrays.fill(cargador, 0);
        java.util.Arrays.fill(reserva, 0);
        municionDeArmaNueva(0);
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
