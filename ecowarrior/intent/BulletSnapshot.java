package intent;

/**
 * Salinan data (snapshot) tak dapat diubah dari entitas peluru untuk kebutuhan rendering UI.
 *
 * <p>Penggunaan snapshot memisahkan lapisan tampilan dari objek model yang aktif berubah
 * di dalam thread simulasi game loop.
 */
public final class BulletSnapshot {
    private final double x;
    private final double y;
    private final double radius;

    /**
     * Membuat snapshot posisi dan ukuran peluru saat satu frame diambil.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param x      koordinat X peluru
     * @param y      koordinat Y peluru
     * @param radius radius ukuran peluru
     */
    public BulletSnapshot(double x, double y, double radius) {
        this.x = x;
        this.y = y;
        this.radius = radius;
    }

    /**
     * Mengambil koordinat X peluru pada saat snapshot dibuat.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat X
     */
    public double getX() {
        return x;
    }

    /**
     * Mengambil koordinat Y peluru pada saat snapshot dibuat.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat Y
     */
    public double getY() {
        return y;
    }

    /**
     * Mengambil radius peluru untuk penggambaran di layar.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return radius peluru
     */
    public double getRadius() {
        return radius;
    }
}
