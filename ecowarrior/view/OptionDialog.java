package view;

import java.awt.*;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JSlider;

public class OptionDialog extends JDialog{
    private static final int SLIDER_MIN = 0;
    private static final int SLIDER_MAX = 100;
    private Font pixelFont;

    public OptionDialog(JFrame owner, AudioPlayer audio, Font pixelFont){
        super(owner, "Option", true);
        this.pixelFont = pixelFont;
        JSlider slider = new JSlider(SLIDER_MIN, SLIDER_MAX, audio.getVolume());
        JLabel valueLabel = new JLabel("Volume: " + audio.getVolume());
        slider.addChangeListener(e -> {
            audio.setVolume(slider.getValue());
            valueLabel.setText("Volume: " + slider.getValue());
        });
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        setLayout(new BorderLayout());
        add(valueLabel, BorderLayout.NORTH);
        add(slider, BorderLayout.CENTER);
        add(closeButton, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }
}
