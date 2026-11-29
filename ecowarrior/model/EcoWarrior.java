package model;

public class EcoWarrior extends GameObject{
    private double speed;
    private GameObject target;
    private int cooldown;
    private int extinguishedTicks;

    public EcoWarrior(double x, double y, double radius, double speed){
        super(x, y, radius);
        this.speed = speed;
        this.extinguishedTicks = 0;
    }

    public double getSpeed(){
        return this.speed;
    }
    public GameObject getTarget(){
        return this.target;
    }
    public int getCooldown(){
        return this.cooldown;
    }
    public int getExtinguishedTicks(){
        return this.extinguishedTicks;
    }
    public void setExtinguishedTicks(int extinguishedTicks){
        this.extinguishedTicks = extinguishedTicks;
    }
    public void setSpeed(double speed){
        this.speed = speed;
    }
    public void setTarget(GameObject target){
        this.target = target;
    }
    public void setCooldown(int cooldown){
        this.cooldown = cooldown;
    }
}
