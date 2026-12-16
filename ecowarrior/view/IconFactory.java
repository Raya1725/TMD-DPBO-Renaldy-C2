package view;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class IconFactory {

    public static ImageIcon load(String path, int height){
        BufferedImage image = ImageLoader.load(path);
        if(image == null){
            return null;
        }
        return new ImageIcon(image.getScaledInstance(-1, height, Image.SCALE_SMOOTH));
    }
}
