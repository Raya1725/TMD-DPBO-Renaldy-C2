package model;

public class Destroyer extends GameObject {
    public static final int TIER_ONE = 1;
    public static final int TIER_TWO = 2;

    private double speed;
    private double desX;
    private double desY;
    private int fireDropCounter = 0;
    private Tree targetTree;
    private int igniteTicks;
    private int age;
    private int tier = TIER_ONE;
    private boolean converting;
    private int hiddenTicks;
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
    /**
     * Mengambil tingkat destroyer.
     * @return TIER_ONE atau TIER_TWO
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public int getTier(){
        return this.tier;
    }

    /**
     * Mengubah tingkat destroyer.
     * @param tier TIER_ONE atau TIER_TWO
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public void setTier(int tier){
        this.tier = tier;
    }

    /**
     * Menandai apakah destroyer sedang menjalani konversi ke tipe 2.
     * @return true jika sedang konversi
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public boolean isConverting(){
        return this.converting;
    }

    /**
     * Mengubah status konversi destroyer.
     * @param converting true untuk memulai konversi
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public void setConverting(boolean converting){
        this.converting = converting;
    }

    /**
     * Mengambil lama destroyer bersembunyi di bunker dalam tick.
     * @return jumlah tick bersembunyi
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public int getHiddenTicks(){
        return this.hiddenTicks;
    }

    /**
     * Mengubah lama destroyer bersembunyi di bunker.
     * @param hiddenTicks jumlah tick bersembunyi
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public void setHiddenTicks(int hiddenTicks){
        this.hiddenTicks = hiddenTicks;
    }

    /**
     * Menandai apakah destroyer sedang tersembunyi di bunker.
     * @return true jika sedang konversi dan sudah tiba di bunker
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public boolean isHidden(){
        return this.converting && this.hiddenTicks > 0;
    }
}
