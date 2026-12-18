package view;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class FramePanel extends JPanel {
    public static final int ATAS = 46;
    public static final int KIRI = 44;
    public static final int KANAN = 44;
    public static final int BAWAH = 46;
    private final BufferedImage frameImage;
    private final BufferedImage icon;

    public FramePanel(){
        this.frameImage = ImageLoader.load(GameTheme.UI_PANEL);
        this.icon = GameTheme.scaleNearestNeighbor(this.frameImage, GameTheme.PANEL_SCALE_FACTOR);
        setPreferredSize(new Dimension(GameTheme.PANEL_SCALED_WIDTH, GameTheme.PANEL_SCALED_HEIGHT));
    }

    @Override
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        g.setColor(GameTheme.BG_DARK);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.drawImage(icon, 0, 0, null);
    }
}
