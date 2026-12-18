package intent;

/**
 * Objek pesan (intent) untuk alur data menu utama dan leaderboard pada {@link TachievementReducer}.
 *
 * <p>Menyediakan beberapa konstruktor overload agar setiap jenis aksi hanya perlu mengisi
 * parameter yang relevan.
 */
public class TachievementIntent {
    private TachievementIntentType type;
    private String username;
    private int destroyer;
    private int fire;
    private int achievement;

    /**
     * Membuat intent kosong tanpa tipe maupun data tambahan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     */
    public TachievementIntent() {

    }

    /**
     * Membuat intent hanya dengan tipe aksi (misalnya {@link TachievementIntentType#LOAD_TACHIEVEMENT}).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param type jenis intent menu
     */
    public TachievementIntent(TachievementIntentType type) {
        this.type = type;
    }

    /**
     * Membuat intent dengan tipe aksi dan nama pemain (misalnya untuk aksi {@link TachievementIntentType#PLAY}).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param type     jenis intent menu
     * @param username nama pemain yang dimasukkan pengguna
     */
    public TachievementIntent(TachievementIntentType type, String username) {
        this.type = type;
        this.username = username;
    }

    /**
     * Membuat intent penyimpanan hasil tanpa nilai achievement eksplisit.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param type      jenis intent menu
     * @param username  nama pemain
     * @param destroyer jumlah destroyer yang dikalahkan pada sesi terakhir
     * @param fire      jumlah api yang dipadamkan pada sesi terakhir
     */
    public TachievementIntent(TachievementIntentType type, String username, int destroyer, int fire) {
        this.type = type;
        this.username = username;
        this.destroyer = destroyer;
        this.fire = fire;
    }

    /**
     * Membuat intent penyimpanan hasil lengkap beserta tambahan poin achievement sesi terakhir.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param type        jenis intent menu
     * @param username    nama pemain
     * @param destroyer   jumlah destroyer yang dikalahkan pada sesi terakhir
     * @param fire        jumlah api yang dipadamkan pada sesi terakhir
     * @param achievement sisa poin achievement yang diperoleh pada sesi terakhir
     */
    public TachievementIntent(TachievementIntentType type, String username, int destroyer, int fire, int achievement) {
        this.type = type;
        this.username = username;
        this.destroyer = destroyer;
        this.fire = fire;
        this.achievement = achievement;
    }

    /**
     * Mengambil jenis aksi menu.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jenis {@link TachievementIntentType}
     */
    public TachievementIntentType getType() {
        return this.type;
    }

    /**
     * Mengambil nama pemain pada payload intent.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return nama pemain
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * Mengambil jumlah destroyer yang dikalahkan pada payload intent.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah destroyer
     */
    public int getDestroyer() {
        return this.destroyer;
    }

    /**
     * Mengambil jumlah api yang dipadamkan pada payload intent.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah api
     */
    public int getFire() {
        return this.fire;
    }

    /**
     * Mengambil nilai poin achievement pada payload intent.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return poin achievement
     */
    public int getAchievement() {
        return this.achievement;
    }
}
