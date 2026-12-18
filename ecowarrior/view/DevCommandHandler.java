package view;

/**
 * Kontrak callback untuk menangani seluruh aksi mode pengembang yang dipicu dari {@link DevPanel}.
 *
 * <p>Antarmuka ini memisahkan tampilan panel dev dari {@code GameReducer} dan {@code GamePanel}
 * sehingga setiap perintah dapat diteruskan secara rapi melalui arsitektur intent yang sudah ada.
 */
public interface DevCommandHandler {

    /**
     * Menambahkan poin achievement pada sesi permainan yang sedang aktif.
     *
     * @param amount jumlah poin positif yang ingin ditambahkan
     */
    void onAddAchievement(int amount);

    /**
     * Memberikan item toko secara gratis berdasarkan nama identifikasinya.
     *
     * @param itemName nama item non-kosong yang cocok dengan enum {@code ItemType}
     */
    void onGrantFreeItem(String itemName);

    /** Memaksa toko dalam permainan muncul seketika di peta. */
    void onSpawnShopNow();

    /**
     * Mengubah jumlah stok bibit pohon sebesar nilai delta tertentu.
     *
     * @param delta perubahan stok (positif untuk menambah, negatif untuk mengurangi)
     */
    void onAddSeedStock(int delta);

    /**
     * Mengubah jumlah stok pelindung pohon sebesar nilai delta tertentu.
     *
     * @param delta perubahan stok (positif untuk menambah, negatif untuk mengurangi)
     */
    void onAddShieldStock(int delta);

    /** Mengaktifkan buff Sepatu (kecepatan) dan Selang (pemadaman cepat) secara bersamaan. */
    void onActivateShoesAndHoseBuffs();

    /**
     * Menaikkan tingkat destroyer aktif menjadi Tipe 2.
     *
     * @param promoteAll {@code true} untuk mempromosikan seluruh destroyer aktif,
     *                   {@code false} untuk mempromosikan satu destroyer saja per klik
     */
    void onForceDestroyerTypeTwo(boolean promoteAll);

    /**
     * Menambah atau mengurangi jumlah destroyer yang aktif di arena.
     *
     * @param delta bernilai positif untuk memunculkan, negatif untuk menghapus
     */
    void onAdjustDestroyerCount(int delta);

    /**
     * Menambah atau mengurangi jumlah eco warrior yang aktif di arena.
     *
     * @param delta bernilai positif untuk memunculkan, negatif untuk menghapus
     */
    void onAdjustWarriorCount(int delta);

    /** Mengeliminasi seluruh destroyer yang sedang aktif di peta. */
    void onKillAllDestroyers();

    /**
     * Mengatur status terbakar untuk seluruh petak lahan di peta.
     *
     * @param burn {@code true} untuk membakar semua petak sehat, {@code false} untuk memadamkan semua api
     */
    void onSetAllFieldsBurnState(boolean burn);

    /** Membekukan seluruh destroyer yang sedang aktif. */
    void onFreezeDestroyers();

    /** Menjeda atau melanjutkan simulasi tick permainan (pause/resume dev). */
    void onTogglePause();

    /** Memaksa sesi permainan langsung berpindah ke kondisi Game Over. */
    void onForceGameOver();
}
