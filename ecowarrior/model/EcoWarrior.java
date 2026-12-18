package model;

public class EcoWarrior extends GameObject{
    private double speed;
    private GameObject target;
    private int cooldown;
    private int extinguishedTicks;
    private boolean planting;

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
    /**
     * Menandai apakah target warrior ini adalah field untuk ditanami.
     * @return true jika warrior sedang bertugas menanam
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public boolean isPlanting(){
        return this.planting;
    }

    /**
     * Mengubah jenis tugas warrior antara menanam dan memadamkan.
     * @param planting true jika bertugas menanam
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public void setPlanting(boolean planting){
        this.planting = planting;
    }
}
