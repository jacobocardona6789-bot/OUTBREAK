package Logic;

/**
 * Resultado final de una partida: nombre del jugador, puntaje y tiempo jugado,
 * ademas de si esa partida batió el record de puntaje y/o el de tiempo.
 *
 * <p>Es una copia inmutable: el {@link Score} de la partida se detiene al
 * morir y este objeto conserva sus valores para mostrarlos en la pantalla de
 * fin de partida.</p>
 */
public class GameResult {

    private final String name;
    private final int score;
    private final int seconds;
    private final boolean newScoreRecord;
    private final boolean newTimeRecord;

    // ------------------------------------------------------------------
    // Datos de la partida
    // ------------------------------------------------------------------

    public GameResult(String name, int score, int seconds,
                            boolean newScoreRecord, boolean newTimeRecord) {
        this.name = name == null ? "" : name;
        this.score = Math.max(0, score);
        this.seconds = Math.max(0, seconds);
        this.newScoreRecord = newScoreRecord;
        this.newTimeRecord = newTimeRecord;
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    public int getSeconds() {
        return seconds;
    }

    public boolean isNewScoreRecord() {
        return newScoreRecord;
    }

    public boolean isNewTimeRecord() {
        return newTimeRecord;
    }

    // Tiempo jugado en formato mm:ss (o h:mm:ss)
    public String getFormattedTime() {
        return Score.format(seconds);
    }
}