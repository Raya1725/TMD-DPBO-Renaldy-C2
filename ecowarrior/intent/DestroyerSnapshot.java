package intent;

/**
 * Salinan data (snapshot) tak dapat diubah dari entitas destroyer untuk kebutuhan rendering UI.
 *
 * <p>Memuat posisi, progres penyulutan api, serta seluruh indikator status visual
 * seperti beku, tipe 2, tersembunyi di bunker, rasio nyawa, dan status menyerang.
 */
public final class DestroyerSnapshot {
    private final double x;
    private final double y;
    private final double radius;
    private final int igniteTicks;
    private final double desX;
    private final int age;
    private final boolean frozen;
    private final boolean tierTwo;
    private final boolean hidden;
    private final double hpRatio;
    private final boolean attacking;

    /**
     * Membuat snapshot lengkap kondisi satu destroyer untuk dirender pada satu frame.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param x           koordinat X destroyer
     * @param y           koordinat Y destroyer
     * @param radius      radius ukuran destroyer
     * @param igniteTicks progres penyulutan api pada pohon target dalam tick
     * @param desX        koordinat X tujuan gerak destroyer saat snapshot diambil
     * @param age         umur destroyer dalam tick sejak muncul
     * @param frozen      {@code true} jika destroyer sedang dalam status beku
     * @param tierTwo     {@code true} jika destroyer bertipe 2
     * @param hidden      {@code true} jika destroyer sedang bersembunyi di bunker
     * @param hpRatio     rasio sisa nyawa terhadap nyawa maksimum (0.0 sampai 1.0)
     * @param attacking   {@code true} jika destroyer sedang dalam animasi menyerang warrior
     */
    public DestroyerSnapshot(double x, double y, double radius, int igniteTicks, double desX, int age, boolean frozen, boolean tierTwo, boolean hidden, double hpRatio, boolean attacking) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.igniteTicks = igniteTicks;
        this.desX = desX;
        this.age = age;
        this.frozen = frozen;
        this.tierTwo = tierTwo;
        this.hidden = hidden;
        this.hpRatio = hpRatio;
        this.attacking = attacking;
    }

    /**
     * Mengambil perbandingan nyawa destroyer terhadap nyawa penuh.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return nilai 0.0 sampai 1.0
     */
    public double getHpRatio() {
        return hpRatio;
    }

    /**
     * Menandai apakah destroyer baru saja memukul warrior.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika sedang animasi serang
     */
    public boolean isAttacking() {
        return attacking;
    }

    /**
     * Menandai apakah destroyer yang difoto sedang beku.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika beku
     */
    public boolean isFrozen() {
        return frozen;
    }

    /**
     * Menandai apakah destroyer yang difoto bertipe 2.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika tipe 2
     */
    public boolean isTierTwo() {
        return tierTwo;
    }

    /**
     * Menandai apakah destroyer yang difoto sedang bersembunyi di bunker.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika tersembunyi
     */
    public boolean isHidden() {
        return hidden;
    }

    /**
     * Mengambil koordinat X destroyer saat snapshot dibuat.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat X
     */
    public double getX() {
        return x;
    }

    /**
     * Mengambil koordinat Y destroyer saat snapshot dibuat.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat Y
     */
    public double getY() {
        return y;
    }

    /**
     * Mengambil radius ukuran destroyer.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return radius destroyer
     */
    public double getRadius() {
        return radius;
    }

    /**
     * Mengambil progres durasi penyulutan api pada pohon target.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah tick penyulutan api
     */
    public int getIgniteTicks() {
        return igniteTicks;
    }

    /**
     * Mengambil koordinat X tujuan gerak destroyer (dipakai untuk menentukan arah hadap sprite).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat X tujuan
     */
    public double getDesX() {
        return desX;
    }

    /**
     * Mengambil umur destroyer sejak muncul dalam satuan tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return umur destroyer dalam tick
     */
    public int getAge() {
        return age;
    }
}
