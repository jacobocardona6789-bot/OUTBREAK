package Logica;

/**
 * Resultado final de una partida: nombre del jugador, puntaje y tiempo jugado,
 * ademas de si esa partida batió el record de puntaje y/o el de tiempo.
 *
 * <p>Es una copia inmutable: el {@link Puntaje} de la partida se detiene al
 * morir y este objeto conserva sus valores para mostrarlos en la pantalla de
 * fin de partida.</p>
 */
public class ResultadoPartida {

    private final String nombre;
    private final int puntaje;
    private final int segundos;
    private final boolean nuevoRecordPuntaje;
    private final boolean nuevoRecordTiempo;

    // ------------------------------------------------------------------
    // Datos de la partida
    // ------------------------------------------------------------------

    public ResultadoPartida(String nombre, int puntaje, int segundos,
                            boolean nuevoRecordPuntaje, boolean nuevoRecordTiempo) {
        this.nombre = nombre == null ? "" : nombre;
        this.puntaje = Math.max(0, puntaje);
        this.segundos = Math.max(0, segundos);
        this.nuevoRecordPuntaje = nuevoRecordPuntaje;
        this.nuevoRecordTiempo = nuevoRecordTiempo;
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    public String getNombre() {
        return nombre;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public int getSegundos() {
        return segundos;
    }

    public boolean isNuevoRecordPuntaje() {
        return nuevoRecordPuntaje;
    }

    public boolean isNuevoRecordTiempo() {
        return nuevoRecordTiempo;
    }

    // Tiempo jugado en formato mm:ss (o h:mm:ss)
    public String getTiempoFormateado() {
        return Puntaje.formatear(segundos);
    }
}