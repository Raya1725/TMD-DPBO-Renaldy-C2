package model;

public class EcoWarrior extends GameObject{
    private double speed;
    private GameObject target;
    private int cooldown;
    private int extinguishedTicks;
    private boolean planting;
    private boolean shielding;
    public static final int MAX_HP = 3;
    private int hp = MAX_HP;
    private int restTicks;
    private int hitFlashTicks;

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
    /**
     * Menandai apakah target warrior ini adalah field untuk dipasangi pelindung.
     * @return true jika warrior bertugas memasang pelindung
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public boolean isShielding(){
        return this.shielding;
    }

    /**
     * Mengubah tugas warrior menjadi memasang pelindung atau bukan.
     * @param shielding true jika bertugas memasang pelindung
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public void setShielding(boolean shielding){
        this.shielding = shielding;
    }
    /**
     * Mengambil sisa nyawa warrior.
     * @return jumlah nyawa
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public int getHp(){
        return this.hp;
    }

    /**
     * Mengubah sisa nyawa warrior.
     * @param hp nyawa baru
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public void setHp(int hp){
        this.hp = hp;
    }

    /**
     * Mengambil lama warrior beristirahat di bunker dalam tick.
     * @return jumlah tick istirahat, 0 jika belum tiba di bunker
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public int getRestTicks(){
        return this.restTicks;
    }

    /**
     * Mengubah lama warrior beristirahat di bunker.
     * @param restTicks jumlah tick istirahat
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public void setRestTicks(int restTicks){
        this.restTicks = restTicks;
    }

    /**
     * Mengambil sisa waktu kilatan tanda terkena serangan.
     * @return sisa tick kilatan
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public int getHitFlashTicks(){
        return this.hitFlashTicks;
    }

    /**
     * Mengubah sisa waktu kilatan tanda terkena serangan.
     * @param hitFlashTicks sisa tick kilatan
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public void setHitFlashTicks(int hitFlashTicks){
        this.hitFlashTicks = hitFlashTicks;
    }

    /**
     * Menandai apakah warrior sedang mundur ke bunker karena nyawa habis.
     * @return true jika nyawa 0 atau kurang
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public boolean isRetreating(){
        return this.hp <= 0;
    }

    /**
     * Menandai apakah warrior sudah tiba dan beristirahat di bunker.
     * @return true jika sedang beristirahat
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public boolean isResting(){
        return this.restTicks > 0;
    }
}
