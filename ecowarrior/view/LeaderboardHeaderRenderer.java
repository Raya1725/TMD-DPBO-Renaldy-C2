package view;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

/**
 * Renderer kustom untuk header kolom tabel leaderboard agar selaras dengan tema warna pixel-art gelap.
 */
public class LeaderboardHeaderRenderer extends DefaultTableCellRenderer {

    /**
     * Memformat teks header menjadi huruf kapital dengan latar gelap, warna olive, dan garis pemisah patina.
     *
     * <p>Kompleksitas Waktu: O(L), dengan L adalah panjang judul kolom.
     * Kompleksitas Memori: O(L) untuk string hasil konversi huruf kapital.
     *
     * @param table      tabel induk
     * @param value      judul kolom header
     * @param isSelected status seleksi header
     * @param hasFocus   status fokus header
     * @param row        indeks baris header
     * @param column     indeks kolom header
     * @return komponen header yang telah disesuaikan gayanya
     */
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setOpaque(true);
        setBackground(GameTheme.BG_HEADER);
        setForeground(GameTheme.TEXT_OLIVE);
        String text = value.toString().toUpperCase();
        setText(text);
        // Border bawah dan sisi dibuat lebih tebal untuk memisahkan baris judul dari isi tabel secara tegas.
        setBorder(BorderFactory.createMatteBorder(0, 1, 2, 2, GameTheme.BORDER_PATINA));

        return this;
    }
}
