package view;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Kelas utilitas yang memusatkan konstanta tema, palet warna, path aset, dan fungsi bantu pixel-art.
 *
 * <p>Pemusatan ini memastikan tampilan seluruh komponen Swing konsisten dan memudahkan perubahan
 * aset atau warna tanpa perlu menyunting banyak kelas.
 */
public final class GameTheme {

    // Dimensi panel memakai skala integer 2x agar tepi pixel-art tetap tajam tanpa memerlukan 9-slice.
    public static final int PANEL_SOURCE_WIDTH = 336;
    public static final int PANEL_SOURCE_HEIGHT = 194;
    public static final int PANEL_SCALE_FACTOR = 2;
    public static final int PANEL_SCALED_WIDTH = PANEL_SOURCE_WIDTH * PANEL_SCALE_FACTOR;
    public static final int PANEL_SCALED_HEIGHT = PANEL_SOURCE_HEIGHT * PANEL_SCALE_FACTOR;

    // Path aset relatif terhadap direktori root proyek.
    public static final String FONT_RETRO_PIXEL_MONO = "assets/font/RetroPixelMono.ttf";
    public static final String UI_BTN_CLOSE = "assets/ui/btn_close.png";
    public static final String UI_BTN_CLOSE_HOVER = "assets/ui/btn_close_hover.png";
    public static final String UI_BTN_CLOSE_PRESSED = "assets/ui/btn_close_pressed.png";
    public static final String UI_BTN_CLOSE_BLANK = "assets/ui/btn_close_blank.png";
    public static final String UI_ICON_CLOSE_X = "assets/ui/icon_close_x.png";
    public static final String UI_ICON_TROPHY = "assets/ui/icon_trophy.png";
    public static final String UI_ICON_TROPHY_SMALL = "assets/ui/icon_trophy_small.png";
    public static final String UI_PANEL = "assets/ui/panel.png";
    public static final String SHOP_ICON = "assets/shop/shop_icon.png";
    public static final String SAPLING_HEALTHY = "assets/tree/sapling_healthy_1.png";
    public static final String SAPLING_BURNT = "assets/tree/sapling_burnt_1.png";
    public static final String SHIELD_OVERLAY = "assets/effect/shield_overlay.png";
    public static final String DESTROYER_FROZEN = "assets/Destroyer/demon_frozen.png";

    // Palet warna permukaan dan latar belakang UI.
    public static final Color BG_DARK = new Color(0x12, 0x1C, 0x18);
    public static final Color BG_TRACK = new Color(0x0A, 0x12, 0x10);
    public static final Color BG_HEADER = new Color(0x1A, 0x28, 0x22);
    public static final Color BG_PANEL = new Color(0x1B, 0x24, 0x20);
    public static final Color BG_FIELD = new Color(0x20, 0x2C, 0x28);
    public static final Color BG_FIELD_TRANSLUCENT = new Color(0x08, 0x0F, 0x13, 0xD7);
    public static final Color BG_BUTTON_DEFAULT = new Color(0x2C, 0x3E, 0x32);
    public static final Color BG_BUTTON_GLOBAL = new Color(0x2E, 0x40, 0x36);
    public static final Color TRANSPARENT = new Color(0x00, 0x00, 0x00, 0x00);

    // Palet warna tipografi dan teks.
    public static final Color TEXT_CREAM = new Color(0xF4, 0xE2, 0xC2);
    public static final Color TEXT_CREAM_BRIGHT = new Color(0xFF, 0xF4, 0xDC);
    public static final Color TEXT_OLIVE = new Color(0xAB, 0xD3, 0x8D);
    public static final Color TEXT_MINT = new Color(0xC6, 0xE8, 0xA6);
    public static final Color TEXT_SOFT = new Color(0xD8, 0xE6, 0xD0);

    // Palet warna tombol tembaga dan ikon tutup.
    public static final Color COPPER_GRADIENT_TOP = new Color(0x79, 0x52, 0x34);
    public static final Color COPPER_GRADIENT_BOTTOM = new Color(0x4A, 0x2F, 0x1C);
    public static final Color COPPER_HIGHLIGHT = new Color(0xBA, 0x8A, 0x5C);
    public static final Color COPPER_CLOSE_BODY = new Color(0x68, 0x3E, 0x2A);
    public static final Color COPPER_RUST_ACCENT = new Color(0x7A, 0x4E, 0x33);
    public static final Color COPPER_RIM_BRONZE = new Color(0x8A, 0x66, 0x44);

    // Palet warna emas piala dan garis tepi gelap.
    public static final Color GOLD_LIGHT = new Color(0xF2, 0xD6, 0x88);
    public static final Color GOLD_MID = new Color(0xD4, 0xA8, 0x57);
    public static final Color OUTLINE_DARK = new Color(0x2A, 0x1B, 0x0E);
    public static final Color BG_CHAMPION = new Color(0x4A, 0x3A, 0x14);

    // Palet warna bingkai patina dan scrollbar.
    public static final Color PATINA_THUMB_BASE = new Color(0x4F, 0x64, 0x47);
    public static final Color PATINA_THUMB_HIGHLIGHT = new Color(0x8F, 0xA8, 0x7F);
    public static final Color PATINA_THUMB_SHADOW = new Color(0x24, 0x30, 0x20);
    public static final Color BORDER_MOSS = new Color(0x5C, 0x72, 0x4C);
    public static final Color BORDER_PATINA = new Color(0x52, 0x62, 0x46);
    public static final Color GRID_LINE = new Color(0x3A, 0x55, 0x45);

    private static final int MIN_SCALE_FACTOR = 1;
    private static final float MIN_FONT_SIZE_EXCLUSIVE = 0.0f;

    // Konstruktor privat mencegah instansiasi karena kelas ini murni berisi konstanta dan metode statis.
    private GameTheme() {
        throw new UnsupportedOperationException("GameTheme is a utility class and cannot be instantiated.");
    }

    /**
     * Memuat font TrueType bergaya piksel dari disk lalu menurunkannya ke ukuran yang diminta.
     *
     * <p>Kompleksitas Waktu: O(F), dengan F adalah ukuran berkas font dalam byte.
     * Kompleksitas Memori: O(F) untuk membaca dan mem-parsing tabel font.
     *
     * @param fontPath lokasi berkas {@code .ttf}
     * @param sizePx   ukuran font positif dan terbatas dalam piksel (kelipatan 8 direkomendasikan agar tajam)
     * @return objek {@link Font} dengan ukuran yang diminta
     * @throws IOException              jika berkas font gagal dibaca
     * @throws FontFormatException      jika berkas bukan format TrueType yang valid
     * @throws IllegalArgumentException jika {@code sizePx} bernilai tidak positif atau bukan angka terbatas
     */
    public static Font loadPixelFont(Path fontPath, float sizePx) throws IOException, FontFormatException {
        Objects.requireNonNull(fontPath, "fontPath must not be null");
        if (!Float.isFinite(sizePx) || sizePx <= MIN_FONT_SIZE_EXCLUSIVE) {
            throw new IllegalArgumentException("sizePx must be positive and finite, got: " + sizePx);
        }

        try (InputStream input = Files.newInputStream(fontPath)) {
            return Font.createFont(Font.TRUETYPE_FONT, input).deriveFont(sizePx);
        }
    }

    /**
     * Memperbesar gambar pixel-art sebesar faktor bilangan bulat memakai interpolasi nearest-neighbor
     * agar tepi piksel tidak buram seperti pada interpolasi bilinear.
     *
     * <p>Kompleksitas Waktu: O(W * H * S^2), dengan W dan H dimensi gambar sumber serta S adalah {@code scaleFactor}.
     * Kompleksitas Memori: O(W * H * S^2) untuk alokasi gambar ARGB hasil penskalaan.
     *
     * @param source      gambar pixel-art sumber
     * @param scaleFactor faktor perbesaran bilangan bulat (harus &gt;= 1)
     * @return objek {@link BufferedImage} baru hasil penskalaan
     * @throws IllegalArgumentException jika {@code scaleFactor < 1}
     * @throws ArithmeticException      jika dimensi hasil perkalian melebihi batas integer 32-bit
     */
    public static BufferedImage scaleNearestNeighbor(BufferedImage source, int scaleFactor) {
        Objects.requireNonNull(source, "source must not be null");
        if (scaleFactor < MIN_SCALE_FACTOR) {
            throw new IllegalArgumentException("scaleFactor must be >= 1, got: " + scaleFactor);
        }

        // Gunakan multiplyExact agar overflow integer pada faktor skala ekstrem langsung terdeteksi.
        int targetWidth = Math.multiplyExact(source.getWidth(), scaleFactor);
        int targetHeight = Math.multiplyExact(source.getHeight(), scaleFactor);

        BufferedImage scaled = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = scaled.createGraphics();
        try {
            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
            );
            g2.drawImage(source, 0, 0, targetWidth, targetHeight, null);
        } finally {
            g2.dispose();
        }
        return scaled;
    }
}
