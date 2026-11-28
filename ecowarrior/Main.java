//Saya Renaldy Heryana sebagai manusia yang berTuhan, saya mengerjakan evaluasi
//Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
//Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
//yang telah dispesifikasikan. Aamiin.

import javax.swing.SwingUtilities;

import intent.GameState;
import view.AudioPlayer;
import view.StartMenu;

public class Main {

    public static void main(String[] args) {
        AudioPlayer audio = new AudioPlayer("assets/backsound.wav");
        SwingUtilities.invokeLater(() -> {
            StartMenu menu = new StartMenu(audio);
            menu.showMenu();
        });
    }
}