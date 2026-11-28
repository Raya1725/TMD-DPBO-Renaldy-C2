package model;

public class Destroyer extends GameObject {

    private double speed;
    private double desX;
    private double desY;
    private int fireDropCounter = 0;
    private Tree targetTree;

    public Destroyer(double x, double y, double radius, double speed){
        super(x, y, radius);
        this.speed = speed;
        this.desX = x;
        this.desY = y;
        this.targetTree = null;
    }

    public double getSpeed(){
        return this.speed;
    }
    public double getDesX(){
        return this.desX;
    }
    public double getDesY(){
        return this.desY;
    }
    public int getFireDropCounter(){
        return this.fireDropCounter;
    }
    public void setSpeed(double speed){
        this.speed = speed;
    }
    public void setDesX(double desX){
        this.desX = desX;
    }
    public void setDesY(double desY){
        this.desY = desY;
    }
    public Tree getTargetTree(){
        return this.targetTree;
    }
    public void setTargetTree(Tree targetTree){
        this.targetTree = targetTree;
    }
    public void setFireDropCounter(int fireDropCounter){
        this.fireDropCounter = fireDropCounter;
    }
}
