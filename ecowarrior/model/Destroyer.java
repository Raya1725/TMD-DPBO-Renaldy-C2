package model;

public class Destroyer extends GameObject {

    private double speed;
    private double desX;
    private double desY;
    private int fireDropCounter = 0;
    private Tree targetTree;
    private int igniteTicks;
    private int age;
    private int frozenTicks;

    public Destroyer(double x, double y, double radius, double speed){
        super(x, y, radius);
        this.speed = speed;
        this.desX = x;
        this.desY = y;
        this.targetTree = null;
        this.igniteTicks = 0;
    }

    public int getAge(){
        return this.age;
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
    public int getIgniteTicks(){
        return this.igniteTicks;
    }
    public void setAge(int age){
        this.age = age;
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
    public void setIgniteTicks(int igniteTicks){
        this.igniteTicks = igniteTicks;
    }
    /**
     * Mengambil sisa waktu beku destroyer dalam tick.
     * @return sisa tick beku, 0 jika tidak beku
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public int getFrozenTicks(){
        return this.frozenTicks;
    }

    /**
     * Mengubah sisa waktu beku destroyer.
     * @param frozenTicks sisa tick beku
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public void setFrozenTicks(int frozenTicks){
        this.frozenTicks = frozenTicks;
    }
}
