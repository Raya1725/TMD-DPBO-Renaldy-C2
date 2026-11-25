package model;

public class Bullet extends GameObject {
    private double speed;
    private GameObject target;

    public Bullet(double x, double y, double radius, double speed, GameObject target){
        super(x, y, radius);
        this.speed = speed;
        this.target = target;
    }

    public double getSpeed(){
        return this.speed;
    }
    public GameObject getTarget(){
        return this.target;
    }
    public void setSpeed(double speed){
        this.speed = speed;
    }
    public void setTarget(GameObject target){
        this.target = target;
    }
}
