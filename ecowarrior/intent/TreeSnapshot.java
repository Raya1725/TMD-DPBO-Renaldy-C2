package intent;

/**
 * Salinan data (snapshot) tak dapat diubah dari entitas pohon untuk kebutuhan rendering UI.
 *
 * <p>Memuat posisi gambar, varian sprite pohon, indeks petak lahan tempat pohon tumbuh,
 * serta status apakah pohon masih berupa bibit ({@code sapling}).
 */
public final class TreeSnapshot {
    private final double x;
    private final double y;
    private final int variant;
    private final int fieldIndex;
    private final boolean sapling;

    /**
     * Membuat snapshot kondisi satu pohon untuk digambar pada satu frame.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param x          koordinat X posisi pohon
     * @param y          koordinat Y posisi pohon
     * @param variant    indeks varian sprite tampilan pohon
     * @param fieldIndex indeks petak lahan tempat pohon berada
     * @param sapling    {@code true} jika pohon masih dalam tahap bibit
     */
    public TreeSnapshot(double x, double y, int variant, int fieldIndex, boolean sapling) {
        this.x = x;
        this.y = y;
        this.variant = variant;
        this.fieldIndex = fieldIndex;
        this.sapling = sapling;
    }

    /**
     * Menandai apakah pohon yang difoto masih bibit.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika bibit
     */
    public boolean isSapling() {
        return sapling;
    }

    /**
     * Mengambil koordinat X pohon saat snapshot dibuat.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat X
     */
    public double getX() {
        return x;
    }

    /**
     * Mengambil koordinat Y pohon saat snapshot dibuat.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat Y
     */
    public double getY() {
        return y;
    }

    /**
     * Mengambil indeks varian sprite yang menentukan jenis gambar pohon.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return indeks varian sprite
     */
    public int getVariant() {
        return variant;
    }

    /**
     * Mengambil indeks petak lahan tempat pohon ini tumbuh (dipakai UI untuk mengecek status lahan).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return indeks petak lahan
     */
    public int getFieldIndex() {
        return fieldIndex;
    }
}
