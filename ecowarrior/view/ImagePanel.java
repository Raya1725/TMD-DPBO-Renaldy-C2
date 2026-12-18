package view;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Panel Swing transparan berukuran tetap untuk menampilkan satu aset gambar (seperti logo atau dekorasi).
 */
public class ImagePanel extends JPanel {
    private final BufferedImage image;

    /**
     * Memuat gambar dari path yang diberikan dan menetapkan dimensi tetap pada panel.
     *
     * <p>Kompleksitas Waktu: O(W * H) saat memuat gambar dari disk.
     * Kompleksitas Memori: O(W * H) untuk menyimpan {@link BufferedImage} di memori.
     *
     * @param path   lokasi berkas gambar
     * @param width  lebar panel yang diinginkan dalam piksel
     * @param height tinggi panel yang diinginkan dalam piksel
     */
    public ImagePanel(String path, int width, int height) {
        this.image = ImageLoader.load(path);
        setPreferredSize(new Dimension(width, height));
        setMaximumSize(new Dimension(width, height));
        // Nonaktifkan latar buram agar area transparan pada gambar menyatu dengan latar panel di belakangnya.
        setOpaque(false);
    }

    /**
     * Menggambar gambar agar memenuhi seluruh area panel memakai interpolasi bilinear.
     *
     * <p>Kompleksitas Waktu: O(Wp * Hp) dengan Wp dan Hp adalah dimensi panel saat ini.
     * Kompleksitas Memori: O(1) memori tambahan.
     *
     * @param g konteks grafis milik Swing
     */
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (this.image == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g;
        // Interpolasi bilinear mengurangi efek bergerigi saat gambar diskalakan ke ukuran panel.
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(image, 0, 0, getWidth(), getHeight(), null);
    }
}
