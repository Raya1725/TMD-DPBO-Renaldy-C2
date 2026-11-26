//Saya Renaldy Heryana sebagai manusia yang berTuhan, saya mengerjakan evaluasi
//Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
//Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
//yang telah dispesifikasikan. Aamiin.

import intent.*;
import model.*;
import javax.swing.JFrame;
import view.*;
import java.util.function.Consumer;

public class Main {

//    private static void runTicks(GameReducer R, GameState S, int n){
//        for(int i = 0; i < n; i++){
//            R.reduce(S, new GameIntent(GameIntentType.TICK));
//        }
//    }
//    private static void tesPlayBaru(){
//        TachievementState S = new TachievementState();
//        TachievementReducer R = new TachievementReducer();
//        R.reduce(S, new TachievementIntent(TachievementIntentType.PLAY, "tes_a"));
//        System.out.println("canPlay: " + S.getCanPlay());
//        System.out.println("error: " + S.getError());
//        System.out.println("username: " + S.getUsername());
//    }
//
//    private static void tesSave(){
//        TachievementState S = new TachievementState();
//        TachievementReducer R = new TachievementReducer();
//        R.reduce(S, new TachievementIntent(TachievementIntentType.SAVE_HASIL, "MEI", 1, 1));
//        System.out.println(S.getError());
//        for(Tachievement t : S.getData()){
//            if(t.getUsername().equals("MEI")){
//                System.out.println(t.getUsername());
//                System.out.println(t.getDestroyer());
//                System.out.println(t.getFire());
//                System.out.println(t.getAchievement());
//            }
//        }
//    }

    private static void tesTampilan(){
        GameState currentState = new GameState();
        currentState.getFields().get(0).setState(FieldState.BURNING);
        currentState.getFields().get(1).setState(FieldState.BURNT);
        JFrame frame = new JFrame("Tes Tampilan");
        Destroyer dBaru = new Destroyer(400, 300, GameReducer.getDestroyerRadius(), GameReducer.getDestroyerSpeed());
        currentState.getDestroyers().add(dBaru);
        EcoWarrior wBaru = new EcoWarrior(200, 300, GameReducer.getEcoRadius(), GameReducer.getEcoSpeed());
        currentState.getEcoWarriors().add(wBaru);
        Bullet bBaru = new Bullet(300, 300, GamePanel.getBulletDrawRadius(), GameReducer.getBulletSpeed(), dBaru);
        currentState.getBullets().add(bBaru);
        currentState.setDestroyerDefeated(3);
        currentState.setFireExtinguished(5);
        Consumer<GameIntent> pencetakIntent = gameIntent -> System.out.println(gameIntent.getType() + " " + gameIntent.getX() + " " + gameIntent.getY());
        GamePanel panel = new GamePanel(currentState, new Object(), pencetakIntent);
        frame.add(panel);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    private static void tesGameWindow(){
        new GameWindow("tes_c");
    }

    public static void main(String[] args) throws InterruptedException{
        tesTampilan();
        tesGameWindow();
    }
}