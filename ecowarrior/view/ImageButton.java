package view;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class ImageButton extends JButton {

    public ImageButton(String path, int height, String fallBackText){
        ImageIcon icon = IconFactory.load(path, height);
        if(icon == null){
            setText(fallBackText);
            return;
        }
        setIcon(icon);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorder(BorderFactory.createEmptyBorder());
        setToolTipText(fallBackText);
        setPreferredSize(new Dimension(icon.getIconWidth(), icon.getIconHeight()));
        setMaximumSize(new Dimension(icon.getIconWidth(), icon.getIconHeight()));
    }

    public ImageButton(String normalPath, String hoverPath, String pressedPath, int scale, String fallBackText){
        BufferedImage normalImage = ImageLoader.load(normalPath);
        BufferedImage hoverImage = ImageLoader.load(hoverPath);
        BufferedImage pressedImage = ImageLoader.load(pressedPath);
        if(normalImage == null){
            setText(fallBackText);
            return;
        }
        if(hoverImage == null){
            setText(fallBackText);
            return;
        }
        if(pressedImage == null){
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

    public ImageButton(String path, String fallBackText, int scale){
        BufferedImage image = ImageLoader.load(path);
        if(image == null){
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
