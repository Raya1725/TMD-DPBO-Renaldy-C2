package model;

/**
 * Model representasi satu baris data skor pemain pada tabel {@code tachievement}.
 *
 * <p>Menyimpan nama pemain beserta statistik destroyer yang dikalahkan, api yang dipadamkan,
 * dan total poin achievement.
 */
public class Tachievement {
    // Bobot penilaian: mengalahkan destroyer bernilai dua kali lebih tinggi daripada memadamkan api.
    private static final int BOBOT_DESTROYER = 2;
    private static final int BOBOT_FIRE = 1;

    private String username;
    private int destroyer;
    private int fire;
    private int achievement;

    /**
     * Membuat instance {@link Tachievement} kosong dengan nilai default.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     */
    public Tachievement() {

    }

    /**
     * Membuat instance {@link Tachievement} lengkap dengan seluruh nilai statistik pemain.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param username    nama pemain
     * @param destroyer   jumlah destroyer yang berhasil dikalahkan
     * @param fire        jumlah api yang berhasil dipadamkan
     * @param achievement total poin achievement pemain
     */
    public Tachievement(String username, int destroyer, int fire, int achievement) {
        this.username = username;
        this.destroyer = destroyer;
        this.fire = fire;
        this.achievement = achievement;
    }

    /**
     * Mengubah nama pemain.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param username nama pemain baru
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Mengubah jumlah destroyer yang dikalahkan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param destroyer jumlah destroyer baru
     */
    public void setDestroyer(int destroyer) {
        this.destroyer = destroyer;
    }

    /**
     * Mengubah jumlah api yang dipadamkan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param fire jumlah api baru
     */
    public void setFire(int fire) {
        this.fire = fire;
    }

    /**
     * Mengubah total poin achievement pemain.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param achievement total poin achievement baru
     */
    public void setAchievement(int achievement) {
        this.achievement = achievement;
    }

    /**
     * Mengambil nama pemain.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return nama pemain
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * Mengambil jumlah destroyer yang dikalahkan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah destroyer
     */
    public int getDestroyer() {
        return this.destroyer;
    }

    /**
     * Mengambil jumlah api yang dipadamkan.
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

    /**
     * Menghitung total poin achievement berdasarkan jumlah destroyer dan api dengan bobot tetap.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param destroyer jumlah destroyer yang dikalahkan (bobot {@value #BOBOT_DESTROYER})
     * @param fire      jumlah api yang dipadamkan (bobot {@value #BOBOT_FIRE})
     * @return hasil penjumlahan poin berbobot
     */
    public static int hitungAchievement(int destroyer, int fire) {
        int jumlahDestroyer = destroyer * BOBOT_DESTROYER;
        int jumlahFire = fire * BOBOT_FIRE;

        return jumlahDestroyer + jumlahFire;
    }
}
