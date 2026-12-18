package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

/**
 * Dialog modal bergaya pixel-art untuk menampilkan atribusi aset dan kreator gim.
 *
 * <p>Dialog ini tidak memiliki bingkai bawaan OS ({@code undecorated}), dapat digeser dengan mouse,
 * dan dapat ditutup melalui tombol tutup maupun tombol {@code ESC}.
 */
public class CreditDialog extends JDialog {
    private static final String DIALOG_TITLE = "Credit";
    private static final String HEADER_TITLE = "CREDIT";
    private static final String CLOSE_ICON_FALLBACK = "X";
    private static final String CLOSE_BUTTON_TEXT = "Close";
    private static final String VALUE_PREFIX = ": ";
    // Dua spasi sejajar persis dengan ": " pada font monospace (RetroPixelMono).
    private static final String SUBLINE_INDENT = "  ";

    private static final int TITLE_TEXT_HEIGHT = 16;
    private static final int HEADER_SIDE_STRUT = 24;
    private static final int ICON_SCALE = 1;
    private static final float CREDIT_FONT_SIZE = 9f;
    private static final int BODY_PADDING_TOP = 14;
    private static final int BODY_PADDING_SIDE = 12;
    private static final int BODY_PADDING_BOTTOM = 12;
    private static final int ROW_TOP_GAP = 4;
    private static final int SUBLINE_GAP = 2;
    private static final int GROUP_BOTTOM_GAP = 8;
    private static final int COLUMN_GAP = 8;
    private static final int ENTRY_MIN_FIELDS = 2;
    private static final int CONTACT_INDEX = 2;

    // Format tiap entri: {peran/aset, kreator, kontak/tautan}.
    // Dipisah ke sub-baris agar lebar teks tetap muat di dalam bingkai FramePanel.
    private static final String[][] CREDITS = {
            {"Background", "Eder Muniz", "edermunizz.itch.io"},
            {"Music / BGM", "AlkaKrab", "alkakrab04@gmail.com"}
    };

    private Point pressPoint;

    /**
     * Membuat dialog kredit modal yang menampilkan daftar atribusi aset di dalam bingkai pixel-art.
     *
     * <p>Kompleksitas Waktu: O(N), dengan N adalah jumlah entri pada {@code CREDITS}.
     * Kompleksitas Memori: O(N) untuk komponen label Swing yang dibuat.
     *
     * @param owner     jendela induk pemilik dialog; boleh {@code null}
     * @param font      font bitmap untuk merender judul header; boleh {@code null}
     * @param pixelFont font dasar yang akan disesuaikan ukurannya untuk isi kredit; boleh {@code null}
     */
    public CreditDialog(JFrame owner, BitMapFont font, Font pixelFont) {
        super(owner, DIALOG_TITLE, true);
        setUndecorated(true);
        setResizable(false);

        FramePanel panel = createFramePanel();
        setContentPane(panel);

        Font bodyFont = resolveBodyFont(pixelFont);
        panel.add(buildHeader(font), BorderLayout.NORTH);
        panel.add(buildBody(bodyFont), BorderLayout.CENTER);
        panel.add(buildFooter(), BorderLayout.SOUTH);

        bindEscapeToClose();
        enableWindowDrag(panel);
        pack();
        setLocationRelativeTo(owner);
    }

    // Menambahkan padding sesuai ketebalan tepi bingkai agar konten tidak menimpa border gambar.
    private FramePanel createFramePanel() {
        FramePanel panel = new FramePanel();
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(
                FramePanel.ATAS, FramePanel.KIRI, FramePanel.BAWAH, FramePanel.KANAN
        ));
        return panel;
    }

    private Font resolveBodyFont(Font pixelFont) {
        if (pixelFont == null) {
            return new Font(Font.MONOSPACED, Font.PLAIN, Math.round(CREDIT_FONT_SIZE));
        }
        return pixelFont.deriveFont(CREDIT_FONT_SIZE);
    }

    private JPanel buildHeader(BitMapFont font) {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = (font != null)
                ? new JLabel(new ImageIcon(font.renderText(HEADER_TITLE, TITLE_TEXT_HEIGHT)))
                : new JLabel(HEADER_TITLE);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        header.add(title, BorderLayout.CENTER);

        ImageButton closeIcon = new ImageButton(GameTheme.UI_ICON_CLOSE_X, CLOSE_ICON_FALLBACK, ICON_SCALE);
        closeIcon.addActionListener(e -> dispose());
        header.add(closeIcon, BorderLayout.EAST);
        // Penyeimbang di sisi kiri agar posisi judul tetap tepat di tengah secara horizontal.
        header.add(Box.createHorizontalStrut(HEADER_SIDE_STRUT), BorderLayout.WEST);
        return header;
    }

    private JPanel buildBody(Font bodyFont) {
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(
                BODY_PADDING_TOP, BODY_PADDING_SIDE, BODY_PADDING_BOTTOM, BODY_PADDING_SIDE
        ));

        int currentRow = 0;
        for (String[] entry : CREDITS) {
            currentRow += addCreditEntry(body, bodyFont, currentRow, entry);
        }
        return body;
    }

    // Mengembalikan jumlah baris grid yang terpakai (1 tanpa kontak, 2 jika ada sub-baris kontak).
    private int addCreditEntry(JPanel body, Font bodyFont, int startRow, String[] entry) {
        if (entry == null || entry.length < ENTRY_MIN_FIELDS) {
            return 0;
        }
        boolean hasContact = entry.length > CONTACT_INDEX && entry[CONTACT_INDEX] != null && !entry[CONTACT_INDEX].isBlank();
        int mainBottomGap = hasContact ? SUBLINE_GAP : GROUP_BOTTOM_GAP;

        // Insets harus dipasang sebelum body.add() agar GridBagLayout menerapkannya pada sel yang tepat.
        GridBagConstraints leftConstraints = createConstraints(0, startRow, 0, new Insets(ROW_TOP_GAP, 0, mainBottomGap, COLUMN_GAP));
        body.add(createLabel(entry[0], bodyFont, GameTheme.TEXT_OLIVE), leftConstraints);

        GridBagConstraints rightConstraints = createConstraints(1, startRow, 1, new Insets(ROW_TOP_GAP, 0, mainBottomGap, 0));
        body.add(createLabel(VALUE_PREFIX + entry[1], bodyFont, GameTheme.TEXT_SOFT), rightConstraints);

        if (!hasContact) {
            return 1;
        }

        GridBagConstraints contactConstraints = createConstraints(1, startRow + 1, 1, new Insets(0, 0, GROUP_BOTTOM_GAP, 0));
        body.add(createLabel(SUBLINE_INDENT + entry[CONTACT_INDEX], bodyFont, GameTheme.TEXT_SOFT), contactConstraints);
        return 2;
    }

    private GridBagConstraints createConstraints(int gridX, int gridY, double weightX, Insets insets) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = gridX;
        constraints.gridy = gridY;
        constraints.weightx = weightX;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = insets;
        return constraints;
    }

    private JLabel createLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    private JPanel buildFooter() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setOpaque(false);
        ImageButton close = new ImageButton(
                GameTheme.UI_BTN_CLOSE,
                GameTheme.UI_BTN_CLOSE_HOVER,
                GameTheme.UI_ICON_CLOSE_X,
                ICON_SCALE,
                CLOSE_BUTTON_TEXT
        );
        close.addActionListener(e -> dispose());
        bottom.add(close);
        return bottom;
    }

    private void bindEscapeToClose() {
        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    // Karena dialog bersifat undecorated, interaksi drag manual diperlukan agar jendela tetap bisa dipindahkan.
    private void enableWindowDrag(JComponent dragArea) {
        MouseAdapter drag = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                pressPoint = e.getPoint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (pressPoint == null) {
                    return;
                }
                setLocation(e.getXOnScreen() - pressPoint.x, e.getYOnScreen() - pressPoint.y);
            }
        };
        dragArea.addMouseListener(drag);
        dragArea.addMouseMotionListener(drag);
    }
}
