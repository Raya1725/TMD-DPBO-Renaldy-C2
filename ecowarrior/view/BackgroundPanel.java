package view;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;

public class BackgroundPanel extends JPanel {
    private static final String IMAGE_PATH = "assets/menu_background.png";
    private final BufferedImage image;

    public BackgroundPanel(){
        this.image = ImageLoader.load(IMAGE_PATH);
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        if(image == null){
            return;
        }
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(image, 0, 0, getWidth(), getHeight(), null);
    }
}
