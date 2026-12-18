package view;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Kelas pabrik utilitas untuk memuat gambar dan mengubahnya menjadi {@link ImageIcon} berskala proporsional.
 */
public class IconFactory {

    /**
     * Memuat gambar dari disk lalu menskalakannya berdasarkan tinggi target sambil menjaga rasio aspek asli.
     *
     * <p>Kompleksitas Waktu: O(W * H) untuk memuat dan menskalakan piksel gambar.
     * Kompleksitas Memori: O(Wt * Ht) untuk gambar hasil skala, dengan Ht adalah {@code height}.
     *
     * @param path   lokasi berkas gambar relatif terhadap direktori proyek
     * @param height tinggi target ikon dalam piksel
     * @return {@link ImageIcon} hasil penskalaan, atau {@code null} jika berkas gagal dimuat
     */
    public static ImageIcon load(String path, int height) {
        BufferedImage image = ImageLoader.load(path);
        if (image == null) {
            return null;
        }
        // Lebar bernilai -1 memberi tahu Java AWT agar menghitung lebar secara otomatis mengikuti rasio aspek asli.
        return new ImageIcon(image.getScaledInstance(-1, height, Image.SCALE_SMOOTH));
    }
}
