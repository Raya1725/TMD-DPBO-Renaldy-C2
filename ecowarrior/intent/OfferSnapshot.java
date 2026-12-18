package intent;

import java.util.ArrayList;

/**
 * Salinan data (snapshot) satu tawaran item di dalam dialog toko.
 *
 * <p>Menyimpan jenis item, harga dinamis terkini, serta status apakah saldo achievement
 * pemain mencukupi (dan syarat khusus lainnya seperti batas maksimum warrior).
 */
public class OfferSnapshot {
    private ItemType type;
    private int price;
    private boolean affordable;

    /**
     * Membuat snapshot satu item yang sedang ditawarkan di toko.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param type       jenis item yang ditawarkan
     * @param price      harga item saat ini setelah memperhitungkan kenaikan pembelian sebelumnya
     * @param affordable {@code true} jika item dapat dibeli saat ini
     */
    public OfferSnapshot(ItemType type, int price, boolean affordable) {
        this.type = type;
        this.price = price;
        this.affordable = affordable;
    }

    /**
     * Mengambil jenis item pada tawaran ini.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jenis {@link ItemType}
     */
    public ItemType getType() {
        return type;
    }

    /**
     * Mengambil harga item terkini dalam satuan poin achievement.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return harga item saat ini
     */
    public int getPrice() {
        return price;
    }

    /**
     * Memeriksa apakah pemain memenuhi syarat untuk membeli item ini sekarang.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika item dapat dibeli (tombol aktif)
     */
    public boolean isAffordable() {
        return affordable;
    }
}
