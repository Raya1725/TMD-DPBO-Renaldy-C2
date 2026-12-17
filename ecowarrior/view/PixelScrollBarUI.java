package view;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

public class PixelScrollBarUI extends BasicScrollBarUI {

    public class ArrowButton extends JButton{
        private static final int DIMENSION_SIZE = 16;
        private static final int[] COORDINAT_X = {8, 4, 12};
        private static final int[] COORDINAT_Y = {4, 11, 11};
        private int orientation;

        public ArrowButton(int orientation){
            this.orientation = orientation;
            setPreferredSize(new Dimension(DIMENSION_SIZE, DIMENSION_SIZE));
            setBorderPainted(false);
        }

        @Override
        public void paintComponent(Graphics g){
            g.setColor(GameTheme.PATINA_THUMB_BASE);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(GameTheme.TEXT_OLIVE);
            g.fillPolygon(COORDINAT_X, COORDINAT_Y, 3);
        }
    }

    @Override
    public void paintTrack(Graphics g, JComponent j, Rectangle rectangle){
        g.setColor(GameTheme.BG_TRACK);
        g.fillRect(rectangle.x, rectangle.y, rectangle.width, rectangle.height);
    }

    @Override
    public void paintThumb(Graphics g, JComponent j, Rectangle rectangle){
        if(rectangle.isEmpty()){
            return;
        }
        g.setColor(GameTheme.PATINA_THUMB_BASE);
        g.fillRect(rectangle.x, rectangle.y, rectangle.width, rectangle.height);
        int kanan = rectangle.x + rectangle.width - 1;
        int bawah = rectangle.y + rectangle.height - 1;
        g.setColor(GameTheme.PATINA_THUMB_HIGHLIGHT);
        g.drawLine(rectangle.x, rectangle.y, kanan, rectangle.y);
        g.drawLine(rectangle.x, rectangle.y, rectangle.x, bawah);
        g.setColor(GameTheme.PATINA_THUMB_SHADOW);
        g.drawLine(rectangle.x, bawah, kanan, bawah);
        g.drawLine(kanan, rectangle.y, kanan, bawah);
    }

    @Override
    public JButton createDecreaseButton(int orientation){
        return new ArrowButton(orientation);
    }

    @Override
    public JButton createIncreaseButton(int orientation){
        return new ArrowButton(orientation);
    }
}
