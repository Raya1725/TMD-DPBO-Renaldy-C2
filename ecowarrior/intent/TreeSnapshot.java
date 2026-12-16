package intent;

public final class TreeSnapshot {
    private final double x;
    private final double y;
    private final int variant;
    private final int fieldIndex;

    public TreeSnapshot(double x, double y, int variant, int fieldIndex){
        this.x = x;
        this.y = y;
        this.variant = variant;
        this.fieldIndex = fieldIndex;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getVariant() {
        return variant;
    }

    public int getFieldIndex() {
        return fieldIndex;
    }
}
