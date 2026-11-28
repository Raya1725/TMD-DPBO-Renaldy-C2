package view;

import java.awt.*;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JViewport;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import intent.TachievementIntent;
import intent.TachievementIntentType;
import intent.TachievementReducer;
import intent.TachievementState;
import model.Tachievement;
import java.awt.image.BufferedImage;

public class StartMenu extends JFrame {
    private static final String[] COLUMN_NAME = {"username", "Destroyer", "Fire", "Achievement"};
    private static final String TITLE = "EcoWarrior";
    private static final int MENU_WIDTH = 800;
    private static final int MENU_HEIGHT = 600;
    private static final int TITLE_FONT_SIZE = 36;
    private static final int BUTTON_WIDTH = 160;
    private static final int BUTTON_GAP = 12;
    private static final int RIGHT_PANEL_GAP = 20;
    private static final int MARGIN_SIDE = 40;
    private static final int MARGIN_TOP = 10;
    private static final int MARGIN_BOTTOM = 30;
    private static final int ROW_HEIGHT = 24;
    private static final int USERNAME_FIELD_HEIGHT = 28;
    private static final String BUTTON_SHEET_PATH = "assets/Green_Buttons_Pixel.png";
    private static final int BUTTON_SCALE = 3;
    private static final int SPRITE_HEIGHT = 16;
    private static final int PLAY_X = 64;
    private static final int PLAY_Y = 48;
    private static final int PLAY_WIDTH = 32;
    private static final int OPTION_X = 0;
    private static final int OPTION_Y = 96;
    private static final int OPTION_WIDTH = 48;
    private static final int CREDIT_X = 48;
    private static final int CREDIT_Y = 96;
    private static final int CREDIT_WIDTH = 32;
    private static final int QUIT_X = 80;
    private static final int QUIT_Y = 32;
    private static final int QUIT_WIDTH = 32;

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

    public StartMenu(AudioPlayer audio) {
        this.audio = audio;
        this.currentState = new TachievementState();
        this.reducer = new TachievementReducer();
        this.tableModel = new DefaultTableModel(COLUMN_NAME, 0);
        this.scoreBoard = new JTable(tableModel);
        setupTableAppearance();

        this.usernameField = new JTextField();
        BufferedImage buttonSheet = ImageLoader.load(BUTTON_SHEET_PATH);
        this.playButton = new SpriteButton(buttonSheet, PLAY_X, PLAY_Y, PLAY_WIDTH, SPRITE_HEIGHT, BUTTON_SCALE, "Play");
        this.quitButton = new SpriteButton(buttonSheet, QUIT_X, QUIT_Y, QUIT_WIDTH, SPRITE_HEIGHT, BUTTON_SCALE, "Quit");
        this.optionButton = new SpriteButton(buttonSheet, OPTION_X, OPTION_Y, OPTION_WIDTH, SPRITE_HEIGHT, BUTTON_SCALE, "Option");
        this.creditButton = new SpriteButton(buttonSheet, CREDIT_X, CREDIT_Y, CREDIT_WIDTH, SPRITE_HEIGHT, BUTTON_SCALE, "Credit");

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

    private void setupTableAppearance() {
        scoreBoard.setDefaultEditor(Object.class, null);
        scoreBoard.setOpaque(false);
        scoreBoard.setForeground(Color.WHITE);
        scoreBoard.setShowGrid(true);
        scoreBoard.setGridColor(Color.WHITE);
        scoreBoard.setRowHeight(ROW_HEIGHT);
        scoreBoard.setRowSelectionAllowed(false);
        scoreBoard.setFocusable(false);

        DefaultTableCellRenderer cellRenderer = (DefaultTableCellRenderer) scoreBoard.getDefaultRenderer(Object.class);
        cellRenderer.setOpaque(false);
        cellRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        JTableHeader header = scoreBoard.getTableHeader();
        header.setOpaque(false);
        header.setReorderingAllowed(false);
        header.setForeground(Color.WHITE);
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setOpaque(false);
        header.setDefaultRenderer(cellRenderer);
    }

    private void buildLayout() {
        BackgroundPanel background = new BackgroundPanel();
        background.setPreferredSize(new Dimension(MENU_WIDTH, MENU_HEIGHT));
        setContentPane(background);
        setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel(TITLE);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, TITLE_FONT_SIZE));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(titleLabel, BorderLayout.NORTH);
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(
                MARGIN_TOP, MARGIN_SIDE, MARGIN_BOTTOM, MARGIN_SIDE
        ));
        JScrollPane scrollPane = new JScrollPane(scoreBoard);
        scrollPane.setColumnHeaderView(scoreBoard.getTableHeader());
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getColumnHeader().setOpaque(false);
        scrollPane.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.WHITE));
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(buildRightPanel(), BorderLayout.EAST);
        add(centerPanel, BorderLayout.CENTER);


    }

    private void setupAction() {
        playButton.addActionListener(e -> onPlay());
        quitButton.addActionListener(e -> System.exit(0));
        optionButton.addActionListener(e -> new OptionDialog(this, audio).setVisible(true));
        creditButton.addActionListener(e -> new CreditDialog(this).setVisible(true));
    }

    private void dispatch(TachievementIntent intent) {
        reducer.reduce(currentState, intent);
        render();
    }

    private void render() {
        tableModel.setRowCount(0);
        for (Tachievement t : currentState.getData()) {
            tableModel.addRow(new Object[]{t.getUsername(), t.getDestroyer(), t.getFire(), t.getAchievement()});
        }
    }

    private void onPlay() {
        dispatch(new TachievementIntent(TachievementIntentType.PLAY, usernameField.getText()));
        if (currentState.getCanPlay()) {
            audio.stop();
            setVisible(false);
            new GameWindow(currentState.getUsername(), this);
        } else {
            JOptionPane.showMessageDialog(this, currentState.getError());
        }
    }

    public void showMenu() {
        dispatch(new TachievementIntent(TachievementIntentType.LOAD_TACHIEVEMENT));
        setVisible(true);
        audio.playLoop();
    }

    public void saveAndShow(String username, int destroyer, int fire) {
        dispatch(new TachievementIntent(TachievementIntentType.SAVE_HASIL, username, destroyer, fire));
        showMenu();
    }

    private JPanel buildRightPanel(){
        JPanel rightPanel = new JPanel();
        JLabel usernameLabel = new JLabel("Username: ");
        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        usernameField.setPreferredSize(new Dimension(BUTTON_WIDTH, USERNAME_FIELD_HEIGHT));
        usernameField.setMaximumSize(new Dimension(BUTTON_WIDTH, USERNAME_FIELD_HEIGHT));
        rightPanel.setOpaque(false);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(0, RIGHT_PANEL_GAP, 0, 0));
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setPreferredSize(new Dimension(BUTTON_WIDTH + RIGHT_PANEL_GAP, MENU_HEIGHT));
        rightPanel.add(playButton);
        rightPanel.add(Box.createVerticalStrut(BUTTON_GAP));
        rightPanel.add(optionButton);
        rightPanel.add(Box.createVerticalStrut(BUTTON_GAP));
        rightPanel.add(creditButton);
        rightPanel.add(Box.createVerticalStrut(BUTTON_GAP));
        rightPanel.add(quitButton);
        rightPanel.add(Box.createVerticalGlue());
        usernameLabel.setForeground(Color.WHITE);
        usernameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        rightPanel.add(usernameLabel);
        rightPanel.add(usernameField);
        rightPanel.add(Box.createVerticalStrut(MARGIN_BOTTOM));
        return rightPanel;
    }

    private void styleButton(JButton button){
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
    }
}