package view;

import java.awt.Dimension;
import java.awt.Image;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;

public class SpriteButton extends JButton{
    private static final int PRESSED_OFFSET_X = 160;

    public SpriteButton(BufferedImage sheet, int x, int y, int width, int height, int scale, String fallBackText){
        if(sheet == null){
            setText(fallBackText);
            return;
        }
        setIcon(createIcon(sheet, x, y, width, height, scale));
        setPressedIcon(createIcon(sheet, x + PRESSED_OFFSET_X, y, width, height, scale));
        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorder(BorderFactory.createEmptyBorder());
        Dimension size = new Dimension(width * scale, height * scale);
        setPreferredSize(size);
        setMaximumSize(size);
        setToolTipText(fallBackText);
    }

    private ImageIcon createIcon(BufferedImage sheet, int x, int y, int width, int height, int scale){
        BufferedImage part = sheet.getSubimage(x, y, width, height);
        Image scaled = part.getScaledInstance(width * scale, height * scale, Image.SCALE_REPLICATE);
        return new ImageIcon(scaled);
    }

}
