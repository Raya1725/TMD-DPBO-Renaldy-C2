package intent;

public final class TreeSnapshot {
    private final double x;
    private final double y;
    private final int variant;
    private final int fieldIndex;
    private final boolean sapling;

    public TreeSnapshot(double x, double y, int variant, int fieldIndex, boolean sapling){
        this.x = x;
        this.y = y;
        this.variant = variant;
        this.fieldIndex = fieldIndex;
        this.sapling = sapling;
    }

    /**
     * Menandai apakah pohon yang difoto masih bibit.
     * @return true jika bibit
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public boolean isSapling() {
        return sapling;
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
