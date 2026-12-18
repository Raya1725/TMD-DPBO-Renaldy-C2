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

    public DestroyerSnapshot(double x, double y, double radius, int igniteTicks, double desX, int age, boolean frozen, boolean tierTwo, boolean hidden){
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.igniteTicks = igniteTicks;
        this.desX = desX;
        this.age = age;
        this.frozen = frozen;
        this.tierTwo = tierTwo;
        this.hidden = hidden;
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
