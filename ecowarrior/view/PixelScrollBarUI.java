package view;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

/**
 * Tampilan UI kustom bergaya pixel-art untuk {@link JScrollBar} pada panel gulir seperti leaderboard.
 */
public class PixelScrollBarUI extends BasicScrollBarUI {

    /**
     * Tombol panah ujung scrollbar bergaya piksel dengan bentuk segitiga datar.
     */
    public class ArrowButton extends JButton {
        private static final int DIMENSION_SIZE = 16;
        // Titik poligon segitiga kecil di dalam kotak 16x16 piksel.
        private static final int[] COORDINAT_X = {8, 4, 12};
        private static final int[] COORDINAT_Y = {4, 11, 11};
        private int orientation;

        /**
         * Membuat tombol panah berukuran tetap 16x16 tanpa garis tepi bawaan.
         *
         * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
         *
         * @param orientation arah tombol panah dari SwingConstants
         */
        public ArrowButton(int orientation) {
            this.orientation = orientation;
            setPreferredSize(new Dimension(DIMENSION_SIZE, DIMENSION_SIZE));
            setBorderPainted(false);
        }

        /**
         * Menggambar latar tombol patina dan ikon panah segitiga berwarna olive.
         *
         * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
         *
         * @param g konteks grafis milik Swing
         */
        @Override
        public void paintComponent(Graphics g) {
            g.setColor(GameTheme.PATINA_THUMB_BASE);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(GameTheme.TEXT_OLIVE);
            g.fillPolygon(COORDINAT_X, COORDINAT_Y, 3);
        }
    }

    /**
     * Menggambar lintasan (track) latar belakang scrollbar dengan warna gelap tema gim.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param g         konteks grafis
     * @param j         komponen scrollbar
     * @param rectangle batas area lintasan yang akan digambar
     */
    @Override
    public void paintTrack(Graphics g, JComponent j, Rectangle rectangle) {
        g.setColor(GameTheme.BG_TRACK);
        g.fillRect(rectangle.x, rectangle.y, rectangle.width, rectangle.height);
    }

    /**
     * Menggambar pegangan (thumb) scrollbar lengkap dengan garis highlight dan bayangan
     * untuk menciptakan efek timbul (bevel) khas UI pixel-art retro.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param g         konteks grafis
     * @param j         komponen scrollbar
     * @param rectangle batas area thumb yang akan digambar
     */
    @Override
    public void paintThumb(Graphics g, JComponent j, Rectangle rectangle) {
        if (rectangle.isEmpty()) {
            return;
        }
        g.setColor(GameTheme.PATINA_THUMB_BASE);
        g.fillRect(rectangle.x, rectangle.y, rectangle.width, rectangle.height);
        int kanan = rectangle.x + rectangle.width - 1;
        int bawah = rectangle.y + rectangle.height - 1;
        // Garis terang di tepi atas-kiri dan gelap di tepi bawah-kanan memberi ilusi tombol timbul 3D.
        g.setColor(GameTheme.PATINA_THUMB_HIGHLIGHT);
        g.drawLine(rectangle.x, rectangle.y, kanan, rectangle.y);
        g.drawLine(rectangle.x, rectangle.y, rectangle.x, bawah);
        g.setColor(GameTheme.PATINA_THUMB_SHADOW);
        g.drawLine(rectangle.x, bawah, kanan, bawah);
        g.drawLine(kanan, rectangle.y, kanan, bawah);
    }

    /**
     * Membuat tombol gulir ke atas/kiri kustom bergaya piksel.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param orientation arah panah penurunan
     * @return instance {@link ArrowButton}
     */
    @Override
    public JButton createDecreaseButton(int orientation) {
        return new ArrowButton(orientation);
    }

    /**
     * Membuat tombol gulir ke bawah/kanan kustom bergaya piksel.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param orientation arah panah peningkatan
     * @return instance {@link ArrowButton}
     */
    @Override
    public JButton createIncreaseButton(int orientation) {
        return new ArrowButton(orientation);
    }
}
