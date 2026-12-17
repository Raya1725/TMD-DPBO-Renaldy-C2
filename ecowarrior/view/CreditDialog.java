package view;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class CreditDialog extends JDialog{
    private static final String[] CREDITS = {

    };
    private static final int DIALOG_WIDTH = 450;
    private static final int DIALOG_HEIGHT = 250;
    private Font pixelFont;

    public CreditDialog(JFrame owner, Font pixelFont){
        this.pixelFont = pixelFont;
        super(owner, "Credit", true);
        JTextArea area = new JTextArea(String.join("\n", CREDITS));
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        setLayout(new BorderLayout());
        add(new JScrollPane(area), BorderLayout.CENTER);
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        add(closeButton, BorderLayout.SOUTH);
        setSize(DIALOG_WIDTH, DIALOG_HEIGHT);
        setLocationRelativeTo(owner);
    }
}
