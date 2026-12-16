package intent;

public class TachievementRow {
    private final String username;
    private final int destroyer;
    private final int fire;
    private final int achievement;

    public TachievementRow(String username, int destroyer, int fire, int achievement){
        this.username = username;
        this.destroyer = destroyer;
        this.fire = fire;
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
}
