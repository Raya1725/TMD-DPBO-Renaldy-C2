package intent;

public final class EcowarriorSnapshot {
    private final double x;
    private final double y;
    private final double radius;
    private final int cooldown;
    private final int extinguishedTicks;
    private final boolean hasTarget;
    private final double targetX;
    private int actionDuration;
    private final double hpRatio;
    private final boolean hurt;
    private final boolean hidden;

    public EcowarriorSnapshot(double x, double y, double radius, int cooldown, int extinguishedTicks, boolean hasTarget, double targetX, int actionDuration, double hpRatio, boolean hurt, boolean hidden){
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
    }

    /**
     * Mengambil perbandingan nyawa warrior terhadap nyawa penuh.
     * @return nilai 0.0 sampai 1.0
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public double getHpRatio() {
        return hpRatio;
    }

    /**
     * Menandai apakah warrior baru saja terkena serangan.
     * @return true jika sedang kilatan terkena serangan
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public boolean isHurt() {
        return hurt;
    }

    /**
     * Menandai apakah warrior sedang beristirahat di bunker.
     * @return true jika tidak perlu digambar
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

    public int getCooldown() {
        return cooldown;
    }

    public int getExtinguishedTicks() {
        return extinguishedTicks;
    }

    public boolean isHasTarget() {
        return hasTarget;
    }

    public double getTargetX() {
        return targetX;
    }

    public int getActionDuration() {
        return actionDuration;
    }

    public void setActionDuration(int actionDuration) {
        this.actionDuration = actionDuration;
    }
}
