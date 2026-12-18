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

    public EcowarriorSnapshot(double x, double y, double radius, int cooldown, int extinguishedTicks, boolean hasTarget, double targetX, int actionDuration){
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.cooldown = cooldown;
        this.extinguishedTicks = extinguishedTicks;
        this.hasTarget = hasTarget;
        this.targetX = targetX;
        this.actionDuration = actionDuration;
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
