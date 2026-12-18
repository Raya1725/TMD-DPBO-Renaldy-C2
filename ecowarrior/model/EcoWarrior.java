package model;

/**
 * Representasi unit penjaga hutan (EcoWarrior) yang bertugas menembak destroyer,
 * memadamkan api, menanam bibit, memasang pelindung, atau membuka toko sesuai klik pemain.
 *
 * <p>Jika nyawa habis akibat serangan Destroyer tipe 2, warrior tidak mati permanen melainkan
 * mundur ke bunker untuk beristirahat sampai pulih penuh.
 */
public class EcoWarrior extends GameObject {
    public static final int MAX_HP = 3;

    private double speed;
    private GameObject target;
    private int cooldown;
    // Counter ini dipakai ulang untuk progres memadamkan api, menanam bibit, dan memasang pelindung.
    private int extinguishedTicks;
    private boolean planting;
    private boolean shielding;
    private int hp = MAX_HP;
    private int restTicks;
    private int hitFlashTicks;

    /**
     * Membuat unit EcoWarrior baru dengan nyawa penuh ({@value #MAX_HP}).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param x      koordinat X awal warrior
     * @param y      koordinat Y awal warrior
     * @param radius radius unit warrior
     * @param speed  kecepatan gerak dasar warrior per tick
     */
    public EcoWarrior(double x, double y, double radius, double speed) {
        super(x, y, radius);
        this.speed = speed;
        this.extinguishedTicks = 0;
    }

    /**
     * Mengambil kecepatan gerak dasar warrior per tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return kecepatan gerak dasar
     */
    public double getSpeed() {
        return this.speed;
    }

    /**
     * Mengambil objek yang sedang menjadi sasaran tugas warrior.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return objek target, atau {@code null} jika warrior sedang menganggur
     */
    public GameObject getTarget() {
        return this.target;
    }

    /**
     * Mengambil sisa jeda tembakan warrior dalam tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return sisa tick cooldown tembakan
     */
    public int getCooldown() {
        return this.cooldown;
    }

    /**
     * Mengambil progres aksi pemadaman, penanaman bibit, atau pemasangan pelindung dalam tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah tick progres aksi saat ini
     */
    public int getExtinguishedTicks() {
        return this.extinguishedTicks;
    }

    /**
     * Mengubah progres aksi pemadaman, penanaman bibit, atau pemasangan pelindung.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param extinguishedTicks jumlah tick progres baru
     */
    public void setExtinguishedTicks(int extinguishedTicks) {
        this.extinguishedTicks = extinguishedTicks;
    }

    /**
     * Mengubah kecepatan gerak dasar warrior.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param speed kecepatan baru per tick
     */
    public void setSpeed(double speed) {
        this.speed = speed;
    }

    /**
     * Mengubah objek sasaran tugas warrior.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param target target baru, atau {@code null} untuk mengosongkan tugas
     */
    public void setTarget(GameObject target) {
        this.target = target;
    }

    /**
     * Mengubah sisa jeda tembakan warrior dalam tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param cooldown sisa tick cooldown baru
     */
    public void setCooldown(int cooldown) {
        this.cooldown = cooldown;
    }

    /**
     * Menandai apakah target warrior ini adalah field untuk ditanami.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika warrior sedang bertugas menanam
     */
    public boolean isPlanting() {
        return this.planting;
    }

    /**
     * Mengubah jenis tugas warrior antara menanam dan memadamkan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param planting {@code true} jika bertugas menanam
     */
    public void setPlanting(boolean planting) {
        this.planting = planting;
    }

    /**
     * Menandai apakah target warrior ini adalah field untuk dipasangi pelindung.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika warrior bertugas memasang pelindung
     */
    public boolean isShielding() {
        return this.shielding;
    }

    /**
     * Mengubah tugas warrior menjadi memasang pelindung atau bukan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param shielding {@code true} jika bertugas memasang pelindung
     */
    public void setShielding(boolean shielding) {
        this.shielding = shielding;
    }

    /**
     * Mengambil sisa nyawa warrior.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah nyawa
     */
    public int getHp() {
        return this.hp;
    }

    /**
     * Mengubah sisa nyawa warrior.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param hp nyawa baru
     */
    public void setHp(int hp) {
        this.hp = hp;
    }

    /**
     * Mengambil lama warrior beristirahat di bunker dalam tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah tick istirahat, 0 jika belum tiba di bunker
     */
    public int getRestTicks() {
        return this.restTicks;
    }

    /**
     * Mengubah lama warrior beristirahat di bunker.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param restTicks jumlah tick istirahat
     */
    public void setRestTicks(int restTicks) {
        this.restTicks = restTicks;
    }

    /**
     * Mengambil sisa waktu kilatan tanda terkena serangan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return sisa tick kilatan
     */
    public int getHitFlashTicks() {
        return this.hitFlashTicks;
    }

    /**
     * Mengubah sisa waktu kilatan tanda terkena serangan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param hitFlashTicks sisa tick kilatan
     */
    public void setHitFlashTicks(int hitFlashTicks) {
        this.hitFlashTicks = hitFlashTicks;
    }

    /**
     * Menandai apakah warrior sedang mundur ke bunker karena nyawa habis.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika nyawa 0 atau kurang
     */
    public boolean isRetreating() {
        return this.hp <= 0;
    }

    /**
     * Menandai apakah warrior sudah tiba dan beristirahat di bunker.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika sedang beristirahat
     */
    public boolean isResting() {
        return this.restTicks > 0;
    }
}
