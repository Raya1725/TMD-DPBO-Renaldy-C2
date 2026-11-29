package model;

public class GameObject {
    private double x;
    private double y;
    private double  radius;
    private boolean alive = true;

    public GameObject(){
    }

    public GameObject(double x, double y, double radius){
        this.x = x;
        this.y = y;
        this.radius = radius;
    }

    public double distanceTo(double x, double y){
        double deltaX = x - this.x;
        double deltaY = y - this.y;
        deltaX = Math.pow(deltaX, 2);
        deltaY = Math.pow(deltaY, 2);

        return Math.sqrt(deltaX +  deltaY);
    }

    public void moveToward(double x,  double y, double speed){
        double dX = x - this.x;
        double dY = y - this.y;
        double distance = distanceTo(x, y);
        if(distance <= speed){
            this.x = x;
            this.y = y;
        }
        else{
            this.x += dX / distance * speed;
            this.y += dY / distance * speed;
        }
    }

    public double getX(){
        return this.x;
    }
    public double getY(){
        return this.y;
    }
    public double getRadius(){
        return this.radius;
    }
    public boolean isAlive(){
        return this.alive;
    }
    public void setX(double x){
        this.x = x;
    }
    public void setY(double y){
        this.y = y;
    }
    public void setRadius(double radius){
        this.radius = radius;
    }
    public void setAlive(boolean alive){
        this.alive = alive;
    }
}
