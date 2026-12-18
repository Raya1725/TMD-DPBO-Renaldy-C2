package intent;

import java.util.ArrayList;

/**
 * Penyimpanan state untuk layar menu utama ({@code StartMenu}) yang diperbarui oleh
 * {@link TachievementReducer}.
 *
 * <p>Menyimpan daftar baris leaderboard, pesan galat validasi/database, izin memulai
 * permainan ({@code canPlay}), serta nama pemain yang sedang aktif.
 */
public class TachievementState {
    private ArrayList<TachievementRow> data;
    private String error;
    private boolean canPlay;
    private String username;

    /**
     * Menginisialisasi state menu utama dalam kondisi awal kosong tanpa galat
     * dan belum diizinkan memulai permainan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     */
    public TachievementState() {
        this.data = new ArrayList<>();
        this.error = null;
        this.canPlay = false;
        this.username = null;
    }

    /**
     * Mengambil daftar baris leaderboard yang telah dimuat dari database.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return daftar {@link TachievementRow}
     */
    public ArrayList<TachievementRow> getData() {
        return this.data;
    }

    /**
     * Mengambil pesan galat terakhir (jika ada) untuk ditampilkan kepada pengguna.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return pesan galat, atau {@code null} jika operasi terakhir berhasil
     */
    public String getError() {
        return this.error;
    }

    /**
     * Memeriksa apakah validasi username berhasil sehingga permainan boleh dimulai.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika pengguna diizinkan masuk ke arena permainan
     */
    public boolean getCanPlay() {
        return this.canPlay;
    }

    /**
     * Mengambil nama pemain yang telah tervalidasi pada sesi menu saat ini.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return nama pemain, atau {@code null} jika belum ditetapkan
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * Memperbarui daftar baris leaderboard pada state.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param data daftar {@link TachievementRow} terbaru
     */
    public void setData(ArrayList<TachievementRow> data) {
        this.data = data;
    }

    /**
     * Menetapkan atau menghapus pesan galat pada state.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param error pesan galat baru, atau {@code null} untuk menghapus galat
     */
    public void setError(String error) {
        this.error = error;
    }

    /**
     * Mengatur status izin memulai permainan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param canPlay {@code true} jika sesi permainan siap dimulai
     */
    public void setCanPlay(boolean canPlay) {
        this.canPlay = canPlay;
    }

    /**
     * Mengubah nama pemain yang tersimpan pada state menu utama.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param username nama pemain aktif
     */
    public void setUsername(String username) {
        this.username = username;
    }
}
