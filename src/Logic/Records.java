package Logic;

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
    public static final class Entry {

        private final String name;
        private final int value;

        public Entry(String name, int value) {
            this.name = name == null ? "" : name.trim();
            this.value = Math.max(0, value);
        }

        public String getName() {
            return name;
        }

        public int getValue() {
            return value;
        }
    }

    private final File file;

    // Historial completo (una entrada por partida jugada), de mejor a peor.
    private final List<Entry> scores = new ArrayList<>();
    private final List<Entry> times = new ArrayList<>();

    // Usa el archivo indicado por Config
    public Records() {
        this(new File(Config.RECORDS_PATH));
    }

    // Permite indicar otro archivo (por ejemplo, en las pruebas)
    public Records(File file) {
        this.file = file;
        load();
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    // Historial completo de puntajes, de mayor a menor
    public List<Entry> getScores() {
        return Collections.unmodifiableList(new ArrayList<>(scores));
    }

    // Historial completo de tiempos, de mayor a menor (mas tiempo = mejor)
    public List<Entry> getTimes() {
        return Collections.unmodifiableList(new ArrayList<>(times));
    }

    // Las mejores Config.RECORDS_TOP entradas: lo que se muestra en el ranking
    public List<Entry> getBestScores() {
        return trim(scores);
    }

    public List<Entry> getBestTimes() {
        return trim(times);
    }

    // Conveniencia: la mejor entrada (para el HUD y el resumen del menu)
    public int getBestScore() {
        return scores.isEmpty() ? 0 : scores.get(0).getValue();
    }

    public String getScoreName() {
        return scores.isEmpty() ? "" : scores.get(0).getName();
    }

    public int getBestTimeSec() {
        return times.isEmpty() ? 0 : times.get(0).getValue();
    }

    public String getTimeName() {
        return times.isEmpty() ? "" : times.get(0).getName();
    }

    // Hay algo que mostrar en la pantalla de records
    public boolean hasRecords() {
        return !scores.isEmpty() || !times.isEmpty();
    }

    // ------------------------------------------------------------------
    // Registro
    // ------------------------------------------------------------------

    // Guarda el puntaje de una partida (se conservan todas en el archivo).
    // Devuelve true si esa partida entra en el ranking (top Config.RECORDS_TOP).
    public boolean registerScore(String name, int score) {
        Entry e = new Entry(name, score);
        scores.add(e);
        sortDesc(scores);
        save();
        return scores.indexOf(e) < Config.RECORDS_TOP;
    }

    // Guarda el tiempo de una partida (se conservan todos). Devuelve true si
    // entra en el ranking de tiempos.
    public boolean registerTime(String name, int seconds) {
        Entry e = new Entry(name, seconds);
        times.add(e);
        sortDesc(times);
        save();
        return times.indexOf(e) < Config.RECORDS_TOP;
    }

    // ------------------------------------------------------------------
    // Persistencia
    // ------------------------------------------------------------------

    // Lee el historial del archivo (si existe)
    public void load() {
        scores.clear();
        times.clear();
        if (file == null || !file.isFile()) {
            return;
        }

        // Valores del formato antiguo (un solo record), por si hay que migrarlos
        int oldScore = 0;
        String oldScoreName = "";
        int oldTime = 0;
        String oldTimeName = "";
        boolean formatNew = false;

        try (BufferedReader r = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = r.readLine()) != null) {
                int eq = line.indexOf('=');
                if (eq < 0) {
                    continue;
                }
                String clave = line.substring(0, eq).trim();
                String value = line.substring(eq + 1).trim();
                switch (clave) {
                    case "recordPuntaje" -> {
                        Entry e = parseEntry(value);
                        if (e != null) {
                            scores.add(e);
                            formatNew = true;
                        }
                    }
                    case "recordTiempo" -> {
                        Entry e = parseEntry(value);
                        if (e != null) {
                            times.add(e);
                            formatNew = true;
                        }
                    }
                    case "mejorPuntaje" -> oldScore = parseInt(value, 0);
                    case "nombrePuntaje" -> oldScoreName = value;
                    case "mejorTiempoSeg" -> oldTime = parseInt(value, 0);
                    case "nombreTiempo" -> oldTimeName = value;
                    default -> {
                    }
                }
            }
        } catch (Exception e) {
            // Archivo ilegible: se conserva lo que se haya podido leer
        }

        // Migracion: si el archivo era del formato antiguo, esa marca pasa a ser
        // la primera entrada del historial.
        if (!formatNew) {
            if (oldScore > 0) {
                scores.add(new Entry(oldScoreName, oldScore));
            }
            if (oldTime > 0) {
                times.add(new Entry(oldTimeName, oldTime));
            }
        }

        sortDesc(scores);
        sortDesc(times);
    }

    // Escribe el historial completo en el archivo
    public void save() {
        if (file == null) {
            return;
        }
        try (PrintWriter w = new PrintWriter(new FileWriter(file))) {
            for (Entry e : scores) {
                w.println("recordPuntaje=" + e.getValue() + "|" + e.getName());
            }
            for (Entry e : times) {
                w.println("recordTiempo=" + e.getValue() + "|" + e.getName());
            }
        } catch (Exception e) {
            // Sin permiso de escritura: se ignora
        }
    }

    // ------------------------------------------------------------------
    // Ayudas
    // ------------------------------------------------------------------

    // Ordena de mayor a menor (mejor primero) con insertion sort recursivo.
    // Caso base: una lista de 0 o 1 elementos ya esta ordenada.
    // Caso recursivo: se ordenan los primeros n-1 y se inserta el ultimo en su
    // sitio desplazando los valores menores una posicion a la derecha.
    private static void sortDesc(List<Entry> list) {
        sortDesc(list, list.size());
    }

    private static void sortDesc(List<Entry> list, int n) {
        if (n <= 1) {
            return;   // caso base
        }

        sortDesc(list, n - 1);   // caso recursivo: ordena el resto

        Entry last = list.get(n - 1);
        int j = n - 2;
        while (j >= 0 && list.get(j).getValue() < last.getValue()) {
            list.set(j + 1, list.get(j));
            j--;
        }
        list.set(j + 1, last);
    }

    // Devuelve las primeras Config.RECORDS_TOP entradas de una lista
    private static List<Entry> trim(List<Entry> list) {
        int n = Math.min(Config.RECORDS_TOP, list.size());
        return Collections.unmodifiableList(new ArrayList<>(list.subList(0, n)));
    }

    // Convierte "valor|nombre" en una entrada (sin nombre si no hay '|')
    private static Entry parseEntry(String value) {
        int bar = value.indexOf('|');
        if (bar < 0) {
            return new Entry("", parseInt(value, 0));
        }
        int v = parseInt(value.substring(0, bar).trim(), 0);
        String name = value.substring(bar + 1);
        return new Entry(name, v);
    }

    private static int parseInt(String s, int def) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
