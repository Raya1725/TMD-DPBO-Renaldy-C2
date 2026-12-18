package model;

/**
 * Kelas dasar seluruh entitas di dunia permainan EcoWarrior yang menyimpan posisi 2D,
 * radius interaksi, status keaktifan, serta operasi dasar jarak dan pergerakan.
 */
public class GameObject {
    private double x;
    private double y;
    private double radius;
    private boolean alive = true;

    /**
     * Membuat objek gim kosong dengan posisi awal (0, 0) dan radius 0.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     */
    public GameObject() {
    }

    /**
     * Membuat objek gim baru pada koordinat dan radius tertentu.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param x      koordinat X awal objek
     * @param y      koordinat Y awal objek
     * @param radius radius ukuran atau area tumbukan objek
     */
    public GameObject(double x, double y, double radius) {
        this.x = x;
        this.y = y;
        this.radius = radius;
    }

    /**
     * Menghitung jarak Euclidean dari posisi objek ini ke titik tujuan {@code (x, y)}.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param x koordinat X titik tujuan
     * @param y koordinat Y titik tujuan
     * @return jarak lurus antara objek ini dan titik tujuan
     */
    public double distanceTo(double x, double y) {
        double deltaX = x - this.x;
        double deltaY = y - this.y;
        deltaX = Math.pow(deltaX, 2);
        deltaY = Math.pow(deltaY, 2);

        return Math.sqrt(deltaX + deltaY);
    }

    /**
     * Memindahkan objek mendekati titik {@code (x, y)} sejauh {@code speed} dalam satu langkah.
     *
     * <p>Jika jarak tersisa kurang dari atau sama dengan {@code speed}, posisi langsung ditempatkan
     * tepat pada tujuan untuk mencegah efek melewati sasaran (overshooting) atau pembagian dengan nol.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param x     koordinat X tujuan
     * @param y     koordinat Y tujuan
     * @param speed jarak langkah maksimum pada satu tick
     */
    public void moveToward(double x, double y, double speed) {
        double dX = x - this.x;
        double dY = y - this.y;
        double distance = distanceTo(x, y);
        if (distance <= speed) {
            this.x = x;
            this.y = y;
        } else {
            this.x += dX / distance * speed;
            this.y += dY / distance * speed;
        }
    }

    /**
     * Mengambil koordinat X objek saat ini.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat X objek
     */
    public double getX() {
        return this.x;
    }

    /**
     * Mengambil koordinat Y objek saat ini.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat Y objek
     */
    public double getY() {
        return this.y;
    }

    /**
     * Mengambil radius ukuran atau interaksi objek.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return radius objek
     */
    public double getRadius() {
        return this.radius;
    }

    /**
     * Memeriksa apakah objek masih aktif di dalam permainan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika objek masih hidup/aktif, {@code false} jika sudah ditandai untuk dihapus
     */
    public boolean isAlive() {
        return this.alive;
    }

    /**
     * Mengubah koordinat X objek.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param x koordinat X baru
     */
    public void setX(double x) {
        this.x = x;
    }

    /**
     * Mengubah koordinat Y objek.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param y koordinat Y baru
     */
    public void setY(double y) {
        this.y = y;
    }

    /**
     * Mengubah radius objek.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param radius nilai radius baru
     */
    public void setRadius(double radius) {
        this.radius = radius;
    }

    /**
     * Mengubah status keaktifan objek.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param alive {@code true} jika aktif, {@code false} untuk menandai objek agar dibersihkan
     */
    public void setAlive(boolean alive) {
        this.alive = alive;
    }
}
