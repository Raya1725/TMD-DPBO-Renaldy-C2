package model;

/**
 * Representasi satu petak grid lahan hutan yang dapat berada dalam kondisi sehat,
 * sedang terbakar, atau hangus, serta dapat memiliki pohon dan pelindung sementara.
 */
public class Field extends GameObject {
    private FieldState state;
    private int burnTicks;
    private boolean hasTree;
    private int shieldTicks;

    /**
     * Membuat petak lahan baru dalam kondisi awal {@link FieldState#HEALTHY} tanpa pohon maupun api.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param x      koordinat X titik tengah petak
     * @param y      koordinat Y titik tengah petak
     * @param radius setengah lebar petak lahan
     */
    public Field(double x, double y, double radius) {
        super(x, y, radius);
        this.hasTree = false;
        this.state = FieldState.HEALTHY;
        this.burnTicks = 0;
    }

    /**
     * Mengambil status kondisi petak lahan saat ini.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return status {@link FieldState} petak
     */
    public FieldState getState() {
        return this.state;
    }

    /**
     * Mengambil lama waktu petak telah terbakar dalam satuan tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah tick pembakaran berjalan
     */
    public int getBurnTicks() {
        return burnTicks;
    }

    /**
     * Memeriksa apakah petak lahan memiliki pohon di atasnya.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika petak ditumbuhi pohon
     */
    public boolean getHasTree() {
        return this.hasTree;
    }

    /**
     * Mengubah status kondisi petak lahan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param state status {@link FieldState} baru
     */
    public void setState(FieldState state) {
        this.state = state;
    }

    /**
     * Mengubah durasi pembakaran berjalan pada petak lahan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param burnTicks jumlah tick pembakaran baru
     */
    public void setBurnTicks(int burnTicks) {
        this.burnTicks = burnTicks;
    }

    /**
     * Menandai apakah petak lahan ini memiliki pohon.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param hasTree {@code true} jika terdapat pohon di petak
     */
    public void setHasTree(boolean hasTree) {
        this.hasTree = hasTree;
    }

    /**
     * Mengambil sisa waktu pelindung field dalam tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return sisa tick pelindung, 0 jika tidak berpelindung
     */
    public int getShieldTicks() {
        return this.shieldTicks;
    }

    /**
     * Mengubah sisa waktu pelindung field.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param shieldTicks sisa tick pelindung
     */
    public void setShieldTicks(int shieldTicks) {
        this.shieldTicks = shieldTicks;
    }
}
