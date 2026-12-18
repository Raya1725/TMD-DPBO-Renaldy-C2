package view;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;

/**
 * Panel Swing yang menampilkan gambar latar belakang menu utama secara penuh mengikuti ukuran panel.
 */
public class BackgroundPanel extends JPanel {
    private static final String IMAGE_PATH = "assets/menu_background.png";
    private final BufferedImage image;

    /**
     * Membuat panel latar belakang dan memuat aset gambar satu kali di awal agar
     * proses menggambar ulang ({@code paintComponent}) tidak membaca disk berulang kali.
     *
     * <p>Kompleksitas Waktu: O(W * H) saat pemuatan gambar, dengan W dan H adalah dimensi gambar.
     * Kompleksitas Memori: O(W * H) untuk menyimpan {@link BufferedImage} di memori.
     */
    public BackgroundPanel() {
        this.image = ImageLoader.load(IMAGE_PATH);
    }

    /**
     * Menggambar gambar latar belakang agar selalu mengisi seluruh area panel.
     *
     * <p>Kompleksitas Waktu: O(Wp * Hp) dengan Wp dan Hp adalah lebar dan tinggi panel.
     * Kompleksitas Memori: O(1) memori tambahan.
     *
     * @param g konteks grafis milik Swing untuk menggambar komponen
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (image == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g;
        // Interpolasi bilinear menghasilkan penskalaan latar menu yang lebih halus pada berbagai resolusi.
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(image, 0, 0, getWidth(), getHeight(), null);
    }
}
