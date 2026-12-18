package intent;

/**
 * Objek transfer data (DTO) tak dapat diubah yang merepresentasikan satu baris skor
 * pada tabel leaderboard di layar menu utama.
 *
 * <p>Digunakan untuk memisahkan lapisan tampilan ({@code StartMenu}) dari kelas model
 * database ({@code model.Tachievement}).
 */
public class TachievementRow {
    private final String username;
    private final int destroyer;
    private final int fire;
    private final int achievement;

    /**
     * Membuat satu baris data leaderboard dengan statistik pemain yang tidak dapat diubah.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param username    nama pemain
     * @param destroyer   total destroyer yang pernah dikalahkan pemain
     * @param fire        total api yang pernah dipadamkan pemain
     * @param achievement total akumulasi poin achievement pemain
     */
    public TachievementRow(String username, int destroyer, int fire, int achievement) {
        this.username = username;
        this.destroyer = destroyer;
        this.fire = fire;
        this.achievement = achievement;
    }

    /**
     * Mengambil nama pemain pada baris leaderboard ini.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return nama pemain
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * Mengambil jumlah destroyer yang dikalahkan pemain.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah destroyer
     */
    public int getDestroyer() {
        return this.destroyer;
    }

    /**
     * Mengambil jumlah api yang dipadamkan pemain.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah api
     */
    public int getFire() {
        return this.fire;
    }

    /**
     * Mengambil total poin achievement pemain.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return total poin achievement
     */
    public int getAchievement() {
        return this.achievement;
    }
}
