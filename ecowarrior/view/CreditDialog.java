package view;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

public class CreditDialog extends JDialog{
    private static final String[][] CREDITS = {
            {"ambatukan", "Ambatuk"}
    };
    private Font pixelFont;
    private Point pressPoint;

    public CreditDialog(JFrame owner, BitMapFont font, Font pixelFont){
        super(owner, "Credit", true);
        setUndecorated(true);
        setResizable(false);
        this.pixelFont = pixelFont;
        FramePanel panel = new FramePanel();
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(FramePanel.ATAS, FramePanel.KIRI, FramePanel.BAWAH, FramePanel.KANAN));
        setContentPane(panel);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel(new ImageIcon(font.renderText("CREDIT", 16)));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        header.add(title, BorderLayout.CENTER);
        ImageButton image = new ImageButton(GameTheme.UI_ICON_CLOSE_X, "X", 1);
        image.addActionListener(e -> dispose());
        header.add(image, BorderLayout.EAST);
        header.add(Box.createHorizontalStrut(24), BorderLayout.WEST);
        panel.add(header, BorderLayout.NORTH);
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(14, 12, 12, 12));
        for(int i = 0; i < CREDITS.length; i++){
            JLabel kiri = new JLabel();
            kiri.setFont(pixelFont);
            kiri.setText(CREDITS[i][0]);
            kiri.setForeground(GameTheme.TEXT_OLIVE);
            JLabel kanan = new JLabel();
            kanan.setFont(pixelFont);
            kanan.setText(": " + CREDITS[i][1]);
            kanan.setForeground(GameTheme.TEXT_SOFT);
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = i;
            c.anchor = GridBagConstraints.WEST;
            c.gridx = 0;
            c.weightx = 0;
            body.add(kiri, c);
            c.gridx = 1;
            c.weightx = 1;
            body.add(kanan, c);
            c.insets = new Insets(4, 0, 4, 8);
        }
        panel.add(body, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setOpaque(false);
        ImageButton close = new ImageButton(GameTheme.UI_BTN_CLOSE, GameTheme.UI_BTN_CLOSE_HOVER, GameTheme.UI_ICON_CLOSE_X, 1, "Close");
        close.addActionListener(e -> dispose());
        bottom.add(close);
        panel.add(bottom, BorderLayout.SOUTH);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        MouseAdapter drag = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                super.mousePressed(e);
                pressPoint = e.getPoint();
            }
            @Override
            public void mouseDragged(MouseEvent e) {
                super.mouseDragged(e);
                setLocation(e.getXOnScreen() - pressPoint.x, e.getYOnScreen() - pressPoint.y);
            }
        };
        panel.addMouseListener(drag);
        panel.addMouseMotionListener(drag);
        pack();
        setLocationRelativeTo(owner);

    }
}
