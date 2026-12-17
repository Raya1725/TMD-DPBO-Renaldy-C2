package view;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class GameOverDialog extends JDialog {

    public class GameOverPanel extends JPanel {
        private static final int PANEL_WIDTH = 520;
        private static final int PANEL_HEIGHT = 373;
        private static final int CROP_X = 79;
        private static final int CROP_Y = 72;
        private static final int CROP_WIDTH = 1042;
        private static final int CROP_HEIGHT = 747;
        private static final double[] VALUE_X_RATIOS = {0.707, 0.703, 0.564, 0.775};
        private static final double[] BASELINE_Y_RATIOS = {0.396, 0.490, 0.582, 0.676};
        private static final double VALUE_GAP_RATIO = 0.012;
        private static final double TEXT_HEIGHT_RATIO = 0.05;
        private static final String GAME_OVER_PATH = "assets/ui/GameOver.png";
        private final BufferedImage image;
        private final String[] values;
        private final BitMapFont font;

        public GameOverPanel(String username, int destroyer, int fire, int achievement, BitMapFont font){
            this.font = font;
            BufferedImage loaded = ImageLoader.load(GAME_OVER_PATH);
            this.values = new String[] {username, String.valueOf(destroyer), String.valueOf(fire), String.valueOf(achievement)};
            setOpaque(false);
            setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
            if(loaded == null){
                this.image = null;
            }
            else{
                this.image = loaded.getSubimage(CROP_X, CROP_Y, CROP_WIDTH, CROP_HEIGHT);
            }
            setLayout(null);
            JButton okButton = new JButton();
            okButton.setContentAreaFilled(false);
            okButton.setBorderPainted(false);
            okButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            int x = (int) (0.382 * PANEL_WIDTH);
            int lebar = (int) ((0.618 - 0.382) * PANEL_WIDTH);
            int y = (int) (0.802 * PANEL_HEIGHT);
            int tinggi = (int) ((0.926 - 0.802) * PANEL_HEIGHT);
            okButton.setBounds(x, y, lebar, tinggi);
            okButton.addActionListener(e -> GameOverDialog.this.dispose());
            add(okButton);
        }

        @Override
        public void paintComponent(Graphics g){
            super.paintComponent(g);
            if(image == null){
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.drawImage(image, 0, 0, getWidth(), getHeight(), null);
            int tinggi = (int) (TEXT_HEIGHT_RATIO * getHeight());
            for(int i = 0; i < values.length; i++){
                int x = (int) ((VALUE_X_RATIOS[i] + VALUE_GAP_RATIO) * getWidth());
                int y = (int) (BASELINE_Y_RATIOS[i] * getHeight());
                this.font.drawText(g2, values[i], x, y, tinggi);
            }
            g2.dispose();
        }
    }

    public GameOverDialog(JFrame owner, String username, int destroyer, int fire, int achievement, BitMapFont font){
        super(owner, true);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        GameOverPanel gameOverPanel = new GameOverPanel(username, destroyer, fire, achievement, font);
        setContentPane(gameOverPanel);
        pack();
        setLocationRelativeTo(owner);
    }
}