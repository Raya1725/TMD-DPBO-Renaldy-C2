package view;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Tombol Swing berbasis gambar kustom tanpa bingkai atau latar bawaan Look-and-Feel.
 *
 * <p>Jika berkas gambar gagal dimuat, tombol otomatis menampilkan teks cadangan ({@code fallBackText})
 * agar antarmuka tetap dapat digunakan.
 */
public class ImageButton extends JButton {

    /**
     * Membuat tombol gambar tunggal dengan tinggi tertentu menggunakan penskalaan halus.
     *
     * <p>Kompleksitas Waktu: O(W * H) untuk memuat dan menskalakan ikon.
     * Kompleksitas Memori: O(Wt * Ht) untuk menyimpan ikon hasil skala.
     *
     * @param path         lokasi berkas gambar tombol
     * @param height       tinggi target ikon dalam piksel
     * @param fallBackText teks pengganti jika gambar gagal dimuat sekaligus teks tooltip tombol
     */
    public ImageButton(String path, int height, String fallBackText) {
        ImageIcon icon = IconFactory.load(path, height);
        if (icon == null) {
            setText(fallBackText);
            return;
        }
        setIcon(icon);
        // Matikan dekorasi bawaan JButton supaya hanya grafis ikon yang terlihat.
        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorder(BorderFactory.createEmptyBorder());
        setToolTipText(fallBackText);
        // Samakan preferredSize dan maximumSize agar BoxLayout tidak meregangkan ukuran tombol.
        setPreferredSize(new Dimension(icon.getIconWidth(), icon.getIconHeight()));
        setMaximumSize(new Dimension(icon.getIconWidth(), icon.getIconHeight()));
    }

    /**
     * Membuat tombol pixel-art interaktif dengan tiga status visual: normal, hover (rollover), dan ditekan (pressed).
     *
     * <p>Kompleksitas Waktu: O(W * H * S^2), dengan S adalah faktor skala bilangan bulat {@code scale}.
     * Kompleksitas Memori: O(W * H * S^2) untuk menyimpan ketiga gambar status hasil skala.
     *
     * @param normalPath   lokasi gambar status normal
     * @param hoverPath    lokasi gambar saat kursor diarahkan ke tombol
     * @param pressedPath  lokasi gambar saat tombol sedang ditekan
     * @param scale        faktor perbesaran bilangan bulat memakai interpolasi nearest-neighbor
     * @param fallBackText teks cadangan apabila salah satu aset gambar gagal dimuat
     */
    public ImageButton(String normalPath, String hoverPath, String pressedPath, int scale, String fallBackText) {
        BufferedImage normalImage = ImageLoader.load(normalPath);
        BufferedImage hoverImage = ImageLoader.load(hoverPath);
        BufferedImage pressedImage = ImageLoader.load(pressedPath);
        // Pastikan seluruh status gambar berhasil dimuat agar tombol tidak tampil parsial saat di-hover/klik.
        if (normalImage == null) {
            setText(fallBackText);
            return;
        }
        if (hoverImage == null) {
            setText(fallBackText);
            return;
        }
        if (pressedImage == null) {
            setText(fallBackText);
            return;
        }
        ImageIcon normalIcon = new ImageIcon(GameTheme.scaleNearestNeighbor(normalImage, scale));
        ImageIcon hoverIcon = new ImageIcon(GameTheme.scaleNearestNeighbor(hoverImage, scale));
        ImageIcon pressedIcon = new ImageIcon(GameTheme.scaleNearestNeighbor(pressedImage, scale));
        setIcon(normalIcon);
        setRolloverEnabled(true);
        setRolloverIcon(hoverIcon);
        setPressedIcon(pressedIcon);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorder(BorderFactory.createEmptyBorder());
        setToolTipText(fallBackText);
        setPreferredSize(new Dimension(normalIcon.getIconWidth(), normalIcon.getIconHeight()));
        setMaximumSize(new Dimension(normalIcon.getIconWidth(), normalIcon.getIconHeight()));
    }

    /**
     * Membuat tombol pixel-art dengan satu ikon statis yang diperbesar memakai interpolasi nearest-neighbor.
     *
     * <p>Kompleksitas Waktu: O(W * H * S^2), dengan S adalah {@code scale}.
     * Kompleksitas Memori: O(W * H * S^2) untuk menyimpan ikon hasil skala.
     *
     * @param path         lokasi berkas gambar ikon
     * @param fallBackText teks cadangan dan tooltip tombol
     * @param scale        faktor perbesaran bilangan bulat agar tepi pixel-art tetap tajam
     */
    public ImageButton(String path, String fallBackText, int scale) {
        BufferedImage image = ImageLoader.load(path);
        if (image == null) {
            setText(fallBackText);
            return;
        }
        ImageIcon imageIcon = new ImageIcon(GameTheme.scaleNearestNeighbor(image, scale));
        setIcon(imageIcon);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorder(BorderFactory.createEmptyBorder());
        setToolTipText(fallBackText);
        setPreferredSize(new Dimension(imageIcon.getIconWidth(), imageIcon.getIconHeight()));
        setMaximumSize(new Dimension(imageIcon.getIconWidth(), imageIcon.getIconHeight()));
    }
}
