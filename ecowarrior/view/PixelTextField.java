package view;

import javax.swing.*;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultCaret;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

public class PixelTextField extends JTextField {

    public class BlockCaret extends DefaultCaret {

        @Override
        public void paint(Graphics g){
            try{
                if(isVisible()){
                    Rectangle2D recta = getComponent().modelToView2D((getDot()));
                    int blockWidth = getComponent().getFontMetrics(getComponent().getFont()).charWidth('0');
                    g.setColor(getComponent().getCaretColor());
                    g.fillRect((int) Math.round(recta.getX()), (int) Math.round(recta.getY()), (int) Math.round(recta.getWidth()), (int) Math.round(recta.getHeight()));
                }
            }catch (BadLocationException e){
                return;
            }
        }

        @Override
        public void damage(Rectangle r){
            if(r == null){
                return;
            }
            x = r.x;
            y = r.y;
            width = getComponent().getFontMetrics(getComponent().getFont()).charWidth('0');
            height = r.height;
            repaint();
        }
    }


    public PixelTextField(Font pixelFont){
        setOpaque(false);
        setFont(pixelFont);
        setForeground(GameTheme.TEXT_MINT);
        setCaretColor(GameTheme.TEXT_OLIVE);
        setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 16));
        setCaret(new BlockCaret());
        getCaret().setBlinkRate(500);
    }

    @Override
    public void paintComponent(Graphics g){
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(GameTheme.BG_FIELD_TRANSLUCENT);
        g2.fillRect(2,2, getWidth() - 4, getHeight() - 4);
        g2.setColor((GameTheme.OUTLINE_DARK));
        g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
        g2.setColor(GameTheme.COPPER_RIM_BRONZE);
        g2.drawLine(1, 1, getWidth() - 2, 1);
        g2.drawLine(1, 1, 1, getHeight() - 2);
        g2.setColor(GameTheme.BORDER_PATINA);
        g2.drawRect(2, 2, getWidth() - 5, getHeight() - 5);
        g2.dispose();
        super.paintComponent(g);
    }
}

