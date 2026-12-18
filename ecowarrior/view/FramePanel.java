package view;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Panel dasar bergaya bingkai pixel-art yang dipakai bersama oleh berbagai dialog UI.
 *
 * <p>Konstanta margin ({@code ATAS}, {@code KIRI}, {@code KANAN}, {@code BAWAH}) merepresentasikan
 * ketebalan tepi grafis bingkai hasil penskalaan agar isi dialog berada tepat di area dalam bingkai.
 */
public class FramePanel extends JPanel {
    public static final int ATAS = 46;
    public static final int KIRI = 44;
    public static final int KANAN = 44;
    public static final int BAWAH = 46;

    private final BufferedImage frameImage;
    private final BufferedImage icon;

    /**
     * Memuat gambar bingkai dan menskalakannya secara bilangan bulat dengan nearest-neighbor
     * agar tepi pixel-art tetap tajam tanpa blur.
     *
     * <p>Kompleksitas Waktu: O(W * H * S^2), dengan W, H dimensi sumber dan S faktor skala panel.
     * Kompleksitas Memori: O(W * H * S^2) untuk menyimpan gambar bingkai hasil skala.
     */
    public FramePanel() {
        this.frameImage = ImageLoader.load(GameTheme.UI_PANEL);
        this.icon = GameTheme.scaleNearestNeighbor(this.frameImage, GameTheme.PANEL_SCALE_FACTOR);
        setPreferredSize(new Dimension(GameTheme.PANEL_SCALED_WIDTH, GameTheme.PANEL_SCALED_HEIGHT));
    }

    /**
     * Menggambar warna latar gelap sebagai alas lalu menimpanya dengan gambar bingkai pixel-art.
     *
     * <p>Kompleksitas Waktu: O(Wp * Hp) dengan Wp dan Hp adalah dimensi panel.
     * Kompleksitas Memori: O(1) memori tambahan.
     *
     * @param g konteks grafis tujuan penggambaran
     */
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Isi latar gelap terlebih dahulu supaya area transparan pada gambar bingkai tidak menampilkan artefak.
        g.setColor(GameTheme.BG_DARK);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.drawImage(icon, 0, 0, null);
    }
}
