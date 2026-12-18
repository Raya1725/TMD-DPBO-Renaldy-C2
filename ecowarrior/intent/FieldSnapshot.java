package intent;

/**
 * Salinan data (snapshot) tak dapat diubah dari satu petak lahan ({@code Field}) untuk kebutuhan rendering UI.
 *
 * <p>Menggunakan {@link FieldStatus} milik paket {@code intent} agar lapisan tampilan tidak
 * bergantung langsung pada enum paket {@code model}.
 */
public final class FieldSnapshot {
    private final double x;
    private final double y;
    private final FieldStatus status;
    private final boolean hasTree;
    private final int burnTicks;
    private final boolean shielded;

    /**
     * Membuat snapshot kondisi satu petak lahan untuk dirender pada satu frame.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param x         koordinat X titik tengah petak lahan
     * @param y         koordinat Y titik tengah petak lahan
     * @param status    status kondisi petak lahan ({@link FieldStatus})
     * @param hasTree   {@code true} jika petak memiliki pohon di atasnya
     * @param burnTicks lama pembakaran yang sudah berlangsung dalam tick
     * @param shielded  {@code true} jika petak sedang dilindungi efek shield
     */
    public FieldSnapshot(double x, double y, FieldStatus status, boolean hasTree, int burnTicks, boolean shielded) {
        this.x = x;
        this.y = y;
        this.status = status;
        this.hasTree = hasTree;
        this.burnTicks = burnTicks;
        this.shielded = shielded;
    }

    /**
     * Menandai apakah field yang difoto sedang berpelindung.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika berpelindung
     */
    public boolean isShielded() {
        return shielded;
    }

    /**
     * Mengambil koordinat X titik tengah petak lahan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat X
     */
    public double getX() {
        return x;
    }

    /**
     * Mengambil koordinat Y titik tengah petak lahan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat Y
     */
    public double getY() {
        return y;
    }

    /**
     * Mengambil status kondisi petak lahan saat snapshot dibuat.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return nilai {@link FieldStatus} petak
     */
    public FieldStatus getStatus() {
        return status;
    }

    /**
     * Memeriksa apakah terdapat pohon di petak lahan ini.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika petak memiliki pohon
     */
    public boolean isHasTree() {
        return hasTree;
    }

    /**
     * Mengambil lama waktu petak telah terbakar dalam tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah tick pembakaran berjalan
     */
    public int getBurnTicks() {
        return burnTicks;
    }
}
