package model;

public class EcoWarrior extends GameObject{
    private double speed;
    private GameObject target;
    private int cooldown;
    private int extinguishedTick;

    public EcoWarrior(double x, double y, double radius, double speed){
        super(x, y, radius);
        this.speed = speed;
        this.extinguishedTick = 0;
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
    public int getExtinguishedTick(){
        return this.extinguishedTick;
    }
    public void setExtinguishedTick(int extinguishedTick){
        this.extinguishedTick = extinguishedTick;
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
