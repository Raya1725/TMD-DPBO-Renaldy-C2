package view;

import java.awt.*;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JSlider;

/**
 * Dialog modal pengaturan untuk mengubah tingkat volume audio latar secara langsung.
 */
public class OptionDialog extends JDialog {
    private static final int SLIDER_MIN = 0;
    private static final int SLIDER_MAX = 100;
    private Font pixelFont;

    /**
     * Membuat dialog pengaturan volume yang tersinkronisasi secara real-time dengan {@link AudioPlayer}.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param owner     jendela induk pemilik dialog
     * @param audio     pemutar audio yang volumenya akan dibaca dan diubah
     * @param pixelFont font piksel tema aplikasi
     */
    public OptionDialog(JFrame owner, AudioPlayer audio, Font pixelFont) {
        super(owner, "Option", true);
        this.pixelFont = pixelFont;
        // Inisialisasi posisi slider sesuai volume aktual agar tampilan tidak bertentangan dengan suara saat ini.
        JSlider slider = new JSlider(SLIDER_MIN, SLIDER_MAX, audio.getVolume());
        JLabel valueLabel = new JLabel("Volume: " + audio.getVolume());
        // Perubahan langsung diterapkan saat slider digeser agar pengguna segera mendengar hasil penyesuaian.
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
