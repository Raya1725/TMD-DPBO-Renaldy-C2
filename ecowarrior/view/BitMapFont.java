package view;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public class BitMapFont {
    private static final String UPPER_FONT_PATH = "assets/font/upperFont.png";
    private static final String LOWER_FONT_PATH = "assets/font/lowerFont.png";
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
    private static final int CHAR_HEIGHT = 72;
    private static final int LETTER_SPACING = 8;
    private static final int SPACE_WIDTH = 40;
    private static class Glyph{
        private final BufferedImage image;
        private final int baseLineOffset;

        public Glyph(BufferedImage image, int baseLineOffset){
            this.image = image;
            this.baseLineOffset = baseLineOffset;
        }
    }
    private final Map<Character, Glyph> chars = new HashMap<>();

    public BitMapFont(){
        loadSheet(UPPER_FONT_PATH, UPPER_ROWS, UPPER_CHARS);
        loadSheet(LOWER_FONT_PATH, LOWER_ROWS, LOWER_CHARS);
    }

    private boolean isColumnEmpty(int x, int top, int bottom, BufferedImage image){
        for(int y = top; y < bottom; y++){
            if(image.getRGB(x, y) != 0){
                return false;
            }
        }
        return true;
    }

    private void cutRow(BufferedImage image, int[] row, String huruf){
        int x = 0;
        int start = 0;
        int offSet = row[2] - row[0];
        for(int i = 0; i < huruf.length(); i++){
            while(x < image.getWidth() && isColumnEmpty(x, row[0], row[1], image)){
                x++;
            }
            start = x;
            while(x < image.getWidth() && !isColumnEmpty(x, row[0], row[1], image)){
                x++;
            }
            BufferedImage glyphImage = image.getSubimage(start, row[0], x - start, row[1] - row[0]);
            chars.put(huruf.charAt(i), new Glyph(glyphImage, offSet));
        }
    }

    private void loadSheet(String path, int[][] rows, String[] huruf){
        BufferedImage image = ImageLoader.load(path);
        for(int i = 0; i < rows.length; i++){
            cutRow(image, rows[i], huruf[i]);
        }
    }

    public int getTextWidth(String text, int height){
        int total = 0;
        for(int i = 0; i < text.length(); i++){
            char huruf = text.charAt(i);
            Glyph g = chars.get(huruf);
            if(g == null){
                total += SPACE_WIDTH;
            }
            else{
                total += g.image.getWidth();
            }
            if(i > 0){
                total += LETTER_SPACING;
            }
        }
        double scale = (double) height / CHAR_HEIGHT;
        return (int) (Math.round(total * scale));
    }

    public void drawText (Graphics2D g, String text, int x, int baseLineY, int height){
        double scale = (double) height / CHAR_HEIGHT;
        double currentX = x;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        for(int i = 0; i < text.length(); i++){
            if(i > 0){
                currentX += (LETTER_SPACING * scale);
            }
            char huruf = text.charAt(i);
            Glyph gly = chars.get(huruf);
            if(gly == null){
                currentX += (SPACE_WIDTH * scale);
            }
            else{
               int lebar = (int) Math.round(gly.image.getWidth() * scale);
               int tinggi = (int) Math.round(gly.image.getHeight() * scale);
               int atas = (int) Math.round(baseLineY - gly.baseLineOffset * scale);
               g.drawImage(gly.image, (int) Math.round(currentX), atas, lebar, tinggi, null);
               currentX += (gly.image.getWidth() * scale);
            }
        }
    }

    public BufferedImage renderText(String text, int height){
        int lebar = getTextWidth(text, height);
        int tinggi = (int) Math.round(1.8 * height);
        int baseLine = (int) Math.round(1.4 * height);
        BufferedImage image = new BufferedImage(lebar, tinggi, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        drawText(g, text, 0, baseLine, height);
        g.dispose();
        return image;
    }
}
