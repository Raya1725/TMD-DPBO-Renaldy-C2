package model;

public class Field extends GameObject{
    private FieldState state;
    private int burnTicks;
    private boolean hasTree;
    private int shieldTicks;

    public Field(double x, double y, double radius){
        super(x, y, radius);
        this.hasTree = false;
        this.state = FieldState.HEALTHY;
        this.burnTicks = 0;
    }

    public FieldState getState(){
        return this.state;
    }

    public int getBurnTicks() {
        return burnTicks;
    }
    public boolean getHasTree(){
        return this.hasTree;
    }

    public void setState(FieldState state){
        this.state = state;
    }
    public void setBurnTicks(int burnTicks){
        this.burnTicks = burnTicks;
    }
    public void setHasTree(boolean hasTree){
        this.hasTree = hasTree;
    }
    /**
     * Mengambil sisa waktu pelindung field dalam tick.
     * @return sisa tick pelindung, 0 jika tidak berpelindung
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public int getShieldTicks(){
        return this.shieldTicks;
    }

    /**
     * Mengubah sisa waktu pelindung field.
     * @param shieldTicks sisa tick pelindung
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public void setShieldTicks(int shieldTicks){
        this.shieldTicks = shieldTicks;
    }
}
