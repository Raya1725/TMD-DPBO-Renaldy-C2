//Saya Renaldy Heryana sebagai manusia yang berTuhan, saya mengerjakan evaluasi
//Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
//Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
//yang telah dispesifikasikan. Aamiin.

import intent.*;
import model.*;

public class Main {

    private static void runTicks(GameReducer R, GameState S, int n){
        for(int i = 0; i < n; i++){
            R.reduce(S, new GameIntent(GameIntentType.TICK));
        }
    }
    private static void tesPlayBaru(){
        TachievementState S = new TachievementState();
        TachievementReducer R = new TachievementReducer();
        R.reduce(S, new TachievementIntent(TachievementIntentType.PLAY, "tes_a"));
        System.out.println("canPlay: " + S.getCanPlay());
        System.out.println("error: " + S.getError());
        System.out.println("username: " + S.getUsername());
    }

    private static void tesSave(){
        TachievementState S = new TachievementState();
        TachievementReducer R = new TachievementReducer();
        R.reduce(S, new TachievementIntent(TachievementIntentType.SAVE_HASIL, "MEI", 1, 1));
        System.out.println(S.getError());
        for(Tachievement t : S.getData()){
            if(t.getUsername().equals("MEI")){
                System.out.println(t.getUsername());
                System.out.println(t.getDestroyer());
                System.out.println(t.getFire());
                System.out.println(t.getAchievement());
            }
        }
    }

    public static void main(String[] args) throws InterruptedException{
        TachievementState S = new TachievementState();
        TachievementReducer R = new TachievementReducer();
        for(int i = 0; i < 10; i++){
            R.reduce(S, new TachievementIntent(TachievementIntentType.LOAD_TACHIEVEMENT));
        }
        System.out.println("selesai load, cek processlist sekarang");
        Thread.sleep(30000);
    }
}