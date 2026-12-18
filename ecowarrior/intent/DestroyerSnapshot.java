package intent;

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

    public DestroyerSnapshot(double x, double y, double radius, int igniteTicks, double desX, int age, boolean frozen, boolean tierTwo, boolean hidden, double hpRatio, boolean attacking){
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
     * @return nilai 0.0 sampai 1.0
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public double getHpRatio() {
        return hpRatio;
    }

    /**
     * Menandai apakah destroyer baru saja memukul warrior.
     * @return true jika sedang animasi serang
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public boolean isAttacking() {
        return attacking;
    }

    /**
     * Menandai apakah destroyer yang difoto sedang beku.
     * @return true jika beku
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public boolean isFrozen() {
        return frozen;
    }
    /**
     * Menandai apakah destroyer yang difoto bertipe 2.
     * @return true jika tipe 2
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public boolean isTierTwo() {
        return tierTwo;
    }

    /**
     * Menandai apakah destroyer yang difoto sedang bersembunyi di bunker.
     * @return true jika tersembunyi
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public boolean isHidden() {
        return hidden;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getRadius() {
        return radius;
    }

    public int getIgniteTicks() {
        return igniteTicks;
    }

    public double getDesX() {
        return desX;
    }

    public int getAge() {
        return age;
    }
}
