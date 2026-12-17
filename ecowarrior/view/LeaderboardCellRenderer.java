package view;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class LeaderboardCellRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column){
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setOpaque(true);
        setForeground(GameTheme.TEXT_SOFT);
        setHorizontalAlignment(SwingConstants.CENTER);
        if(row % 2 == 0){
            setBackground(GameTheme.BG_DARK);
        }
        else{
            setBackground(GameTheme.BG_PANEL);
        }
        return this;
    }
}
