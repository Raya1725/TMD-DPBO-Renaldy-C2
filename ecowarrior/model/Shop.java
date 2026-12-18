package model;

/**
 * Representasi entitas toko sementara yang muncul secara acak di salah satu petak peta.
 *
 * <p>Umur toko ({@code age}) dipakai untuk menghitung sisa waktu tampil sebelum toko menghilang
 * dan untuk menampilkan bilah durasi pada layar permainan.
 */
public class Shop extends GameObject {
    // Disimpan final karena lokasi petak toko tidak pernah berpindah selama masa aktifnya.
    private final int fieldIndex;
    private int age;

    /**
     * Membuat instance toko baru pada koordinat tengah suatu petak lahan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param x          koordinat X posisi toko
     * @param y          koordinat Y posisi toko
     * @param radius     radius area klik toko
     * @param fieldIndex indeks petak lahan tempat toko muncul
     */
    public Shop(double x, double y, double radius, int fieldIndex) {
        super(x, y, radius);
        this.fieldIndex = fieldIndex;
    }

    /**
     * Mengambil lama waktu toko telah muncul di peta dalam satuan tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return umur toko dalam tick
     */
    public int getAge() {
        return this.age;
    }

    /**
     * Mengubah umur kemunculan toko dalam satuan tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param age nilai umur baru dalam tick
     */
    public void setAge(int age) {
        this.age = age;
    }

    /**
     * Mengambil indeks petak lahan tempat toko ini ditempatkan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return indeks petak lahan
     */
    public int getFieldIndex() {
        return this.fieldIndex;
    }
}
