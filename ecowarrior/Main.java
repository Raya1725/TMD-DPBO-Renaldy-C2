//Saya Renaldy Heryana sebagai manusia yang berTuhan, saya mengerjakan evaluasi
//Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
//Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
//yang telah dispesifikasikan. Aamiin.

import javax.swing.*;
import java.awt.*;

import view.AudioPlayer;
import view.BitMapFont;
import view.GameTheme;
import view.StartMenu;

import java.io.IOException;
import java.nio.file.Path;

public class Main {

    public static void main(String[] args) throws IOException, FontFormatException {
        Font pixelFont = GameTheme.loadPixelFont(Path.of(GameTheme.FONT_RETRO_PIXEL_MONO), 16f);
        System.setProperty("awt.useSystemAAFontSettings", "off");
        System.setProperty("swing.aatext", "false");
        AudioPlayer audio = new AudioPlayer("assets/backsound.wav");
        BitMapFont font = new BitMapFont();
        SwingUtilities.invokeLater(() -> {
            StartMenu menu = new StartMenu(audio, font, pixelFont);
            menu.showMenu();
        });

    }
}