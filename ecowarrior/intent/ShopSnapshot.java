package intent;

public final class ShopSnapshot {
    private final double x;
    private final double y;
    private final int age;
    private final double radius;

    public ShopSnapshot(double x, double y, double radius, int age){
        this.x = x;
        this.y = y;
        this.age = age;
        this.radius = radius;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getAge() {
        return age;
    }


    public double getRadius() {
        return radius;
    }
}
