package view;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class LeaderboardCellRenderer extends DefaultTableCellRenderer {

    private ImageIcon trophy;

    public LeaderboardCellRenderer(){
        this.trophy = new ImageIcon(ImageLoader.load(GameTheme.UI_ICON_TROPHY));
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column){
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setOpaque(true);
        setForeground(GameTheme.TEXT_SOFT);
        setHorizontalAlignment(SwingConstants.CENTER);
        if(row == 0){
            setBackground(GameTheme.BG_CHAMPION);
            setForeground(GameTheme.GOLD_LIGHT);
            if(column == 0){
                setIcon(trophy);
            }
            else{
                setIcon(null);
            }
        }
        else if(row % 2 == 0){
            setBackground(GameTheme.BG_DARK);
            setForeground(GameTheme.TEXT_SOFT);
        }
        else{
            setBackground(GameTheme.BG_PANEL);
            setForeground(GameTheme.TEXT_SOFT);
        }
        return this;
    }
}
