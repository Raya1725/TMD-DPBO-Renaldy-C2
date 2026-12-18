package model;

/**
 * Status kondisi siklus hidup satu petak lahan ({@link Field}) di dalam arena permainan.
 *
 * <ul>
 *   <li>{@link #HEALTHY}: lahan normal, dapat dibakar destroyer atau diberi pelindung.</li>
 *   <li>{@link #BURNING}: lahan sedang terbakar, api dapat menyebar ke petak tetangga atau dipadamkan warrior.</li>
 *   <li>{@link #BURNT}: lahan hangus, tidak lagi dapat dibakar kecuali ditanami kembali dengan bibit.</li>
 * </ul>
 */
public enum FieldState {
    HEALTHY, BURNING, BURNT
}
