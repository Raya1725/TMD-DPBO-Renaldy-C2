package intent;

public class TachievementIntent {
    private TachievementIntentType type;
    private String username;
    private int destroyer;
    private int fire;
    private int achievement;

    public TachievementIntent(){

    }
    public TachievementIntent(TachievementIntentType type){
        this.type = type;
    }
    public TachievementIntent(TachievementIntentType type, String username){
        this.type = type;
        this.username = username;
    }
    public TachievementIntent(TachievementIntentType type, String username, int destroyer, int fire){
        this.type = type;
        this.username = username;
        this.destroyer = destroyer;
        this.fire = fire;
    }
    public TachievementIntent(TachievementIntentType type, String username, int destroyer, int fire, int achievement){
        this.type = type;
        this.username = username;
        this.destroyer = destroyer;
        this.fire = fire;
        this.achievement = achievement;
    }

    public TachievementIntentType getType(){
        return this.type;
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
}
