package model;

public class Destroyer extends GameObject {
    public static final int TIER_ONE = 1;
    public static final int TIER_TWO = 2;
    public static final int TIER_TWO_MAX_HP = 5;
    private int hp = 1;
    private int burnCount;
    private EcoWarrior attackTarget;
    private int attackTicks;
    private int attackCooldown;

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
    /**
     * Mengambil sisa nyawa destroyer (hanya bermakna untuk tipe 2).
     * @return jumlah nyawa
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public int getHp(){
        return this.hp;
    }

    /**
     * Mengubah sisa nyawa destroyer.
     * @param hp nyawa baru
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public void setHp(int hp){
        this.hp = hp;
    }

    /**
     * Mengambil jumlah pohon yang dibakar sejak serangan terakhir.
     * @return jumlah pohon terbakar
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public int getBurnCount(){
        return this.burnCount;
    }

    /**
     * Mengubah jumlah pohon yang dibakar sejak serangan terakhir.
     * @param burnCount jumlah pohon terbakar
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public void setBurnCount(int burnCount){
        this.burnCount = burnCount;
    }

    /**
     * Mengambil warrior yang sedang dikejar dan diserang.
     * @return warrior target, null jika tidak sedang menyerang
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public EcoWarrior getAttackTarget(){
        return this.attackTarget;
    }

    /**
     * Mengubah warrior yang diserang.
     * @param attackTarget warrior target, null untuk mengakhiri serangan
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public void setAttackTarget(EcoWarrior attackTarget){
        this.attackTarget = attackTarget;
    }

    /**
     * Mengambil lama serangan berlangsung dalam tick.
     * @return jumlah tick sejak serangan dimulai
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public int getAttackTicks(){
        return this.attackTicks;
    }

    /**
     * Mengubah lama serangan berlangsung.
     * @param attackTicks jumlah tick sejak serangan dimulai
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public void setAttackTicks(int attackTicks){
        this.attackTicks = attackTicks;
    }

    /**
     * Mengambil sisa jeda antar pukulan dalam tick.
     * @return sisa tick sebelum pukulan berikutnya
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public int getAttackCooldown(){
        return this.attackCooldown;
    }

    /**
     * Mengubah sisa jeda antar pukulan.
     * @param attackCooldown sisa tick sebelum pukulan berikutnya
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public void setAttackCooldown(int attackCooldown){
        this.attackCooldown = attackCooldown;
    }
}
