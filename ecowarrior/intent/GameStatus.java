package intent;

/**
 * Status siklus hidup permainan aktif yang dikelola oleh {@link GameState}.
 *
 * <ul>
 *   <li>{@link #PLAYING}: simulasi berjalan normal setiap tick.</li>
 *   <li>{@link #GAME_OVER}: sesi berakhir dan loop permainan akan dihentikan.</li>
 *   <li>{@link #PAUSED}: simulasi dijeda sementara karena dialog toko sedang terbuka.</li>
 * </ul>
 */
public enum GameStatus {
    PLAYING, GAME_OVER, PAUSED
}
