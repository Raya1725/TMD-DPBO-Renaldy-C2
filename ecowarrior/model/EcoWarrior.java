package model;

public class EcoWarrior extends GameObject{
    private double speed;
    private GameObject target;
    private int cooldown;

    public EcoWarrior(double x, double y, double radius, double speed){
        super(x, y, radius);
        this.speed = speed;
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
