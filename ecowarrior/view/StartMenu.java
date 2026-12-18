package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import intent.*;
import java.awt.image.BufferedImage;

/**
 * Jendela menu utama EcoWarrior yang menampilkan papan skor (leaderboard),
 * kolom input username, serta tombol navigasi ke permainan, pengaturan, kredit, dan keluar.
 *
 * <p>Alur perubahan data menu dikelola secara searah melalui {@link TachievementReducer}
 * agar pemuatan dan penyimpanan skor terpisah dari kode antarmuka.
 */
public class StartMenu extends JFrame {
    private static final String[] COLUMN_NAME = {"username", "Destroyer", "Fire", "Achievement"};
    private static final int[] COLUMN_SIZE = {180, 80, 60, 100};
    private static final String TITLE = "EcoWarrior";
    private static final int MENU_WIDTH = 800;
    private static final int MENU_HEIGHT = 600;
    private static final int BUTTON_WIDTH = 160;
    private static final int BUTTON_GAP = 12;
    private static final int RIGHT_PANEL_GAP = 20;
    private static final int MARGIN_SIDE = 40;
    private static final int MARGIN_TOP = 10;
    private static final int MARGIN_BOTTOM = 30;
    private static final int ROW_HEIGHT = 24;
    private static final int USERNAME_FIELD_WIDTH = 200;
    private static final int USERNAME_FIELD_HEIGHT = 28;
    private static final int BUTTON_HEIGHT = 40;
    private static final int LOGO_HEIGHT = 32;
    private static final int LOGO_GAP = 4;
    private static final int PANEL_WIDTH = 504;
    private static final int PANEL_HEIGHT = 291;
    private static final int PLANK_WIDTH = 220;
    private static final int PLANK_HEIGHT = 52;
    private static final String TITLE_PATH = "assets/ui/title.png";
    private static final String PANEL_PATH = "assets/ui/panel.png";
    private static final String PLANK_PATH = "assets/ui/plank.png";
    private static final String PLAY_LOGO_PATH = "assets/ui/logo_play.png";
    private static final String PLAY_BTN_PATH = "assets/ui/btn_play.png";
    private static final String PLAY_PRESSED_SHEET_PATH = "assets/ui/play_pressed.png";
    private static final String OPTION_LOGO_PATH = "assets/ui/logo_option.png";
    private static final String OPTION_BTN_PATH = "assets/ui/btn_option.png";
    private static final String OPTION_PRESSED_SHEET_PATH = "assets/ui/option_pressed.png";
    private static final String CREDIT_LOGO_PATH = "assets/ui/logo_credit.png";
    private static final String CREDIT_BTN_PATH = "assets/ui/btn_credit.png";
    private static final String QUIT_LOGO_PATH = "assets/ui/logo_quit.png";
    private static final String QUIT_BTN_PATH = "assets/ui/btn_quit.png";
    private static final String QUIT_PRESSED_SHEET_PATH = "assets/ui/quit_pressed.png";
    private static final int USERNAME_LABEL_TEXT_HEIGHT = 16;
    private static final int SIGN_SCALE = 2;

    private final TachievementState currentState;
    private final TachievementReducer reducer;
    private final DefaultTableModel tableModel;
    private final JTable scoreBoard;
    private final JTextField usernameField;
    private final JButton playButton;
    private final JButton quitButton;
    private final AudioPlayer audio;
    private final JButton optionButton;
    private final JButton creditButton;
    private final BitMapFont font;
    private final Font pixelFont;
    private final Font fontBaru;

    /**
     * Membangun jendela menu utama lengkap dengan tabel leaderboard, panel tombol bawah,
     * serta pengait aksi masing-masing tombol.
     *
     * <p>Kompleksitas Waktu: O(A), dengan A adalah ukuran seluruh aset ikon dan gambar yang dimuat.
     * Kompleksitas Memori: O(A) untuk menyimpan aset gambar dan struktur komponen Swing.
     *
     * @param audio     pemutar musik latar (BGM) yang digunakan menu utama
     * @param font      font bitmap untuk label judul dan teks pixel-art
     * @param pixelFont font TrueType piksel untuk isi tabel leaderboard dan kolom username
     */
    public StartMenu(AudioPlayer audio, BitMapFont font, Font pixelFont) {
        this.audio = audio;
        this.currentState = new TachievementState();
        this.reducer = new TachievementReducer();
        this.tableModel = new DefaultTableModel(COLUMN_NAME, 0);
        this.scoreBoard = new JTable(tableModel);
        this.font = font;
        this.pixelFont = pixelFont;
        setupTableAppearance();
        fontBaru = pixelFont.deriveFont(8f);

        this.usernameField = new PixelTextField(pixelFont);
        this.playButton = new ImageButton(PLAY_BTN_PATH, BUTTON_HEIGHT, "Play");
        this.quitButton = new ImageButton(QUIT_BTN_PATH, BUTTON_HEIGHT, "Quit");
        this.optionButton = new ImageButton(OPTION_BTN_PATH, BUTTON_HEIGHT, "Option");
        this.creditButton = new ImageButton(CREDIT_BTN_PATH, BUTTON_HEIGHT, "Credit");

        styleButton(playButton);
        styleButton(optionButton);
        styleButton(creditButton);
        styleButton(quitButton);
        buildLayout();
        setupAction();
        setTitle(TITLE);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    // Mengatur tampilan tabel leaderboard menjadi read-only dengan renderer tema pixel-art.
    private void setupTableAppearance() {
        // Nonaktifkan editor sel agar pemain tidak dapat mengedit isi skor secara langsung di tabel.
        scoreBoard.setDefaultEditor(Object.class, null);
        scoreBoard.setOpaque(false);
        scoreBoard.setForeground(GameTheme.TEXT_SOFT);
        scoreBoard.setShowGrid(true);
        scoreBoard.setGridColor(GameTheme.GRID_LINE);
        scoreBoard.setRowHeight(ROW_HEIGHT);
        scoreBoard.setRowSelectionAllowed(false);
        scoreBoard.setFocusable(false);
        // Ukuran 8f menjaga ketajaman piksel pada font RetroPixelMono.
        scoreBoard.setFont(pixelFont.deriveFont(8f));
        LeaderboardCellRenderer rendererCell = new LeaderboardCellRenderer();
        scoreBoard.setDefaultRenderer(Object.class, rendererCell);
        for (int i = 0; i < COLUMN_SIZE.length; i++) {
            scoreBoard.getColumnModel().getColumn(i).setPreferredWidth(COLUMN_SIZE[i]);
        }

        LeaderboardHeaderRenderer rendererHeader = new LeaderboardHeaderRenderer();
        JTableHeader header = scoreBoard.getTableHeader();
        header.setDefaultRenderer(rendererHeader);
        header.setReorderingAllowed(false);
    }

    // Menyusun latar hutan, logo judul, bingkai papan skor di tengah, dan baris kontrol di bagian bawah.
    private void buildLayout() {
        BackgroundPanel background = new BackgroundPanel();
        background.setPreferredSize(new Dimension(MENU_WIDTH, MENU_HEIGHT));
        setContentPane(background);
        setLayout(new BorderLayout());

        BufferedImage image = ImageLoader.load(TITLE_PATH);
        JLabel titleLabel;
        if (image != null) {
            titleLabel = new JLabel(new ImageIcon(image));
        } else {
            titleLabel = new JLabel(TITLE);
            titleLabel.setForeground(Color.WHITE);
        }
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(titleLabel, BorderLayout.NORTH);
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(
                MARGIN_TOP, MARGIN_SIDE, MARGIN_BOTTOM, MARGIN_SIDE
        ));
        ImagePanel panel = new ImagePanel(PANEL_PATH, PANEL_WIDTH, PANEL_HEIGHT);
        panel.setLayout(new BorderLayout());
        // Padding disesuaikan dengan area dalam gambar panel.png berukuran 504x291 agar tabel tidak menimpa bingkai.
        panel.setBorder(BorderFactory.createEmptyBorder(69, 42, 36, 42));
        JScrollPane scrollPane = new JScrollPane(scoreBoard);
        panel.add(scrollPane);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setColumnHeaderView(scoreBoard.getTableHeader());
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getColumnHeader().setOpaque(false);
        // SIMPLE_SCROLL_MODE mencegah artefak visual saat menggulir viewport yang transparan.
        scrollPane.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        scrollPane.getVerticalScrollBar().setUI(new PixelScrollBarUI());
        centerPanel.add(buildBottomPanel(), BorderLayout.SOUTH);
        JPanel holder = new JPanel(new GridBagLayout());
        holder.setOpaque(false);
        holder.add(panel);
        centerPanel.add(holder, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    private void setupAction() {
        playButton.addActionListener(e -> onPlay());
        quitButton.addActionListener(e -> System.exit(0));
        optionButton.addActionListener(e -> new OptionDialog(this, audio, pixelFont).setVisible(true));
        creditButton.addActionListener(e -> new CreditDialog(this, font, pixelFont).setVisible(true));
    }

    // Meneruskan intent menu ke reducer lalu segera memperbarui baris tabel leaderboard.
    private void dispatch(TachievementIntent intent) {
        reducer.reduce(currentState, intent);
        render();
    }

    private void render() {
        tableModel.setRowCount(0);
        for (TachievementRow t : currentState.getData()) {
            tableModel.addRow(new Object[]{t.getUsername(), t.getDestroyer(), t.getFire(), t.getAchievement()});
        }
    }

    // Memvalidasi username lewat reducer sebelum mematikan BGM menu dan membuka jendela permainan.
    private void onPlay() {
        dispatch(new TachievementIntent(TachievementIntentType.PLAY, usernameField.getText()));
        if (currentState.getCanPlay()) {
            audio.stop();
            setVisible(false);
            new GameWindow(currentState.getUsername(), this, this.font);
        } else {
            JOptionPane.showMessageDialog(this, currentState.getError());
        }
    }

    /**
     * Memuat ulang data leaderboard terbaru dari penyimpanan, menampilkan menu utama,
     * dan menyalakan kembali musik latar menu secara berulang.
     *
     * <p>Kompleksitas Waktu: O(R), dengan R adalah jumlah baris leaderboard yang dimuat dan dirender.
     * Kompleksitas Memori: O(R) untuk entri model tabel.
     */
    public void showMenu() {
        dispatch(new TachievementIntent(TachievementIntentType.LOAD_TACHIEVEMENT));
        setVisible(true);
        audio.playLoop();
    }

    /**
     * Menyimpan hasil akhir sesi permainan tanpa parameter bonus achievement tambahan,
     * lalu memuat ulang dan menampilkan menu utama.
     *
     * <p>Kompleksitas Waktu: O(R), dengan R adalah jumlah baris leaderboard saat refresh menu.
     * Kompleksitas Memori: O(R).
     *
     * @param username  nama pemain
     * @param destroyer jumlah destroyer yang berhasil dikalahkan
     * @param fire      jumlah api yang berhasil dipadamkan
     */
    public void saveAndShow(String username, int destroyer, int fire) {
        dispatch(new TachievementIntent(TachievementIntentType.SAVE_HASIL, username, destroyer, fire));
        showMenu();
    }

    /**
     * Menyimpan hasil akhir sesi permainan beserta total skor achievement ke penyimpanan,
     * lalu memuat ulang dan menampilkan menu utama.
     *
     * <p>Kompleksitas Waktu: O(R), dengan R adalah jumlah baris leaderboard saat refresh menu.
     * Kompleksitas Memori: O(R).
     *
     * @param username    nama pemain
     * @param destroyer   jumlah destroyer yang berhasil dikalahkan
     * @param fire        jumlah api yang berhasil dipadamkan
     * @param achievement total poin achievement akhir pemain
     */
    public void saveAndShow(String username, int destroyer, int fire, int achievement) {
        dispatch(new TachievementIntent(TachievementIntentType.SAVE_HASIL, username, destroyer, fire, achievement));
        showMenu();
    }

    private void styleButton(JButton button) {
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    // Menggabungkan ikon hiasan di atas tombol agar seluruh slot tombol bawah tetap rapi dan sejajar dasar.
    private JPanel createSlot(String logoPath, JButton button) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        ImageIcon icon = IconFactory.load(logoPath, LOGO_HEIGHT);
        if (icon != null) {
            JLabel label = new JLabel(icon);
            label.setAlignmentX(Component.CENTER_ALIGNMENT);
            panel.add(label);
            panel.add(Box.createVerticalStrut(LOGO_GAP));
        }
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(button);
        panel.setAlignmentY(Component.BOTTOM_ALIGNMENT);
        return panel;
    }

    private JPanel buildUsernameBlock() {
        JPanel block = new JPanel();
        block.setLayout(new BoxLayout(block, BoxLayout.Y_AXIS));
        block.setOpaque(false);
        JLabel usernameLabel = new JLabel(new ImageIcon(font.renderText("Username", USERNAME_LABEL_TEXT_HEIGHT)));
        usernameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        block.add(usernameLabel);
        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        usernameField.setPreferredSize(new Dimension(USERNAME_FIELD_WIDTH, USERNAME_FIELD_HEIGHT));
        usernameField.setMaximumSize(new Dimension(USERNAME_FIELD_WIDTH, USERNAME_FIELD_HEIGHT));
        block.add(usernameField);
        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        block.setAlignmentY(Component.BOTTOM_ALIGNMENT);
        return block;
    }

    private JPanel buildBottomPanel() {
        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.X_AXIS));
        bottom.setOpaque(false);
        bottom.add(buildUsernameBlock());
        // Horizontal glue mendorong seluruh kelompok tombol menu merapat ke sisi kanan layar.
        bottom.add(Box.createHorizontalGlue());
        bottom.add(createSlot(PLAY_LOGO_PATH, playButton));
        bottom.add(Box.createHorizontalStrut(BUTTON_GAP));
        bottom.add(createSlot(OPTION_LOGO_PATH, optionButton));
        bottom.add(Box.createHorizontalStrut(BUTTON_GAP));
        bottom.add(createSlot(CREDIT_LOGO_PATH, creditButton));
        bottom.add(Box.createHorizontalStrut(BUTTON_GAP));
        bottom.add(createSlot(QUIT_LOGO_PATH, quitButton));
        return bottom;
    }
}
