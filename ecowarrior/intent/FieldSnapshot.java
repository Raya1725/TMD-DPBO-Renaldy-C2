package intent;

public final class FieldSnapshot {
    private final double x;
    private final double y;
    private final FieldStatus status;
    private final boolean hasTree;
    private final int burnTicks;
    private final boolean shielded;

    public FieldSnapshot(double x, double y, FieldStatus status, boolean hasTree, int burnTicks, boolean shielded){
        this.x = x;
        this.y = y;
        this.status = status;
        this.hasTree = hasTree;
        this.burnTicks = burnTicks;
        this.shielded = shielded;
    }

    /**
     * Menandai apakah field yang difoto sedang berpelindung.
     * @return true jika berpelindung
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public boolean isShielded() {
        return shielded;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public FieldStatus getStatus() {
        return status;
    }

    public boolean isHasTree() {
        return hasTree;
    }

    public int getBurnTicks() {
        return burnTicks;
    }
}
