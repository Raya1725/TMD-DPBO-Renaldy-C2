package view;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class LeaderboardHeaderRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column){
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setOpaque(true);
        setBackground(GameTheme.BG_HEADER);
        setForeground(GameTheme.TEXT_OLIVE);
        String text = value.toString().toUpperCase();
        setText(text);
        setBorder(BorderFactory.createMatteBorder(0, 1, 2, 2, GameTheme.BORDER_PATINA));

        return this;
    }
}
