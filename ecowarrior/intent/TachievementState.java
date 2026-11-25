package intent;

import model.Tachievement;

import java.util.ArrayList;

public class TachievementState {
    private ArrayList<Tachievement> data;
    private String error;
    private boolean canPlay;
    private String username;

    public TachievementState(){
        this.data = new ArrayList<>();
        this.error = null;
        this.canPlay = false;
        this.username = null;
    }

    public ArrayList<Tachievement> getData(){
        return this.data;
    }

    public String getError(){
        return this.error;
    }

    public boolean getCanPlay(){
        return this.canPlay;
    }

    public String getUsername(){
        return this.username;
    }

    public void setData(ArrayList<Tachievement> data){
        this.data = data;
    }
    public void setError(String error){
        this.error = error;
    }
    public void setCanPlay(boolean canPlay){
        this.canPlay = canPlay;
    }
    public void setUsername(String username){
        this.username = username;
    }
}
