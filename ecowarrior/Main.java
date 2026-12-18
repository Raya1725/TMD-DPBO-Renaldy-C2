//Saya Renaldy Heryana sebagai manusia yang berTuhan, saya mengerjakan evaluasi
//Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
//Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
//yang telah dispesifikasikan. Aamiin.

import java.awt.Font;
import java.awt.FontFormatException;
import java.io.IOException;
import java.nio.file.Path;
import javax.swing.SwingUtilities;

import view.AudioPlayer;
import view.BitMapFont;
import view.GameTheme;
import view.StartMenu;

/**
 * Titik masuk utama (entry point) aplikasi gim EcoWarrior.
 *
 * <p>Bertanggung jawab menonaktifkan anti-aliasing untuk estetika pixel art, memuat aset awal
 * (font piksel dan musik latar), lalu menampilkan {@link StartMenu} pada Event Dispatch Thread
 * (EDT) Swing agar antarmuka berjalan aman secara thread.
 */
public class Main {
    private static final float PIXEL_FONT_SIZE = 16f;
    private static final String BACKSOUND_PATH = "assets/backsound.wav";

    /**
     * Memulai aplikasi EcoWarrior dengan memuat sumber daya visual dan audio awal,
     * kemudian membuka layar menu utama pada EDT Swing.
     *
     * <p>Kompleksitas Waktu: O(1) di luar operasi pembacaan berkas font dan audio dari disk.
     * Kompleksitas Memori: O(1) struktur kontrol di luar buffer memori aset font dan audio.
     *
     * @param args argumen baris perintah (tidak digunakan)
     * @throws IOException         jika berkas font piksel atau audio latar gagal dibaca
     * @throws FontFormatException jika format berkas font piksel tidak valid
     */
    public static void main(String[] args) throws IOException, FontFormatException {
        // Matikan anti-aliasing sistem agar teks bergaya pixel art tampil tajam tanpa buram.
        System.setProperty("awt.useSystemAAFontSettings", "off");
        System.setProperty("swing.aatext", "false");

        Font pixelFont = GameTheme.loadPixelFont(Path.of(GameTheme.FONT_RETRO_PIXEL_MONO), PIXEL_FONT_SIZE);
        AudioPlayer audio = new AudioPlayer(BACKSOUND_PATH);
        BitMapFont font = new BitMapFont();

        // Seluruh komponen Swing wajib diinisialisasi di Event Dispatch Thread agar thread-safe.
        SwingUtilities.invokeLater(() -> {
            StartMenu menu = new StartMenu(audio, font, pixelFont);
            menu.showMenu();
        });
    }
}