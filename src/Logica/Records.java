package Logica;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Records del juego: historial completo de puntajes y de tiempos, cada uno con
 * el nombre del jugador que lo logro.
 *
 * <p>Se guardan TODAS las partidas jugadas en un archivo de texto sencillo (ver
 * {@link Config#RECORDS_PATH}) para conservarlas entre sesiones, pero en pantalla
 * solo se muestran las mejores {@link Config#RECORDS_TOP} (el ranking). Si el
 * archivo no existe, esta corrupto o no hay permiso, se empieza sin records sin
 * fallar.</p>
 *
 * <p>El formato antiguo (un unico {@code mejorPuntaje}/{@code mejorTiempoSeg}) se
 * migra solo: esa marca pasa a ser la primera entrada del historial.</p>
 */
public class Records {

    /** Una entrada del historial: nombre del jugador y su valor (puntaje o segundos). */
    public static final class Entrada {

        private final String nombre;
        private final int valor;

        public Entrada(String nombre, int valor) {
            this.nombre = nombre == null ? "" : nombre.trim();
            this.valor = Math.max(0, valor);
        }

        public String getNombre() {
            return nombre;
        }

        public int getValor() {
            return valor;
        }
    }

    private final File archivo;

    // Historial completo (una entrada por partida jugada), de mejor a peor.
    private final List<Entrada> puntajes = new ArrayList<>();
    private final List<Entrada> tiempos = new ArrayList<>();

    // Usa el archivo indicado por Config
    public Records() {
        this(new File(Config.RECORDS_PATH));
    }

    // Permite indicar otro archivo (por ejemplo, en las pruebas)
    public Records(File archivo) {
        this.archivo = archivo;
        cargar();
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    // Historial completo de puntajes, de mayor a menor
    public List<Entrada> getPuntajes() {
        return Collections.unmodifiableList(new ArrayList<>(puntajes));
    }

    // Historial completo de tiempos, de mayor a menor (mas tiempo = mejor)
    public List<Entrada> getTiempos() {
        return Collections.unmodifiableList(new ArrayList<>(tiempos));
    }

    // Las mejores Config.RECORDS_TOP entradas: lo que se muestra en el ranking
    public List<Entrada> getMejoresPuntajes() {
        return recortar(puntajes);
    }

    public List<Entrada> getMejoresTiempos() {
        return recortar(tiempos);
    }

    // Conveniencia: la mejor entrada (para el HUD y el resumen del menu)
    public int getMejorPuntaje() {
        return puntajes.isEmpty() ? 0 : puntajes.get(0).getValor();
    }

    public String getNombrePuntaje() {
        return puntajes.isEmpty() ? "" : puntajes.get(0).getNombre();
    }

    public int getMejorTiempoSeg() {
        return tiempos.isEmpty() ? 0 : tiempos.get(0).getValor();
    }

    public String getNombreTiempo() {
        return tiempos.isEmpty() ? "" : tiempos.get(0).getNombre();
    }

    // Hay algo que mostrar en la pantalla de records
    public boolean hayRecords() {
        return !puntajes.isEmpty() || !tiempos.isEmpty();
    }

    // ------------------------------------------------------------------
    // Registro
    // ------------------------------------------------------------------

    // Guarda el puntaje de una partida (se conservan todas en el archivo).
    // Devuelve true si esa partida entra en el ranking (top Config.RECORDS_TOP).
    public boolean registrarPuntaje(String nombre, int puntaje) {
        Entrada e = new Entrada(nombre, puntaje);
        puntajes.add(e);
        ordenarDesc(puntajes);
        guardar();
        return puntajes.indexOf(e) < Config.RECORDS_TOP;
    }

    // Guarda el tiempo de una partida (se conservan todos). Devuelve true si
    // entra en el ranking de tiempos.
    public boolean registrarTiempo(String nombre, int segundos) {
        Entrada e = new Entrada(nombre, segundos);
        tiempos.add(e);
        ordenarDesc(tiempos);
        guardar();
        return tiempos.indexOf(e) < Config.RECORDS_TOP;
    }

    // ------------------------------------------------------------------
    // Persistencia
    // ------------------------------------------------------------------

    // Lee el historial del archivo (si existe)
    public void cargar() {
        puntajes.clear();
        tiempos.clear();
        if (archivo == null || !archivo.isFile()) {
            return;
        }

        // Valores del formato antiguo (un solo record), por si hay que migrarlos
        int viejoPuntaje = 0;
        String viejoNombrePuntaje = "";
        int viejoTiempo = 0;
        String viejoNombreTiempo = "";
        boolean formatoNuevo = false;

        try (BufferedReader r = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = r.readLine()) != null) {
                int eq = linea.indexOf('=');
                if (eq < 0) {
                    continue;
                }
                String clave = linea.substring(0, eq).trim();
                String valor = linea.substring(eq + 1).trim();
                switch (clave) {
                    case "recordPuntaje" -> {
                        Entrada e = parsearEntrada(valor);
                        if (e != null) {
                            puntajes.add(e);
                            formatoNuevo = true;
                        }
                    }
                    case "recordTiempo" -> {
                        Entrada e = parsearEntrada(valor);
                        if (e != null) {
                            tiempos.add(e);
                            formatoNuevo = true;
                        }
                    }
                    case "mejorPuntaje" -> viejoPuntaje = parseInt(valor, 0);
                    case "nombrePuntaje" -> viejoNombrePuntaje = valor;
                    case "mejorTiempoSeg" -> viejoTiempo = parseInt(valor, 0);
                    case "nombreTiempo" -> viejoNombreTiempo = valor;
                    default -> {
                    }
                }
            }
        } catch (Exception e) {
            // Archivo ilegible: se conserva lo que se haya podido leer
        }

        // Migracion: si el archivo era del formato antiguo, esa marca pasa a ser
        // la primera entrada del historial.
        if (!formatoNuevo) {
            if (viejoPuntaje > 0) {
                puntajes.add(new Entrada(viejoNombrePuntaje, viejoPuntaje));
            }
            if (viejoTiempo > 0) {
                tiempos.add(new Entrada(viejoNombreTiempo, viejoTiempo));
            }
        }

        ordenarDesc(puntajes);
        ordenarDesc(tiempos);
    }

    // Escribe el historial completo en el archivo
    public void guardar() {
        if (archivo == null) {
            return;
        }
        try (PrintWriter w = new PrintWriter(new FileWriter(archivo))) {
            for (Entrada e : puntajes) {
                w.println("recordPuntaje=" + e.getValor() + "|" + e.getNombre());
            }
            for (Entrada e : tiempos) {
                w.println("recordTiempo=" + e.getValor() + "|" + e.getNombre());
            }
        } catch (Exception e) {
            // Sin permiso de escritura: se ignora
        }
    }

    // ------------------------------------------------------------------
    // Ayudas
    // ------------------------------------------------------------------

    // Ordena de mayor a menor (mejor primero)
    private static void ordenarDesc(List<Entrada> lista) {
        lista.sort((a, b) -> Integer.compare(b.getValor(), a.getValor()));
    }

    // Devuelve las primeras Config.RECORDS_TOP entradas de una lista
    private static List<Entrada> recortar(List<Entrada> lista) {
        int n = Math.min(Config.RECORDS_TOP, lista.size());
        return Collections.unmodifiableList(new ArrayList<>(lista.subList(0, n)));
    }

    // Convierte "valor|nombre" en una entrada (sin nombre si no hay '|')
    private static Entrada parsearEntrada(String valor) {
        int barra = valor.indexOf('|');
        if (barra < 0) {
            return new Entrada("", parseInt(valor, 0));
        }
        int v = parseInt(valor.substring(0, barra).trim(), 0);
        String nombre = valor.substring(barra + 1);
        return new Entrada(nombre, v);
    }

    private static int parseInt(String s, int def) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
