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
 * Immutable theme constants and pixel-art utilities for the Swing UI.
 * Centralizes colors, panel scaling metrics, and asset paths matching
 * {@code paket_aset_cara3.zip} and custom-painted Swing components.
 */
public final class GameTheme {

    // Panel geometry (2x integer scale preserves crisp pixel edges without 9-slice metrics)
    public static final int PANEL_SOURCE_WIDTH = 336;
    public static final int PANEL_SOURCE_HEIGHT = 194;
    public static final int PANEL_SCALE_FACTOR = 2;
    public static final int PANEL_SCALED_WIDTH = PANEL_SOURCE_WIDTH * PANEL_SCALE_FACTOR;
    public static final int PANEL_SCALED_HEIGHT = PANEL_SOURCE_HEIGHT * PANEL_SCALE_FACTOR;

    // Asset paths relative to project root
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

    // Surfaces & backgrounds
    public static final Color BG_DARK = new Color(0x12, 0x1C, 0x18);
    public static final Color BG_TRACK = new Color(0x0A, 0x12, 0x10);
    public static final Color BG_HEADER = new Color(0x1A, 0x28, 0x22);
    public static final Color BG_PANEL = new Color(0x1B, 0x24, 0x20);
    public static final Color BG_FIELD = new Color(0x20, 0x2C, 0x28);
    public static final Color BG_FIELD_TRANSLUCENT = new Color(0x08, 0x0F, 0x13, 0xD7);
    public static final Color BG_BUTTON_DEFAULT = new Color(0x2C, 0x3E, 0x32);
    public static final Color BG_BUTTON_GLOBAL = new Color(0x2E, 0x40, 0x36);
    public static final Color TRANSPARENT = new Color(0x00, 0x00, 0x00, 0x00);

    // Typography & caret
    public static final Color TEXT_CREAM = new Color(0xF4, 0xE2, 0xC2);
    public static final Color TEXT_CREAM_BRIGHT = new Color(0xFF, 0xF4, 0xDC);
    public static final Color TEXT_OLIVE = new Color(0xAB, 0xD3, 0x8D);
    public static final Color TEXT_MINT = new Color(0xC6, 0xE8, 0xA6);
    public static final Color TEXT_SOFT = new Color(0xD8, 0xE6, 0xD0);

    // Copper button & close icon palette
    public static final Color COPPER_GRADIENT_TOP = new Color(0x79, 0x52, 0x34);
    public static final Color COPPER_GRADIENT_BOTTOM = new Color(0x4A, 0x2F, 0x1C);
    public static final Color COPPER_HIGHLIGHT = new Color(0xBA, 0x8A, 0x5C);
    public static final Color COPPER_CLOSE_BODY = new Color(0x68, 0x3E, 0x2A);
    public static final Color COPPER_RUST_ACCENT = new Color(0x7A, 0x4E, 0x33);
    public static final Color COPPER_RIM_BRONZE = new Color(0x8A, 0x66, 0x44);

    // Gold trophy & pixel outline palette
    public static final Color GOLD_LIGHT = new Color(0xF2, 0xD6, 0x88);
    public static final Color GOLD_MID = new Color(0xD4, 0xA8, 0x57);
    public static final Color OUTLINE_DARK = new Color(0x2A, 0x1B, 0x0E);
    public static final Color BG_CHAMPION = new Color(0x4A, 0x3A, 0x14);

    // Patina borders & scrollbar palette
    public static final Color PATINA_THUMB_BASE = new Color(0x4F, 0x64, 0x47);
    public static final Color PATINA_THUMB_HIGHLIGHT = new Color(0x8F, 0xA8, 0x7F);
    public static final Color PATINA_THUMB_SHADOW = new Color(0x24, 0x30, 0x20);
    public static final Color BORDER_MOSS = new Color(0x5C, 0x72, 0x4C);
    public static final Color BORDER_PATINA = new Color(0x52, 0x62, 0x46);
    public static final Color GRID_LINE = new Color(0x3A, 0x55, 0x45);

    private static final int MIN_SCALE_FACTOR = 1;
    private static final float MIN_FONT_SIZE_EXCLUSIVE = 0.0f;

    private GameTheme() {
        throw new UnsupportedOperationException("GameTheme is a utility class and cannot be instantiated.");
    }

    /**
     * Loads a TrueType pixel font from disk and derives it to the requested size.
     *
     * <p>Time complexity: O(F), where F is the font file size in bytes.
     * Space complexity: O(F) to buffer and parse font tables.
     *
     * @param fontPath path to the {@code .ttf} file
     * @param sizePx   positive finite font size in pixels (use multiples of 8 for crisp 8x8 pixels)
     * @return derived {@link Font} instance
     * @throws IOException         if the font file cannot be read
     * @throws FontFormatException if the file is not a valid TrueType font
     * @throws IllegalArgumentException if {@code sizePx} is not positive and finite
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
     * Scales a pixel-art image by an integer factor using nearest-neighbor sampling
     * to prevent bilinear blur on sharp pixel edges.
     *
     * <p>Time complexity: O(W * H * S^2), where W and H are source dimensions and S is {@code scaleFactor}.
     * Space complexity: O(W * H * S^2) for the allocated ARGB output image.
     *
     * @param source      source pixel-art image
     * @param scaleFactor integer magnification factor (must be &gt;= 1)
     * @return newly allocated scaled {@link BufferedImage}
     * @throws IllegalArgumentException if {@code scaleFactor < 1}
     * @throws ArithmeticException      if scaled dimensions overflow 32-bit integers
     */
    public static BufferedImage scaleNearestNeighbor(BufferedImage source, int scaleFactor) {
        Objects.requireNonNull(source, "source must not be null");
        if (scaleFactor < MIN_SCALE_FACTOR) {
            throw new IllegalArgumentException("scaleFactor must be >= 1, got: " + scaleFactor);
        }

        // Guard against silent integer overflow on extreme scale factors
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