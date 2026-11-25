//Saya Renaldy Heryana sebagai manusia yang berTuhan, saya mengerjakan evaluasi
//Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
//Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
//yang telah dispesifikasikan. Aamiin.

import intent.*;

public class Main {

    public static void main(String[] args) {
        GameState S = new GameState();
        GameReducer R = new GameReducer();
        R.reduce(S, new GameIntent(GameIntentType.TICK));
        for (int i = 0; i < 59; i++) {
            R.reduce(S, new GameIntent(GameIntentType.TICK));
        }
        System.out.println(S.getDestroyers().size());
    }
}