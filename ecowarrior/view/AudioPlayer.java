package view;

import java.io.File;
import java.io.IOException;
import javax.sound.sampled.*;

/**
 * Pengelola pemutaran audio latar (BGM) berbasis Java Sound API ({@link Clip}).
 *
 * <p>Kelas ini memuat berkas audio ke memori agar dapat diputar berulang secara mulus
 * serta menyediakan kontrol volume berbasis persentase yang dikonversi ke skala desibel.
 */
public class AudioPlayer {
    private Clip clip;
    private FloatControl gainControl;
    private int volumePercent;

    private static final int DEFAULT_VOLUME_PERCENT = 70;
    private static final int MIN_PERCENT_VOLUME = 0;
    private static final int MAX_PERCENT_VOLUME = 100;
    // Faktor 20 dipakai sesuai rumus standar konversi amplitudo linear ke desibel (20 * log10).
    private static final int DB_PER_DECADE = 20;

    /**
     * Memuat berkas audio dari path yang diberikan dan menerapkan volume bawaan.
     *
     * <p>Kompleksitas Waktu: O(N), dengan N adalah ukuran berkas audio dalam byte.
     * Kompleksitas Memori: O(N) karena {@link Clip} menyangga seluruh data audio di memori.
     *
     * @param path lokasi berkas audio (misalnya format WAV) relatif terhadap direktori proyek
     */
    public AudioPlayer(String path) {
        // try-with-resources memastikan AudioInputStream ditutup segera setelah data disalin ke Clip.
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(new File(path))) {
            Clip newClip = AudioSystem.getClip();
            newClip.open(stream);
            this.clip = newClip;
            // Periksa dukungan MASTER_GAIN karena tidak semua driver audio mengekspos kontrol gain.
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                this.gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            }
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.out.println(e.getMessage());
        }
        setVolume(DEFAULT_VOLUME_PERCENT);
    }

    /**
     * Memutar audio secara berulang tanpa henti jika belum sedang berjalan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     */
    public void playLoop() {
        if (clip == null) {
            return;
        }
        // Cegah pemanggilan ulang agar musik latar tidak terputus atau dimulai ulang dari awal.
        if (clip.isRunning()) {
            return;
        }
        clip.loop(Clip.LOOP_CONTINUOUSLY);
    }

    /**
     * Menghentikan pemutaran audio yang sedang berlangsung.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     */
    public void stop() {
        if (clip == null) {
            return;
        }
        clip.stop();
    }

    /**
     * Mengembalikan tingkat volume saat ini dalam rentang persen (0–100).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return nilai volume saat ini dalam persen
     */
    public int getVolume() {
        return this.volumePercent;
    }

    /**
     * Mengatur tingkat volume audio menggunakan persentase linear (0–100).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param volume persentase volume yang diinginkan; nilai di luar rentang [0, 100] akan dibatasi otomatis
     */
    public void setVolume(int volume) {
        this.volumePercent = Math.max(MIN_PERCENT_VOLUME, Math.min(MAX_PERCENT_VOLUME, volume));
        if (gainControl == null) {
            return;
        }
        double decibel;
        if (volumePercent == MIN_PERCENT_VOLUME) {
            // Hindari Math.log10(0) yang menghasilkan -Infinity dengan memakai batas minimum perangkat.
            decibel = gainControl.getMinimum();
        } else {
            // Pendengaran manusia bersifat logaritmik sehingga persentase linear perlu diubah ke desibel.
            decibel = DB_PER_DECADE * Math.log10(volumePercent / 100.0);
        }
        // Batasi nilai dB ke rentang aman milik mixer agar tidak memicu IllegalArgumentException.
        decibel = Math.max(gainControl.getMinimum(), Math.min(gainControl.getMaximum(), decibel));
        gainControl.setValue((float) decibel);
    }
}
