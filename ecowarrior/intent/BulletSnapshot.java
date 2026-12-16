package intent;

public final class BulletSnapshot {
    private final double x;
    private final double y;
    private final double radius;

    public BulletSnapshot(double x, double y, double radius){
        this.x = x;
        this.y = y;
        this.radius = radius;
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
}
