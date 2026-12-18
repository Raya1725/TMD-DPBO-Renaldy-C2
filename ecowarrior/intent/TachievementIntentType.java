package intent;

/**
 * Daftar jenis aksi (intent) yang digunakan pada layar menu utama ({@code StartMenu}).
 *
 * <ul>
 *   <li>{@link #LOAD_TACHIEVEMENT}: memuat seluruh data leaderboard dari database.</li>
 *   <li>{@link #PLAY}: memvalidasi username lalu mendaftarkan pemain baru jika belum ada.</li>
 *   <li>{@link #SAVE_HASIL}: menambahkan hasil statistik akhir sesi ke catatan pemain di database.</li>
 * </ul>
 */
public enum TachievementIntentType {
    LOAD_TACHIEVEMENT, PLAY, SAVE_HASIL;
}
