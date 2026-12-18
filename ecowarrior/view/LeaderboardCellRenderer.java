package view;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

/**
 * Renderer sel kustom untuk tabel leaderboard yang menyorot peringkat pertama dengan ikon piala
 * dan memberi warna belang (zebra striping) pada baris-baris berikutnya agar mudah dibaca.
 */
public class LeaderboardCellRenderer extends DefaultTableCellRenderer {

    private ImageIcon trophy;

    /**
     * Memuat ikon piala satu kali di awal agar tidak dimuat ulang setiap kali sel tabel dirender.
     *
     * <p>Kompleksitas Waktu: O(W * H) untuk memuat ikon piala.
     * Kompleksitas Memori: O(W * H) untuk menyimpan {@link ImageIcon}.
     */
    public LeaderboardCellRenderer() {
        this.trophy = new ImageIcon(ImageLoader.load(GameTheme.UI_ICON_TROPHY));
    }

    /**
     * Mengonfigurasi tampilan visual setiap sel tabel leaderboard sesuai indeks baris dan kolomnya.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param table      tabel induk
     * @param value      nilai data pada sel
     * @param isSelected status apakah sel sedang dipilih
     * @param hasFocus   status apakah sel memiliki fokus input
     * @param row        indeks baris sel (berbasis 0)
     * @param column     indeks kolom sel (berbasis 0)
     * @return komponen renderer yang telah diberi gaya warna, perataan, dan ikon
     */
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setOpaque(true);
        setForeground(GameTheme.TEXT_SOFT);
        setHorizontalAlignment(SwingConstants.CENTER);
        // Baris teratas (indeks 0) adalah juara pertama sehingga diberi sorotan emas dan ikon piala pada kolom 0.
        if (row == 0) {
            setBackground(GameTheme.BG_CHAMPION);
            setForeground(GameTheme.GOLD_LIGHT);
            if (column == 0) {
                setIcon(trophy);
            } else {
                // Wajib di-reset ke null karena JTable memakai ulang satu instance renderer untuk semua sel.
                setIcon(null);
            }
        } else if (row % 2 == 0) {
            setBackground(GameTheme.BG_DARK);
            setForeground(GameTheme.TEXT_SOFT);
        } else {
            setBackground(GameTheme.BG_PANEL);
            setForeground(GameTheme.TEXT_SOFT);
        }
        return this;
    }
}
