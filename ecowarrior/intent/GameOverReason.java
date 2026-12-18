package intent;

/**
 * Alasan berakhirnya satu sesi permainan EcoWarrior.
 *
 * <ul>
 *   <li>{@link #STOPPED}: pemain menutup atau menghentikan sesi sebelum hutan hangus seluruhnya.</li>
 *   <li>{@link #FOREST_BURNT}: seluruh petak hutan telah hangus terbakar (atau dipicu lewat dev mode).</li>
 * </ul>
 */
public enum GameOverReason {
    STOPPED, FOREST_BURNT
}
