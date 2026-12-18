package intent;

import model.TabelTachievement;
import model.Tachievement;
import java.util.ArrayList;

/**
 * Pengelola transisi state menu utama ({@link TachievementState}) berdasarkan intent
 * yang dikirimkan oleh {@code StartMenu}.
 *
 * <p>Bertanggung jawab atas pemuatan leaderboard, validasi username sebelum bermain,
 * dan akumulasi statistik skor pemain ke database melalui {@link TabelTachievement}.
 */
public class TachievementReducer {
    private static final String ERROR_EMPTY_USERNAME = "Username tidak boleh kosong";

    // Mengubah objek model database menjadi DTO baris tabel agar UI tidak bergantung pada kelas model.
    private TachievementRow fillTachievementRow(Tachievement tachievement) {
        return new TachievementRow(tachievement.getUsername(), tachievement.getDestroyer(), tachievement.getFire(), tachievement.getAchievement());
    }

    /**
     * Memproses {@link TachievementIntent} dan memperbarui {@link TachievementState} sesuai jenis aksinya.
     *
     * <p>Kompleksitas Waktu: O(N) untuk memuat atau menyimpan lalu menyegarkan N baris leaderboard,
     * atau O(1) di sisi Java untuk validasi {@code PLAY}.
     * Kompleksitas Memori: O(N) untuk menampung daftar {@link TachievementRow}.
     *
     * @param currentState state menu utama saat ini yang akan dimodifikasi
     * @param intent       aksi yang diminta oleh pengguna atau akhir sesi gim
     * @return {@link TachievementState} setelah diperbarui
     */
    public TachievementState reduce(TachievementState currentState, TachievementIntent intent) {
        if (intent.getType() == TachievementIntentType.LOAD_TACHIEVEMENT) {
            loadData(currentState);
        } else if (intent.getType() == TachievementIntentType.PLAY) {
            startPlay(currentState, intent);
        } else if (intent.getType() == TachievementIntentType.SAVE_HASIL) {
            saveData(currentState, intent);
        }
        return currentState;
    }

    // Mengambil seluruh data skor terurut dari database lalu mereset status error dan flag canPlay.
    private void loadData(TachievementState currentState) {
        TabelTachievement table = null;
        try {
            table = new TabelTachievement();
            ArrayList<Tachievement> data = table.getAllData();
            ArrayList<TachievementRow> dataRow = new ArrayList<>();
            for (Tachievement t : data) {
                dataRow.add(fillTachievementRow(t));
            }
            currentState.setData(dataRow);
            currentState.setError(null);
            currentState.setCanPlay(false);

        } catch (Exception e) {
            currentState.setError(e.toString());
            currentState.setData(new ArrayList<>());
            currentState.setCanPlay(false);
        } finally {
            // Pastikan koneksi database selalu ditutup baik saat berhasil maupun gagal.
            if (table != null) {
                table.close();
            }
        }
    }

    // Memvalidasi username dan langsung menyiapkan baris baru bernilai 0 jika pemain belum terdaftar.
    private void startPlay(TachievementState currentState, TachievementIntent intent) {
        if (intent.getUsername() == null || intent.getUsername().isBlank()) {
            currentState.setError(ERROR_EMPTY_USERNAME);
            currentState.setCanPlay(false);
            return;
        }
        TabelTachievement table = null;
        try {
            table = new TabelTachievement();
            Tachievement tachievement;
            tachievement = table.getDataByUsername(intent.getUsername());
            if (tachievement == null) {
                table.insertData(intent.getUsername(), 0, 0, 0);
            }
            currentState.setUsername(intent.getUsername());
            currentState.setCanPlay(true);
            currentState.setError(null);
        } catch (Exception e) {
            currentState.setError(e.toString());
            currentState.setCanPlay(false);
        } finally {
            if (table != null) {
                table.close();
            }
        }
    }

    // Menambahkan perolehan sesi terbaru secara kumulatif ke data pemain lama lalu memuat ulang leaderboard.
    private void saveData(TachievementState currentState, TachievementIntent intent) {
        TabelTachievement table = null;
        try {
            table = new TabelTachievement();
            Tachievement tachievement;
            tachievement = table.getDataByUsername(intent.getUsername());
            if (tachievement == null) {
                currentState.setError("Tidak ditemukan username, data error");
                currentState.setCanPlay(false);
                return;
            }
            int totalDestroyer = tachievement.getDestroyer() + intent.getDestroyer();
            int totalFire = tachievement.getFire() + intent.getFire();
            int achievementBaru = tachievement.getAchievement() + intent.getAchievement();
            table.updateData(intent.getUsername(), totalDestroyer, totalFire, achievementBaru);
            loadData(currentState);
        } catch (Exception e) {
            currentState.setError(e.toString());
            currentState.setCanPlay(false);
        } finally {
            if (table != null) {
                table.close();
            }
        }
    }
}
