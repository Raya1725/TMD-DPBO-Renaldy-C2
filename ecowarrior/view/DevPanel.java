package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Objects;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;

/**
 * Panel kontrol pengembang mengambang (non-modal) untuk pengujian fitur dan demonstrasi gim.
 *
 * <p>Panel dapat dibuka dan ditutup dengan tombol {@code F1} baik dari jendela gim maupun dari
 * dialog ini. Aktivasi mode dev menandai sesi permainan agar skor tidak disimpan ke leaderboard.
 */
public final class DevPanel extends JDialog {

    private static final String WINDOW_TITLE = "EcoWarrior - Dev Mode (F1)";
    private static final String ACTION_TOGGLE_DEV = "toggleDevPanel";

    private static final int PANEL_WIDTH = 300;
    private static final int PANEL_HEIGHT = 560;
    private static final int WINDOW_GAP_PX = 12;
    private static final int OUTER_PADDING_PX = 10;
    private static final int SECTION_GAP_PX = 8;
    private static final int GRID_GAP_PX = 6;
    private static final int TWO_COLUMNS = 2;

    private static final int ACHIEVEMENT_STEP = 100;
    private static final int STOCK_STEP = 5;
    private static final int UNIT_STEP = 1;

    private static final Color BG_COLOR = new Color(30, 34, 42);
    private static final Color SECTION_BG = new Color(40, 45, 56);
    private static final Color TEXT_COLOR = new Color(235, 240, 245);
    private static final Color DANGER_BG = new Color(150, 45, 45);
    private static final Font HEADER_FONT = new Font(Font.MONOSPACED, Font.BOLD, 12);
    private static final Font BUTTON_FONT = new Font(Font.MONOSPACED, Font.PLAIN, 11);

    private static final String[] FREE_ITEM_NAMES = {
            "SEED", "SHIELD", "SPEED_SHOES", "HOSE", "RAIN", "FREEZE", "EXTRA_WARRIOR"
    };

    private final DevCommandHandler handler;

    /**
     * Membuat panel kontrol pengembang non-modal yang diposisikan di sisi kanan jendela gim.
     *
     * <p>Kompleksitas Waktu: O(N), dengan N adalah jumlah tombol item gratis yang dibuat.
     * Kompleksitas Memori: O(N) untuk hierarki komponen Swing di dalam panel.
     *
     * @param owner   jendela gim induk; boleh {@code null} untuk pengujian mandiri
     * @param handler penerima callback perintah dev; tidak boleh {@code null}
     * @throws NullPointerException jika {@code handler} bernilai {@code null}
     */
    public DevPanel(Frame owner, DevCommandHandler handler) {
        super(owner, WINDOW_TITLE, false);
        this.handler = Objects.requireNonNull(handler, "handler must not be null");

        configureDialog(owner);
        setContentPane(buildRootContent());
        bindToggleShortcut();
    }

    /**
     * Mengubah status tampil panel dev dan menyelaraskan ulang posisinya di samping jendela induk.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     */
    public void toggleVisibility() {
        if (isVisible()) {
            setVisible(false);
            return;
        }
        positionBesideOwner();
        setVisible(true);
    }

    private void configureDialog(Frame owner) {
        // Sembunyikan alih-alih dispose agar panel bisa dibuka ulang cepat tanpa membangun UI dari awal.
        setDefaultCloseOperation(HIDE_ON_CLOSE);
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setMinimumSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setResizable(false);
        // Nonaktifkan fokus jendela agar klik tombol dev tidak mengambil alih fokus keyboard dari GamePanel.
        setFocusableWindowState(false);
        pack();
        if (owner != null) {
            positionBesideOwner();
        }
    }

    private void positionBesideOwner() {
        if (getOwner() == null) {
            return;
        }
        int targetX = getOwner().getX() + getOwner().getWidth() + WINDOW_GAP_PX;
        int targetY = getOwner().getY();
        setLocation(targetX, targetY);
    }

    private JComponent buildRootContent() {
        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBackground(BG_COLOR);
        container.setBorder(BorderFactory.createEmptyBorder(
                OUTER_PADDING_PX, OUTER_PADDING_PX, OUTER_PADDING_PX, OUTER_PADDING_PX
        ));

        container.add(buildProgressAndShopSection());
        container.add(Box.createVerticalStrut(SECTION_GAP_PX));
        container.add(buildFreeItemsSection());
        container.add(Box.createVerticalStrut(SECTION_GAP_PX));
        container.add(buildUnitsSection());
        container.add(Box.createVerticalStrut(SECTION_GAP_PX));
        container.add(buildWorldAndStateSection());

        JScrollPane scrollPane = new JScrollPane(container);
        scrollPane.setBorder(null);
        // Percepat guliran mouse wheel agar seluruh bagian tombol mudah dijangkau.
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    private JPanel buildProgressAndShopSection() {
        JPanel grid = createGridPanel(TWO_COLUMNS);
        grid.add(createButton("+100 Achievement", () -> handler.onAddAchievement(ACHIEVEMENT_STEP)));
        grid.add(createButton("Spawn Shop Now", handler::onSpawnShopNow));
        grid.add(createButton("+5 Bibit", () -> handler.onAddSeedStock(STOCK_STEP)));
        grid.add(createButton("+5 Pelindung", () -> handler.onAddShieldStock(STOCK_STEP)));
        grid.add(createButton("Buff Sepatu+Selang", handler::onActivateShoesAndHoseBuffs));
        return wrapSection("Progress & Shop", grid);
    }

    private JPanel buildFreeItemsSection() {
        JPanel grid = createGridPanel(TWO_COLUMNS);
        for (String itemName : FREE_ITEM_NAMES) {
            grid.add(createButton("Free: " + itemName, () -> handler.onGrantFreeItem(itemName)));
        }
        return wrapSection("Free Items", grid);
    }

    private JPanel buildUnitsSection() {
        JPanel grid = createGridPanel(TWO_COLUMNS);
        grid.add(createButton("+1 Destroyer", () -> handler.onAdjustDestroyerCount(UNIT_STEP)));
        grid.add(createButton("-1 Destroyer", () -> handler.onAdjustDestroyerCount(-UNIT_STEP)));
        grid.add(createButton("+1 Warrior", () -> handler.onAdjustWarriorCount(UNIT_STEP)));
        grid.add(createButton("-1 Warrior", () -> handler.onAdjustWarriorCount(-UNIT_STEP)));
        grid.add(createButton("1x Type 2", () -> handler.onForceDestroyerTypeTwo(false)));
        grid.add(createButton("All Type 2", () -> handler.onForceDestroyerTypeTwo(true)));
        grid.add(createButton("Freeze Destroyers", handler::onFreezeDestroyers));
        grid.add(createDangerButton("Kill All Destroyers", handler::onKillAllDestroyers));
        return wrapSection("Units & Destroyers", grid);
    }

    private JPanel buildWorldAndStateSection() {
        JPanel grid = createGridPanel(TWO_COLUMNS);
        grid.add(createButton("Burn All Fields", () -> handler.onSetAllFieldsBurnState(true)));
        grid.add(createButton("Extinguish All", () -> handler.onSetAllFieldsBurnState(false)));
        grid.add(createButton("Pause / Resume", handler::onTogglePause));
        grid.add(createDangerButton("Force Game Over", handler::onForceGameOver));
        return wrapSection("World & Flow", grid);
    }

    private JPanel createGridPanel(int columns) {
        JPanel panel = new JPanel(new GridLayout(0, columns, GRID_GAP_PX, GRID_GAP_PX));
        panel.setBackground(SECTION_BG);
        return panel;
    }

    private JPanel wrapSection(String title, JPanel content) {
        JPanel wrapper = new JPanel(new BorderLayout(0, GRID_GAP_PX));
        wrapper.setBackground(SECTION_BG);
        wrapper.setBorder(BorderFactory.createEmptyBorder(
                SECTION_GAP_PX, SECTION_GAP_PX, SECTION_GAP_PX, SECTION_GAP_PX
        ));

        JLabel label = new JLabel(title);
        label.setForeground(TEXT_COLOR);
        label.setFont(HEADER_FONT);

        wrapper.add(label, BorderLayout.NORTH);
        wrapper.add(content, BorderLayout.CENTER);
        return wrapper;
    }

    private JButton createButton(String label, Runnable action) {
        JButton button = new JButton(label);
        button.setFont(BUTTON_FONT);
        // Cegah tombol menahan fokus agar pintasan keyboard seperti Spasi/F1 tetap bekerja di jendela gim.
        button.setFocusable(false);
        button.addActionListener(event -> action.run());
        return button;
    }

    // Warna merah menandai aksi destruktif agar penguji tidak menekannya secara tidak sengaja.
    private JButton createDangerButton(String label, Runnable action) {
        JButton button = createButton(label, action);
        button.setBackground(DANGER_BG);
        button.setForeground(TEXT_COLOR);
        button.setOpaque(true);
        return button;
    }

    // Daftarkan F1 pada root pane dialog juga agar panel tetap bisa ditutup meski dialog sempat aktif.
    private void bindToggleShortcut() {
        JComponent root = getRootPane();
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), ACTION_TOGGLE_DEV);
        root.getActionMap().put(ACTION_TOGGLE_DEV, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                toggleVisibility();
            }
        });
    }
}
