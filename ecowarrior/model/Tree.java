package model;

/**
 * Representasi entitas pohon yang tumbuh di atas satu petak lahan ({@link Field}).
 *
 * <p>Pohon baru hasil penanaman dapat dimulai dalam status bibit ({@code sapling})
 * yang akan tumbuh menjadi pohon dewasa setelah {@code growTicks} mencapai ambang tertentu.
 */
public class Tree extends GameObject {
    // Indeks petak dan varian visual ditetapkan final karena pohon tidak berpindah lokasi maupun berubah jenis.
    private final int fieldIndex;
    private final int variant;
    private boolean sapling;
    private int growTicks;

    /**
     * Membuat entitas pohon baru pada petak lahan dan varian sprite tertentu.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param x          koordinat X posisi pohon
     * @param y          koordinat Y posisi pohon
     * @param radius     radius area ukuran pohon
     * @param fieldIndex indeks petak lahan tempat pohon berada
     * @param variant    indeks varian tampilan visual pohon
     */
    public Tree(double x, double y, double radius, int fieldIndex, int variant) {
        super(x, y, radius);
        this.fieldIndex = fieldIndex;
        this.variant = variant;
    }

    /**
     * Mengambil indeks petak lahan tempat pohon ini tumbuh.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return indeks petak lahan
     */
    public int getFieldIndex() {
        return this.fieldIndex;
    }

    /**
     * Mengambil indeks varian visual pohon.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return indeks varian sprite
     */
    public int getVariant() {
        return this.variant;
    }

    /**
     * Menandai apakah pohon masih berupa bibit.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika masih bibit
     */
    public boolean isSapling() {
        return this.sapling;
    }

    /**
     * Mengubah status bibit pohon.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param sapling {@code true} jika pohon menjadi bibit
     */
    public void setSapling(boolean sapling) {
        this.sapling = sapling;
    }

    /**
     * Mengambil lama bibit sudah tumbuh dalam tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah tick pertumbuhan
     */
    public int getGrowTicks() {
        return this.growTicks;
    }

    /**
     * Mengubah lama bibit sudah tumbuh.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param growTicks jumlah tick pertumbuhan
     */
    public void setGrowTicks(int growTicks) {
        this.growTicks = growTicks;
    }
}
