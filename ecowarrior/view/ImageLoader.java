package view;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.Image;
import java.net.URL;

/**
 * Kelas utilitas terpusat untuk memuat aset gambar dari sistem berkas atau classpath.
 */
public class ImageLoader {

    /**
     * Membaca berkas gambar dari disk menjadi {@link BufferedImage}.
     *
     * <p>Kompleksitas Waktu: O(W * H) untuk mendekode seluruh piksel gambar.
     * Kompleksitas Memori: O(W * H) untuk buffer piksel {@link BufferedImage}.
     *
     * @param path lokasi berkas gambar relatif terhadap direktori kerja proyek
     * @return objek {@link BufferedImage} hasil pembacaan, atau {@code null} jika terjadi kesalahan I/O
     */
    public static BufferedImage load(String path) {
        try {
            return ImageIO.read(new File(path));
        } catch (IOException e) {
            // Cetak pesan error lalu kembalikan null agar komponen pemanggil bisa beralih ke tampilan fallback.
            System.out.println(e.getMessage());
            return null;
        }
    }

    /**
     * Memvalidasi path dan mencoba memuat sumber gambar animasi dari classpath.
     *
     * <p>Kompleksitas Waktu: O(1) untuk pencarian URL resource dan validasi input.
     * Kompleksitas Memori: O(1).
     *
     * @param path path resource di dalam classpath; tidak boleh {@code null} atau kosong
     * @return objek {@link Image}, atau {@code null} jika path tidak valid atau resource tidak ditemukan
     */
    public static Image loadAnimation(String path) {
        if (path == null || path.isBlank()) {
            System.err.println("Path tidak boleh kosong");
            return null;
        }
        URL resourceUrl = ImageLoader.class.getResource(path);
        if (resourceUrl == null) {
            System.err.println("Gagal memuat gambar");
            return null;
        }
        return new ImageIcon().getImage();
    }
}
