package intent;

/**
 * Salinan data (snapshot) tak dapat diubah dari entitas toko aktif untuk kebutuhan rendering UI.
 *
 * <p>Umur toko ({@code age}) dipakai lapisan tampilan untuk menggambar bilah sisa waktu tampil toko.
 */
public final class ShopSnapshot {
    private final double x;
    private final double y;
    private final int age;
    private final double radius;

    /**
     * Membuat snapshot posisi, ukuran area klik, dan umur toko saat satu frame diambil.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param x      koordinat X posisi toko
     * @param y      koordinat Y posisi toko
     * @param radius radius area klik toko
     * @param age    lama waktu toko telah tampil di peta dalam satuan tick
     */
    public ShopSnapshot(double x, double y, double radius, int age) {
        this.x = x;
        this.y = y;
        this.age = age;
        this.radius = radius;
    }

    /**
     * Mengambil koordinat X toko saat snapshot dibuat.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat X
     */
    public double getX() {
        return x;
    }

    /**
     * Mengambil koordinat Y toko saat snapshot dibuat.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat Y
     */
    public double getY() {
        return y;
    }

    /**
     * Mengambil umur kemunculan toko dalam satuan tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return umur toko dalam tick
     */
    public int getAge() {
        return age;
    }

    /**
     * Mengambil radius area interaksi toko.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return radius toko
     */
    public double getRadius() {
        return radius;
    }
}
