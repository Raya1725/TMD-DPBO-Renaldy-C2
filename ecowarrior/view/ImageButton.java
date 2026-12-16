package view;

import javax.swing.*;
import java.awt.*;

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
}
