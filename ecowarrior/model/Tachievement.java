package model;


public class Tachievement {
    private static final int BOBOT_DESTROYER = 2;
    private static final int BOBOT_FIRE = 1;

    private String username;
    private int destroyer;
    private int fire;
    private int achievement;

    public Tachievement(){

    }

    public Tachievement(String username, int destroyer, int fire, int achievement){
        this.username = username;
        this.destroyer = destroyer;
        this.fire = fire;
        this.achievement = achievement;
    }

    public void setUsername(String username){
        this.username = username;
    }
    public void setDestroyer(int destroyer){
        this.destroyer = destroyer;
    }
    public void setFire(int fire){
        this.fire = fire;
    }
    public void setAchievement(int achievement){
        this.achievement = achievement;
    }

    public String getUsername(){
        return this.username;
    }
    public int getDestroyer(){
        return this.destroyer;
    }
    public int getFire(){
        return this.fire;
    }
    public int getAchievement(){
        return this.achievement;
    }

    public static int hitungAchievement(int destroyer, int fire){
        int jumlahDestroyer = destroyer * BOBOT_DESTROYER;
        int jumlahFire = fire * BOBOT_FIRE;

        return jumlahDestroyer + jumlahFire;
    }

}
