package intent;

public final class DestroyerSnapshot {
    private final double x;
    private final double y;
    private final double radius;
    private final int igniteTicks;
    private final double desX;
    private final int age;
    private final boolean frozen;

    public DestroyerSnapshot(double x, double y, double radius, int igniteTicks, double desX, int age, boolean frozen){
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.igniteTicks = igniteTicks;
        this.desX = desX;
        this.age = age;
        this.frozen = frozen;
    }

    /**
     * Menandai apakah destroyer yang difoto sedang beku.
     * @return true jika beku
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public boolean isFrozen() {
        return frozen;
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
