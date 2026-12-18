package intent;

/**
 * Salinan data (snapshot) entitas EcoWarrior untuk kebutuhan penggambaran pada lapisan tampilan.
 *
 * <p>Menyimpan posisi, target, progres aksi (memadamkan, menanam, memasang pelindung),
 * rasio nyawa, efek terkena serangan, status istirahat di bunker, serta penanda khusus
 * saat menyemprot api tanpa mengekspos objek model langsung.
 */
public final class EcowarriorSnapshot {
    private final double x;
    private final double y;
    private final double radius;
    private final int cooldown;
    private final int extinguishedTicks;
    private final boolean hasTarget;
    private final double targetX;
    // Tidak ditandai final karena durasi total aksi dapat disesuaikan lewat setter.
    private int actionDuration;
    private final double hpRatio;
    private final boolean hurt;
    private final boolean hidden;
    private final boolean extinguishing;

    /**
     * Membuat snapshot lengkap kondisi satu EcoWarrior untuk dirender pada satu frame
     * dengan status {@code extinguishing} default {@code false}.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param x                 koordinat X warrior
     * @param y                 koordinat Y warrior
     * @param radius            radius ukuran warrior
     * @param cooldown          sisa jeda tembakan warrior dalam tick
     * @param extinguishedTicks progres aksi aktif (memadamkan/menanam/pelindung) dalam tick
     * @param hasTarget         {@code true} jika warrior sedang memiliki target tugas
     * @param targetX           koordinat X target aktif warrior
     * @param actionDuration    total durasi tick untuk menyelesaikan aksi aktif saat ini
     * @param hpRatio           rasio sisa nyawa terhadap nyawa maksimum (0.0 sampai 1.0)
     * @param hurt              {@code true} jika warrior sedang dalam efek kilatan terkena serangan
     * @param hidden            {@code true} jika warrior sedang beristirahat di dalam bunker
     */
    public EcowarriorSnapshot(double x, double y, double radius, int cooldown, int extinguishedTicks,
                              boolean hasTarget, double targetX, int actionDuration,
                              double hpRatio, boolean hurt, boolean hidden) {
        this(x, y, radius, cooldown, extinguishedTicks, hasTarget, targetX, actionDuration,
                hpRatio, hurt, hidden, false);
    }

    /**
     * Membuat snapshot lengkap kondisi satu EcoWarrior termasuk status memadamkan api
     * untuk dirender pada satu frame.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param x                 koordinat X warrior
     * @param y                 koordinat Y warrior
     * @param radius            radius ukuran warrior
     * @param cooldown          sisa jeda tembakan warrior dalam tick
     * @param extinguishedTicks progres aksi aktif (memadamkan/menanam/pelindung) dalam tick
     * @param hasTarget         {@code true} jika warrior sedang memiliki target tugas
     * @param targetX           koordinat X target aktif warrior
     * @param actionDuration    total durasi tick untuk menyelesaikan aksi aktif saat ini
     * @param hpRatio           rasio sisa nyawa terhadap nyawa maksimum (0.0 sampai 1.0)
     * @param hurt              {@code true} jika warrior sedang dalam efek kilatan terkena serangan
     * @param hidden            {@code true} jika warrior sedang beristirahat di dalam bunker
     * @param extinguishing     {@code true} jika warrior sedang menyemprot api di petak lahan
     */
    public EcowarriorSnapshot(double x, double y, double radius, int cooldown, int extinguishedTicks,
                              boolean hasTarget, double targetX, int actionDuration,
                              double hpRatio, boolean hurt, boolean hidden, boolean extinguishing) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.cooldown = cooldown;
        this.extinguishedTicks = extinguishedTicks;
        this.hasTarget = hasTarget;
        this.targetX = targetX;
        this.actionDuration = actionDuration;
        this.hpRatio = hpRatio;
        this.hurt = hurt;
        this.hidden = hidden;
        this.extinguishing = extinguishing;
    }

    /**
     * Menandai apakah warrior sedang menyemprot api di petak lahan
     * (tidak termasuk aksi menanam bibit maupun memasang pelindung).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika sedang memadamkan api
     */
    public boolean isExtinguishing() {
        return extinguishing;
    }

    /**
     * Mengambil perbandingan nyawa warrior terhadap nyawa penuh.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return nilai 0.0 sampai 1.0
     */
    public double getHpRatio() {
        return hpRatio;
    }

    /**
     * Menandai apakah warrior baru saja terkena serangan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika sedang kilatan terkena serangan
     */
    public boolean isHurt() {
        return hurt;
    }

    /**
     * Menandai apakah warrior sedang beristirahat di bunker.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika tidak perlu digambar
     */
    public boolean isHidden() {
        return hidden;
    }

    /**
     * Mengambil koordinat X warrior saat snapshot dibuat.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat X
     */
    public double getX() {
        return x;
    }

    /**
     * Mengambil koordinat Y warrior saat snapshot dibuat.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat Y
     */
    public double getY() {
        return y;
    }

    /**
     * Mengambil radius ukuran warrior.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return radius warrior
     */
    public double getRadius() {
        return radius;
    }

    /**
     * Mengambil sisa waktu jeda tembakan warrior.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return sisa tick cooldown
     */
    public int getCooldown() {
        return cooldown;
    }

    /**
     * Mengambil jumlah tick progres aksi yang sudah berjalan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah tick progres aksi
     */
    public int getExtinguishedTicks() {
        return extinguishedTicks;
    }

    /**
     * Memeriksa apakah warrior sedang memiliki target tugas.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika memiliki target aktif
     */
    public boolean isHasTarget() {
        return hasTarget;
    }

    /**
     * Mengambil koordinat X dari target aktif warrior.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat X target
     */
    public double getTargetX() {
        return targetX;
    }

    /**
     * Mengambil total durasi tick yang dibutuhkan untuk menyelesaikan aksi aktif (acuan bilah progres).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return total durasi aksi dalam tick
     */
    public int getActionDuration() {
        return actionDuration;
    }

    /**
     * Mengubah nilai total durasi aksi dalam tick pada snapshot.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param actionDuration durasi aksi baru dalam tick
     */
    public void setActionDuration(int actionDuration) {
        this.actionDuration = actionDuration;
    }
}