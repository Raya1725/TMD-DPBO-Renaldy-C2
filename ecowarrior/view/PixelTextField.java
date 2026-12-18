package view;

import javax.swing.*;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultCaret;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

/**
 * Kolom input teks kustom bergaya pixel-art dengan bingkai berlapis dan kursor blok ala terminal retro.
 */
public class PixelTextField extends JTextField {

    /**
     * Kursor (caret) berbentuk kotak blok selebar satu karakter menggantikan garis tipis bawaan Swing.
     */
    public class BlockCaret extends DefaultCaret {

        /**
         * Menggambar kursor blok pada posisi titik ketik aktif ketika sedang dalam fase tampil (blink).
         *
         * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
         *
         * @param g konteks grafis milik komponen teks
         */
        @Override
        public void paint(Graphics g) {
            try {
                if (isVisible()) {
                    Rectangle2D recta = getComponent().modelToView2D((getDot()));
                    // Lebar karakter '0' dipakai sebagai acuan blok karena font bersifat monospace.
                    int blockWidth = getComponent().getFontMetrics(getComponent().getFont()).charWidth('0');
                    g.setColor(getComponent().getCaretColor());
                    g.fillRect((int) Math.round(recta.getX()), (int) Math.round(recta.getY()), blockWidth, (int) Math.round(recta.getHeight()));
                }
            } catch (BadLocationException e) {
                return;
            }
        }

        /**
         * Menandai area ulang-gambar selebar blok kursor agar tidak meninggalkan jejak piksel saat berpindah.
         *
         * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
         *
         * @param r persegi batas posisi kursor dari Swing
         */
        @Override
        public void damage(Rectangle r) {
            if (r == null) {
                return;
            }
            x = r.x;
            y = r.y;
            width = getComponent().getFontMetrics(getComponent().getFont()).charWidth('0');
            height = r.height;
            repaint();
        }
    }

    /**
     * Membuat kolom input teks pixel-art dengan warna tema, padding teks, dan kursor blok berkedip.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param pixelFont font piksel yang diterapkan pada teks masukan
     */
    public PixelTextField(Font pixelFont) {
        // Nonaktifkan latar buram bawaan agar paintComponent bisa menggambar latar semi-transparan kustom.
        setOpaque(false);
        setFont(pixelFont);
        setForeground(GameTheme.TEXT_MINT);
        setCaretColor(GameTheme.TEXT_OLIVE);
        setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 16));
        setCaret(new BlockCaret());
        getCaret().setBlinkRate(500);
    }

    /**
     * Menggambar latar semi-transparan dan tiga lapis bingkai (gelap, perunggu, patina)
     * sebelum membiarkan {@link JTextField} menggambar teks dan kursor di atasnya.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param g konteks grafis milik Swing
     */
    @Override
    public void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(GameTheme.BG_FIELD_TRANSLUCENT);
        g2.fillRect(2, 2, getWidth() - 4, getHeight() - 4);
        // Lapisan bingkai: garis luar gelap, aksen perunggu atas-kiri, dan bingkai dalam patina.
        g2.setColor((GameTheme.OUTLINE_DARK));
        g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
        g2.setColor(GameTheme.COPPER_RIM_BRONZE);
        g2.drawLine(1, 1, getWidth() - 2, 1);
        g2.drawLine(1, 1, 1, getHeight() - 2);
        g2.setColor(GameTheme.BORDER_PATINA);
        g2.drawRect(2, 2, getWidth() - 5, getHeight() - 5);
        g2.dispose();
        // Panggil super di akhir agar teks masukan dan BlockCaret digambar di atas latar kustom.
        super.paintComponent(g);
    }
}
