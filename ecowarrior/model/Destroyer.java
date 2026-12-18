package model;

/**
 * Representasi entitas musuh (Destroyer) yang bergerak membakar pohon di peta.
 *
 * <p>Destroyer memiliki dua tingkat: {@link #TIER_ONE} yang hanya membakar pohon, dan
 * {@link #TIER_TWO} yang lebih tangguh ({@value #TIER_TWO_MAX_HP} HP) serta mampu mengejar
 * dan menyerang {@link EcoWarrior} setelah membakar sejumlah pohon.
 */
public class Destroyer extends GameObject {
    public static final int TIER_ONE = 1;
    public static final int TIER_TWO = 2;
    public static final int TIER_TWO_MAX_HP = 5;

    private int hp = 1;
    private int burnCount;
    private EcoWarrior attackTarget;
    private int attackTicks;
    private int attackCooldown;

    private double speed;
    private double desX;
    private double desY;
    private int fireDropCounter = 0;
    private Tree targetTree;
    private int igniteTicks;
    private int age;
    private int tier = TIER_ONE;
    private boolean converting;
    private int hiddenTicks;
    private int frozenTicks;

    /**
     * Membuat instance destroyer tingkat 1 baru di posisi awal dengan tujuan jalan mengarah ke titik spawn.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param x      koordinat X awal destroyer
     * @param y      koordinat Y awal destroyer
     * @param radius radius tumbukan/klik destroyer
     * @param speed  kecepatan gerak destroyer per tick
     */
    public Destroyer(double x, double y, double radius, double speed) {
        super(x, y, radius);
        this.speed = speed;
        // Set tujuan awal sama dengan posisi spawn agar logika wander segera memilih target acak baru.
        this.desX = x;
        this.desY = y;
        this.targetTree = null;
        this.igniteTicks = 0;
    }

    /**
     * Mengambil umur destroyer dalam satuan tick sejak muncul (dipakai untuk spawn protection).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return umur destroyer dalam tick
     */
    public int getAge() {
        return this.age;
    }

    /**
     * Mengambil kecepatan gerak destroyer per tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return kecepatan gerak
     */
    public double getSpeed() {
        return this.speed;
    }

    /**
     * Mengambil koordinat X tujuan gerak destroyer saat ini.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat X tujuan
     */
    public double getDesX() {
        return this.desX;
    }

    /**
     * Mengambil koordinat Y tujuan gerak destroyer saat ini.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat Y tujuan
     */
    public double getDesY() {
        return this.desY;
    }

    /**
     * Mengambil penghitung jeda sejak pembakaran pohon terakhir dalam tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return nilai penghitung jeda pembakaran
     */
    public int getFireDropCounter() {
        return this.fireDropCounter;
    }

    /**
     * Mengambil progres durasi penyulutan api pada pohon target saat ini.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah tick penyulutan berjalan
     */
    public int getIgniteTicks() {
        return this.igniteTicks;
    }

    /**
     * Mengubah umur destroyer dalam satuan tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param age nilai umur baru
     */
    public void setAge(int age) {
        this.age = age;
    }

    /**
     * Mengubah kecepatan gerak destroyer per tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param speed kecepatan baru
     */
    public void setSpeed(double speed) {
        this.speed = speed;
    }

    /**
     * Mengubah koordinat X tujuan gerak destroyer.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param desX koordinat X tujuan baru
     */
    public void setDesX(double desX) {
        this.desX = desX;
    }

    /**
     * Mengubah koordinat Y tujuan gerak destroyer.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param desY koordinat Y tujuan baru
     */
    public void setDesY(double desY) {
        this.desY = desY;
    }

    /**
     * Mengambil pohon yang sedang dituju untuk dibakar.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return pohon target, atau {@code null} jika belum memiliki target
     */
    public Tree getTargetTree() {
        return this.targetTree;
    }

    /**
     * Mengubah pohon yang menjadi target pembakaran destroyer.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param targetTree pohon sasaran baru, atau {@code null} untuk mengosongkan
     */
    public void setTargetTree(Tree targetTree) {
        this.targetTree = targetTree;
    }

    /**
     * Mengubah nilai penghitung jeda pembakaran pohon.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param fireDropCounter nilai penghitung baru dalam tick
     */
    public void setFireDropCounter(int fireDropCounter) {
        this.fireDropCounter = fireDropCounter;
    }

    /**
     * Mengubah progres durasi penyulutan api pada pohon target.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param igniteTicks jumlah tick penyulutan baru
     */
    public void setIgniteTicks(int igniteTicks) {
        this.igniteTicks = igniteTicks;
    }

    /**
     * Mengambil sisa waktu beku destroyer dalam tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return sisa tick beku, 0 jika tidak beku
     */
    public int getFrozenTicks() {
        return this.frozenTicks;
    }

    /**
     * Mengubah sisa waktu beku destroyer.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param frozenTicks sisa tick beku
     */
    public void setFrozenTicks(int frozenTicks) {
        this.frozenTicks = frozenTicks;
    }

    /**
     * Mengambil tingkat destroyer.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@link #TIER_ONE} atau {@link #TIER_TWO}
     */
    public int getTier() {
        return this.tier;
    }

    /**
     * Mengubah tingkat destroyer.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param tier {@link #TIER_ONE} atau {@link #TIER_TWO}
     */
    public void setTier(int tier) {
        this.tier = tier;
    }

    /**
     * Menandai apakah destroyer sedang menjalani konversi ke tipe 2.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika sedang konversi
     */
    public boolean isConverting() {
        return this.converting;
    }

    /**
     * Mengubah status konversi destroyer.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param converting {@code true} untuk memulai konversi
     */
    public void setConverting(boolean converting) {
        this.converting = converting;
    }

    /**
     * Mengambil lama destroyer bersembunyi di bunker dalam tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah tick bersembunyi
     */
    public int getHiddenTicks() {
        return this.hiddenTicks;
    }

    /**
     * Mengubah lama destroyer bersembunyi di bunker.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param hiddenTicks jumlah tick bersembunyi
     */
    public void setHiddenTicks(int hiddenTicks) {
        this.hiddenTicks = hiddenTicks;
    }

    /**
     * Menandai apakah destroyer sedang tersembunyi di bunker sehingga tidak terlihat maupun dapat diklik.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika sedang konversi dan sudah tiba di bunker
     */
    public boolean isHidden() {
        return this.converting && this.hiddenTicks > 0;
    }

    /**
     * Mengambil sisa nyawa destroyer (hanya bermakna untuk tipe 2).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah nyawa
     */
    public int getHp() {
        return this.hp;
    }

    /**
     * Mengubah sisa nyawa destroyer.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param hp nyawa baru
     */
    public void setHp(int hp) {
        this.hp = hp;
    }

    /**
     * Mengambil jumlah pohon yang dibakar sejak serangan terakhir.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah pohon terbakar
     */
    public int getBurnCount() {
        return this.burnCount;
    }

    /**
     * Mengubah jumlah pohon yang dibakar sejak serangan terakhir.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param burnCount jumlah pohon terbakar
     */
    public void setBurnCount(int burnCount) {
        this.burnCount = burnCount;
    }

    /**
     * Mengambil warrior yang sedang dikejar dan diserang.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return warrior target, atau {@code null} jika tidak sedang menyerang
     */
    public EcoWarrior getAttackTarget() {
        return this.attackTarget;
    }

    /**
     * Mengubah warrior yang diserang.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param attackTarget warrior target, atau {@code null} untuk mengakhiri serangan
     */
    public void setAttackTarget(EcoWarrior attackTarget) {
        this.attackTarget = attackTarget;
    }

    /**
     * Mengambil lama serangan berlangsung dalam tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah tick sejak serangan dimulai
     */
    public int getAttackTicks() {
        return this.attackTicks;
    }

    /**
     * Mengubah lama serangan berlangsung.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param attackTicks jumlah tick sejak serangan dimulai
     */
    public void setAttackTicks(int attackTicks) {
        this.attackTicks = attackTicks;
    }

    /**
     * Mengambil sisa jeda antar pukulan dalam tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return sisa tick sebelum pukulan berikutnya
     */
    public int getAttackCooldown() {
        return this.attackCooldown;
    }

    /**
     * Mengubah sisa jeda antar pukulan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param attackCooldown sisa tick sebelum pukulan berikutnya
     */
    public void setAttackCooldown(int attackCooldown) {
        this.attackCooldown = attackCooldown;
    }
}
