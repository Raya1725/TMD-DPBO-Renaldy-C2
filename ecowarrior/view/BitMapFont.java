package view;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/**
 * Renderer teks berbasis sprite sheet bitmap untuk huruf kapital, huruf kecil, dan angka.
 *
 * <p>Setiap karakter dipotong secara otomatis berdasarkan kolom piksel non-transparan sehingga
 * lebar tiap huruf bersifat proporsional dan tetap sejajar pada garis dasar (baseline).
 */
public class BitMapFont {
    private static final String UPPER_FONT_PATH = "assets/font/upperFont.png";
    private static final String LOWER_FONT_PATH = "assets/font/lowerFont.png";
    // Format tiap baris koordinat sprite sheet: {yAtas, yBawah, yBaseline}.
    private static final int[][] UPPER_ROWS = {
            {160, 232, 232},
            {276, 364, 360},
            {416, 492, 484}
    };
    private static final int[][] LOWER_ROWS = {
            {248, 380, 352},
            {408, 536, 508}
    };
    private static final String[] UPPER_CHARS = {"ABCDEFGHIJKLM", "NOPQRSTUVWXYZ", "0123456789"};
    private static final String[] LOWER_CHARS = {"abcdefghijklm", "nopqrstuvwxyz"};
    // Tinggi referensi satu huruf kapital pada sprite sheet asli sebagai acuan rasio skala.
    private static final int CHAR_HEIGHT = 72;
    private static final int LETTER_SPACING = 8;
    private static final int SPACE_WIDTH = 40;

    /**
     * Menyimpan potongan gambar satu karakter beserta jaraknya dari tepi atas ke garis dasar.
     */
    private static class Glyph {
        private final BufferedImage image;
        private final int baseLineOffset;

        public Glyph(BufferedImage image, int baseLineOffset) {
            this.image = image;
            this.baseLineOffset = baseLineOffset;
        }
    }

    private final Map<Character, Glyph> chars = new HashMap<>();

    /**
     * Memuat sprite sheet huruf besar/angka dan huruf kecil lalu memotong seluruh glif ke dalam cache map.
     *
     * <p>Kompleksitas Waktu: O(W * H) untuk memindai piksel seluruh baris pada kedua sprite sheet.
     * Kompleksitas Memori: O(C) untuk entri map glif (subimage berbagi buffer piksel dengan gambar induk).
     */
    public BitMapFont() {
        loadSheet(UPPER_FONT_PATH, UPPER_ROWS, UPPER_CHARS);
        loadSheet(LOWER_FONT_PATH, LOWER_ROWS, LOWER_CHARS);
    }

    // Memeriksa apakah satu kolom vertikal sepenuhnya transparan (ARGB == 0) sebagai pemisah antarhuruf.
    private boolean isColumnEmpty(int x, int top, int bottom, BufferedImage image) {
        for (int y = top; y < bottom; y++) {
            if (image.getRGB(x, y) != 0) {
                return false;
            }
        }
        return true;
    }

    // Memindai satu baris sprite sheet dari kiri ke kanan untuk memotong setiap huruf secara proporsional.
    private void cutRow(BufferedImage image, int[] row, String huruf) {
        int x = 0;
        int start = 0;
        // Offset baseline memastikan huruf berekor bawah (seperti g, p, y) tetap rata dengan huruf lain.
        int offSet = row[2] - row[0];
        for (int i = 0; i < huruf.length(); i++) {
            while (x < image.getWidth() && isColumnEmpty(x, row[0], row[1], image)) {
                x++;
            }
            start = x;
            while (x < image.getWidth() && !isColumnEmpty(x, row[0], row[1], image)) {
                x++;
            }
            BufferedImage glyphImage = image.getSubimage(start, row[0], x - start, row[1] - row[0]);
            chars.put(huruf.charAt(i), new Glyph(glyphImage, offSet));
        }
    }

    private void loadSheet(String path, int[][] rows, String[] huruf) {
        BufferedImage image = ImageLoader.load(path);
        for (int i = 0; i < rows.length; i++) {
            cutRow(image, rows[i], huruf[i]);
        }
    }

    /**
     * Menghitung total lebar piksel yang dibutuhkan untuk merender teks pada tinggi tertentu.
     *
     * <p>Kompleksitas Waktu: O(L), dengan L adalah panjang {@code text}.
     * Kompleksitas Memori: O(1).
     *
     * @param text   teks yang akan diukur lebarnya
     * @param height tinggi target karakter dalam piksel
     * @return perkiraan lebar teks hasil penskalaan dalam piksel
     */
    public int getTextWidth(String text, int height) {
        int total = 0;
        for (int i = 0; i < text.length(); i++) {
            char huruf = text.charAt(i);
            Glyph g = chars.get(huruf);
            // Karakter yang tidak tersedia di peta glif (termasuk spasi) memakai lebar spasi standar.
            if (g == null) {
                total += SPACE_WIDTH;
            } else {
                total += g.image.getWidth();
            }
            if (i > 0) {
                total += LETTER_SPACING;
            }
        }
        double scale = (double) height / CHAR_HEIGHT;
        return (int) (Math.round(total * scale));
    }

    /**
     * Menggambar teks bitmap langsung ke konteks {@link Graphics2D} dengan posisi sejajar garis dasar.
     *
     * <p>Kompleksitas Waktu: O(L * G), dengan L panjang teks dan G luas piksel rata-rata glif yang digambar.
     * Kompleksitas Memori: O(1).
     *
     * @param g         konteks grafis tujuan
     * @param text      teks yang akan digambar
     * @param x         koordinat X kiri awal teks
     * @param baseLineY koordinat Y garis dasar (baseline) teks
     * @param height    tinggi target karakter dalam piksel
     */
    public void drawText(Graphics2D g, String text, int x, int baseLineY, int height) {
        double scale = (double) height / CHAR_HEIGHT;
        double currentX = x;
        // Nearest-neighbor menjaga tepi pixel-art tetap tajam saat diperkecil atau diperbesar.
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        for (int i = 0; i < text.length(); i++) {
            if (i > 0) {
                currentX += (LETTER_SPACING * scale);
            }
            char huruf = text.charAt(i);
            Glyph gly = chars.get(huruf);
            if (gly == null) {
                currentX += (SPACE_WIDTH * scale);
            } else {
                int lebar = (int) Math.round(gly.image.getWidth() * scale);
                int tinggi = (int) Math.round(gly.image.getHeight() * scale);
                int atas = (int) Math.round(baseLineY - gly.baseLineOffset * scale);
                g.drawImage(gly.image, (int) Math.round(currentX), atas, lebar, tinggi, null);
                currentX += (gly.image.getWidth() * scale);
            }
        }
    }

    /**
     * Merender teks ke dalam {@link BufferedImage} transparan agar mudah dipakai pada komponen seperti {@code JLabel}.
     *
     * <p>Kompleksitas Waktu: O(W * H) sesuai ukuran kanvas hasil render.
     * Kompleksitas Memori: O(W * H) untuk alokasi piksel ARGB gambar keluaran.
     *
     * @param text   teks yang ingin dijadikan gambar
     * @param height tinggi referensi karakter dalam piksel
     * @return gambar {@link BufferedImage} berisi teks yang telah dirender
     */
    public BufferedImage renderText(String text, int height) {
        int lebar = getTextWidth(text, height);
        // Rasio 1.8x dan baseline 1.4x memberi ruang aman untuk ascender dan descender agar tidak terpotong.
        int tinggi = (int) Math.round(1.8 * height);
        int baseLine = (int) Math.round(1.4 * height);
        BufferedImage image = new BufferedImage(lebar, tinggi, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        drawText(g, text, 0, baseLine, height);
        g.dispose();
        return image;
    }
}
