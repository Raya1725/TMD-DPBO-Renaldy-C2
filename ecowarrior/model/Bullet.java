package model;

/**
 * Representasi proyektil yang ditembakkan oleh {@link EcoWarrior} menuju target tertentu.
 *
 * <p>Karena target disimpan sebagai referensi {@link GameObject}, peluru selalu dapat mengejar
 * posisi terbaru target yang bergerak hingga mengenai sasaran atau target dinyatakan tidak aktif.
 */
public class Bullet extends GameObject {
    private double speed;
    private GameObject target;

    /**
     * Membuat instance peluru baru pada posisi awal penembak dengan kecepatan dan target tertentu.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param x      koordinat X awal peluru
     * @param y      koordinat Y awal peluru
     * @param radius radius ukuran/tumbukan peluru
     * @param speed  kecepatan gerak peluru per tick
     * @param target objek sasaran yang dikejar peluru
     */
    public Bullet(double x, double y, double radius, double speed, GameObject target) {
        super(x, y, radius);
        this.speed = speed;
        this.target = target;
    }

    /**
     * Mengambil kecepatan gerak peluru per tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return kecepatan peluru
     */
    public double getSpeed() {
        return this.speed;
    }

    /**
     * Mengambil objek sasaran yang sedang dikejar peluru.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return objek target peluru
     */
    public GameObject getTarget() {
        return this.target;
    }

    /**
     * Mengubah kecepatan gerak peluru.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param speed kecepatan baru per tick
     */
    public void setSpeed(double speed) {
        this.speed = speed;
    }

    /**
     * Mengubah objek sasaran yang dikejar peluru.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param target objek sasaran baru
     */
    public void setTarget(GameObject target) {
        this.target = target;
    }
}
