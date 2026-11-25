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
        double selisihX = x - this.x;
        double selisihY = y - this.y;
        selisihX = Math.pow(selisihX, 2);
        selisihY = Math.pow(selisihY, 2);

        return Math.sqrt(selisihX +  selisihY);
    }

    public void moveToward(double x,  double y, double speed){
        double dX = x - this.x;
        double dY = y - this.y;
        double jarak = distanceTo(x, y);
        if(jarak <= speed){
            this.x = x;
            this.y = y;
        }
        else{
            this.x += dX / jarak * speed;
            this.y += dY / jarak * speed;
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
    public boolean getAlive(){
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
