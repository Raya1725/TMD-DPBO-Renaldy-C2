package model;

public class Field extends GameObject{
    private FieldState state;
    private int burnTicks;

    public Field(double x, double y, double radius){
        super(x, y, radius);
        this.state = FieldState.HEALTHY;
        this.burnTicks = 0;
    }

    public FieldState getState(){
        return this.state;
    }

    public int getBurnTicks() {
        return burnTicks;
    }

    public void setState(FieldState state){
        this.state = state;
    }
    public void setBurnTicks(int burnTicks){
        this.burnTicks = burnTicks;
    }
}
