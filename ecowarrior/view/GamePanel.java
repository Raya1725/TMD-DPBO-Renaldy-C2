package view;

import intent.*;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;

/**
 * Kanvas utama permainan EcoWarrior yang bertanggung jawab merender seluruh dunia gim,
 * menangani input klik mouse dan pintasan keyboard, serta menghubungkan {@link DevPanel}.
 *
 * <p>Seluruh perubahan status gim tidak dilakukan langsung di kelas ini, melainkan dikirim
 * sebagai {@link GameIntent} melalui {@code intentSender} agar alur data tetap searah.
 */
public class GamePanel extends JPanel {
    private static final int HUD_X = 10;
    private static final int HUD_Y_START = 520;
    private static final int HUD_LINE_HEIGHT = 26;
    private final Consumer<GameIntent> intentSender;

    // Konstanta aset dan durasi frame animasi Destroyer (Tipe 1 dan Tipe 2).
    private static final String DESTROYER_WALK_PATH_PREFIX = "assets/Destroyer/demon_walk_";
    private static final String DESTROYER_BURN_PATH_PREFIX = "assets/Destroyer/demon_burn_";
    private static final String DESTROYER_TWO_WALK_PATH_PREFIX = "assets/Destroyer/demon2_walk_";
    private static final String DESTROYER_TWO_BURN_PATH_PREFIX = "assets/Destroyer/demon2_burn_";
    private static final int DESTROYER_FRAME_START_INDEX = 1;
    private static final int DESTROYER_WALK_FRAME_COUNT = 4;
    private static final int DESTROYER_BURN_FRAME_COUNT = 3;
    private static final int DESTROYER_WALK_FRAME_MS = 100;

    // Konstanta aset petak tanah dan animasi kobaran api.
    private static final String GRASS_HEALTHY_PATH = "assets/GrassTile/grass_healthy.png";
    private static final String GRASS_BURNT_PATH = "assets/GrassTile/grass_burnt.png";
    private static final String FIRE_PATH_PREFIX = "assets/Fire/fire_";
    private static final String PATH_SUFFIX = ".png";
    private static final int FIRE_FRAME_COUNT = 8;
    private static final int FIRE_FRAME_DURATION_MS = 100;
    // Offset fase membuat kobaran api pada tiap petak tidak berkedip serempak secara kaku.
    private static final int FIRE_PHASE_STEP = 2;
    private static final int TILE_PHASE_STEP = 3;
    private static final double FIRE_SIZE_RATIO = 0.42;
    private static final int FIRE_FRAME_START_INDEX = 0;
    private static final int[][] FLAME_OFFSETS = {
            {36, 4},
            {6, 14},
            {62, 18},
            {30, 40}
    };

    // Konstanta aset dan kecepatan animasi EcoWarrior.
    private static final String WARRIOR_IDLE_PATH_PREFIX = "assets/EcoWarrior/warrior_idle_";
    private static final String WARRIOR_RUN_PATH_PREFIX = "assets/EcoWarrior/warrior_run_";
    private static final String WARRIOR_ATTACK_PATH_PREFIX = "assets/EcoWarrior/warrior_attack_";
    private static final int WARRIOR_FRAME_START_INDEX = 1;
    private static final int WARRIOR_FRAME_COUNT = 4;
    private static final int WARRIOR_IDLE_FRAME_MS = 200;
    private static final int WARRIOR_RUN_FRAME_MS = 120;
    private static final int WARRIOR_ATTACK_FRAME_MS = 80;
    // Arah hadap default mengarah ke kiri karena bunker EcoWarrior berada di pojok kanan bawah.
    private static final boolean WARRIOR_FACES_LEFT_BY_DEFAULT = true;

    private static final Color BURNING_FALLBACK_COLOR = new Color(255, 60, 0, 140);
    private static final Color GRID_COLOR = new Color(0, 0, 0, 60);

    // Konstanta aset pohon dan rasio sebaran titik api pada tajuk pohon.
    private static final String TREE_HEALTHY_PATH_PREFIX = "assets/tree/tree_healthy_";
    private static final String TREE_BURNT_PATH_PREFIX = "assets/tree/tree_burnt_";
    private static final int TREE_START_INDEX = 1;
    private static final double TREE_FLAME_SIZE_RATIO = 0.45;
    private static final int TREE_PLACEHOLDER_WIDTH = 30;
    private static final int TREE_PLACEHOLDER_HEIGHT = 50;
    private static final double[][] TREE_FLAME_OFFSETS = {
            {0.30, 0.28},
            {0.09, 0.16},
            {0.45, 0.08},
            {0.27, 0.0}
    };

    // Konstanta dimensi dan warna bilah progres (pembakaran, pemadaman, toko, dan HP).
    private static final int PROGRESS_BAR_WIDTH = 36;
    private static final int PROGRESS_BAR_HEIGHT = 5;
    private static final int PROGRESS_BAR_GAP = 3;
    private static final Color PROGRESS_BAR_BACK_COLOR = Color.DARK_GRAY;
    private static final Color PROGRESS_BAR_BORDER_COLOR = Color.BLACK;
    private static final Color IGNITE_BAR_COLOR = Color.ORANGE;
    private static final Color EXTINGUISHED_BAR_COLOR = Color.CYAN;
    private static final Color SHOP_BAR_COLOR = Color.YELLOW;
    private static final int HUD_TEXT_HEIGHT = 14;
    private static final String WARRIOR_DAMAGE_PATH_PREFIX = "assets/EcoWarrior/warrior_damage_";
    private static final int WARRIOR_DAMAGE_FRAME_COUNT = 3;
    private static final int WARRIOR_DAMAGE_FRAME_MS = 80;
    private static final String DESTROYER_TWO_ATTACK_PATH_PREFIX = "assets/Destroyer/demon2_attack_";
    private static final int DESTROYER_ATTACK_FRAME_COUNT = 4;
    private static final int DESTROYER_ATTACK_FRAME_MS = 80;
    private static final Color DESTROYER_HP_BAR_COLOR = Color.RED;
    private static final Color WARRIOR_HP_BAR_COLOR = Color.GREEN;

    // Konstanta pintasan mode pengembang (F1 untuk panel dev, F2 untuk tambah achievement cepat).
    private static final String ACTION_TOGGLE_DEV = "toggleDevPanel";
    private static final String ACTION_QUICK_ACHIEVEMENT = "quickAchievement";
    private static final int QUICK_ACHIEVEMENT_AMOUNT = 100;
    private static final String WARRIOR_EXTINGUISH_PATH_PREFIX = "assets/EcoWarrior/warrior_extinguish_";
    private static final int WARRIOR_EXTINGUISH_FRAME_COUNT = 4;
    private static final int WARRIOR_EXTINGUISH_FRAME_MS = 90;
    private static final int BUNKER_SIZE = 40;
    private static final double HALF_DIVISOR = 2.0;
    private static final String ECO_BUNKER_PATH = "assets/Bunker/bunker_ecowarrior.png";
    private static final String DESTROYER_BUNKER_PATH = "assets/Bunker/bunker_destroyer.png";
    private static final Color DESTROYER_BUNKER_FALLBACK_COLOR = Color.MAGENTA;
    private static final Color ECO_BUNKER_FALLBACK_COLOR = Color.YELLOW;

    private DevPanel devPanel;
    private final GameState currentState;
    private final Object lock;
    private final BufferedImage grassHealthyImage;
    private final BufferedImage grassBurntImage;
    private final BufferedImage[] fireFrames;
    private final BufferedImage[] warriorIdleFrames;
    private final BufferedImage[] warriorRunFrames;
    private final BufferedImage[] warriorAttackFrames;
    private final BufferedImage[] warriorDamageFrames;
    private final BufferedImage[] destroyerTwoAttackFrames;
    private final BufferedImage[] treeHealthyImages;
    private final BufferedImage[] treeBurntImages;
    private final BufferedImage[] destroyerWalkFrame;
    private final BufferedImage[] destroyerBurnFrame;
    private final BufferedImage[] destroyerTwoWalkFrame;
    private final BufferedImage[] destroyerTwoBurnFrame;
    private final BufferedImage[] warriorExtinguishFrames;
    private final BufferedImage shopImage;
    private final BufferedImage saplingHealthyImage;
    private final BufferedImage saplingBurntImage;
    private final BufferedImage shieldOverlayImage;
    private final BufferedImage destroyerFrozenImage;
    private final BufferedImage ecoBunkerImage;
    private final BufferedImage destroyerBunkerImage;
    private List<FieldSnapshot> fieldSnapshots;
    private List<DestroyerSnapshot> destroyerSnapshots;
    private List<EcowarriorSnapshot> ecowarriorSnapshots;
    private List<BulletSnapshot> bulletSnapshots;
    private List<TreeSnapshot> treeSnapshots;
    private ShopSnapshot shopSnapshot;
    private final BitMapFont font;

    /**
     * Membuat panel permainan, memuat seluruh sprite ke memori di awal agar frame rate stabil,
     * serta mendaftarkan pendengar mouse dan pintasan keyboard.
     *
     * <p>Kompleksitas Waktu: O(A), dengan A adalah total ukuran piksel seluruh aset gambar yang dimuat.
     * Kompleksitas Memori: O(A) untuk menyimpan cache seluruh frame sprite di memori.
     *
     * @param currentState status permainan bersama yang dibaca saat proses render
     * @param lock         objek sinkronisasi bersama antara thread game loop dan Swing EDT
     * @param intentSender pengirim aksi pemain dan dev ke reducer
     * @param font         font bitmap untuk menggambar teks HUD
     */
    public GamePanel(GameState currentState, Object lock, Consumer<GameIntent> intentSender, BitMapFont font) {
        this.currentState = currentState;
        this.lock = lock;
        this.intentSender = intentSender;
        this.font = font;
        setPreferredSize(new Dimension((int) GameState.getAreaWidth(), (int) GameState.getAreaHeight()));
        this.grassHealthyImage = ImageLoader.load(GRASS_HEALTHY_PATH);
        this.grassBurntImage = ImageLoader.load(GRASS_BURNT_PATH);
        this.shopImage = ImageLoader.load(GameTheme.SHOP_ICON);
        this.saplingHealthyImage = ImageLoader.load(GameTheme.SAPLING_HEALTHY);
        this.saplingBurntImage = ImageLoader.load(GameTheme.SAPLING_BURNT);
        this.shieldOverlayImage = ImageLoader.load(GameTheme.SHIELD_OVERLAY);
        this.destroyerFrozenImage = ImageLoader.load(GameTheme.DESTROYER_FROZEN);
        this.ecoBunkerImage = ImageLoader.load(ECO_BUNKER_PATH);
        this.destroyerBunkerImage = ImageLoader.load(DESTROYER_BUNKER_PATH);
        this.fireFrames = loadFrame(FIRE_PATH_PREFIX, FIRE_FRAME_COUNT, FIRE_FRAME_START_INDEX);
        this.warriorIdleFrames = loadFrame(WARRIOR_IDLE_PATH_PREFIX, WARRIOR_FRAME_COUNT, WARRIOR_FRAME_START_INDEX);
        this.warriorAttackFrames = loadFrame(WARRIOR_ATTACK_PATH_PREFIX, WARRIOR_FRAME_COUNT, WARRIOR_FRAME_START_INDEX);
        this.warriorRunFrames = loadFrame(WARRIOR_RUN_PATH_PREFIX, WARRIOR_FRAME_COUNT, WARRIOR_FRAME_START_INDEX);
        this.treeHealthyImages = loadFrame(TREE_HEALTHY_PATH_PREFIX, GameState.getTreeVariantCount(), TREE_START_INDEX);
        this.treeBurntImages = loadFrame(TREE_BURNT_PATH_PREFIX, GameState.getTreeVariantCount(), TREE_START_INDEX);
        this.destroyerWalkFrame = loadFrame(DESTROYER_WALK_PATH_PREFIX, DESTROYER_WALK_FRAME_COUNT, DESTROYER_FRAME_START_INDEX);
        this.destroyerBurnFrame = loadFrame(DESTROYER_BURN_PATH_PREFIX, DESTROYER_BURN_FRAME_COUNT, DESTROYER_FRAME_START_INDEX);
        this.destroyerTwoWalkFrame = loadFrame(DESTROYER_TWO_WALK_PATH_PREFIX, DESTROYER_WALK_FRAME_COUNT, DESTROYER_FRAME_START_INDEX);
        this.destroyerTwoBurnFrame = loadFrame(DESTROYER_TWO_BURN_PATH_PREFIX, DESTROYER_BURN_FRAME_COUNT, DESTROYER_FRAME_START_INDEX);
        this.warriorDamageFrames = loadFrame(WARRIOR_DAMAGE_PATH_PREFIX, WARRIOR_DAMAGE_FRAME_COUNT, WARRIOR_FRAME_START_INDEX);
        this.destroyerTwoAttackFrames = loadFrame(DESTROYER_TWO_ATTACK_PATH_PREFIX, DESTROYER_ATTACK_FRAME_COUNT, DESTROYER_FRAME_START_INDEX);
        this.warriorExtinguishFrames = loadFrame(
                WARRIOR_EXTINGUISH_PATH_PREFIX,
                WARRIOR_EXTINGUISH_FRAME_COUNT,
                WARRIOR_FRAME_START_INDEX
        );
        setupMouse();
        setupKeyboard();
    }

    /**
     * Menutup dan membebaskan sumber daya jendela {@link DevPanel} jika sedang dibuat.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     */
    public void closeDevPanel() {
        if (devPanel == null) {
            return;
        }
        devPanel.dispose();
        devPanel = null;
    }

    /**
     * Merender satu frame permainan secara berlapis dari latar belakang hingga HUD.
     *
     * <p>Pengambilan snapshot dan penggambaran berada di dalam blok {@code synchronized (lock)}
     * agar tidak terjadi kondisi balap (race condition) dengan thread pembaruan game loop.
     *
     * <p>Kompleksitas Waktu: O(F + T + D + W + B), sesuai jumlah petak, pohon, destroyer, warrior, dan peluru.
     * Kompleksitas Memori: O(F + T + D + W + B) untuk daftar snapshot pada frame berjalan.
     *
     * @param g konteks grafis milik Swing
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        synchronized (lock) {
            refreshSnapshot();
            // Urutan lapisan disusun dari bawah ke atas: tanah -> pohon -> perisai -> toko -> bunker -> unit -> bar -> HUD.
            drawFields(g);
            drawTrees(g);
            drawShields(g);
            drawShop(g);
            drawBunkers(g);
            drawUnit(g);
            drawBars(g);
            drawHud(g);
        }
    }

    private void drawFields(Graphics g) {
        for (FieldSnapshot f : fieldSnapshots) {
            drawField(g, f);
        }
    }

    // Warna cadangan jika aset gambar rumput gagal dimuat.
    private Color fieldColor(FieldStatus status) {
        switch (status) {
            case BURNING:
                return Color.RED;
            case HEALTHY:
                return Color.GREEN;
            case BURNT:
                return Color.BLACK;
            default:
                return null;
        }
    }

    /**
     * Menggambar markas (bunker) Destroyer di sudut kiri atas dan EcoWarrior di sudut kanan bawah.
     *
     * <p>Kompleksitas Waktu: O(1) untuk pemanggilan gambar (O(W * H) piksel saat rasterisasi).
     * Kompleksitas Memori: O(1) karena memanfaatkan sprite yang sudah di-cache di konstruktor.
     *
     * @param g konteks grafis milik Swing
     */
    private void drawBunkers(Graphics g) {
        if (g == null) {
            return;
        }
        drawBunker(
                g,
                destroyerBunkerImage,
                GameState.getPosXDestroyer(),
                GameState.getPosYDestroyer(),
                DESTROYER_BUNKER_FALLBACK_COLOR
        );
        drawBunker(
                g,
                ecoBunkerImage,
                GameState.getPosXEco(),
                GameState.getPosYEco(),
                ECO_BUNKER_FALLBACK_COLOR
        );
    }

    /**
     * Menggambar satu bunker terpusat pada koordinat target, dengan kotak berwarna sebagai
     * cadangan apabila berkas sprite gagal dimuat agar posisi markas tetap terlihat pemain.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param g             konteks grafis milik Swing
     * @param image         sprite bunker yang telah dimuat; boleh {@code null}
     * @param centerX       koordinat X titik tengah bunker
     * @param centerY       koordinat Y titik tengah bunker
     * @param fallbackColor warna kotak cadangan jika {@code image} bernilai {@code null}
     */
    private void drawBunker(Graphics g, BufferedImage image, double centerX, double centerY, Color fallbackColor) {
        if (g == null) {
            return;
        }
        if (image != null) {
            int left = (int) Math.round(centerX - (image.getWidth() / HALF_DIVISOR));
            int top = (int) Math.round(centerY - (image.getHeight() / HALF_DIVISOR));
            g.drawImage(image, left, top, null);
            return;
        }
        if (fallbackColor == null) {
            return;
        }
        int left = (int) Math.round(centerX - (BUNKER_SIZE / HALF_DIVISOR));
        int top = (int) Math.round(centerY - (BUNKER_SIZE / HALF_DIVISOR));
        g.setColor(fallbackColor);
        g.fillRect(left, top, BUNKER_SIZE, BUNKER_SIZE);
    }

    private void drawCircle(Graphics g, double x, double y, double radius, Color color) {
        g.setColor(color);
        int xA = (int) (x - radius);
        int yA = (int) (y - radius);
        int diameter = (int) (2 * radius);
        g.fillOval(xA, yA, diameter, diameter);
    }

    private void drawUnit(Graphics g) {
        for (DestroyerSnapshot d : destroyerSnapshots) {
            drawDestroyer(g, d);
        }
        for (EcowarriorSnapshot w : ecowarriorSnapshots) {
            drawWarrior(g, w);
        }
        for (BulletSnapshot b : bulletSnapshots) {
            drawCircle(g, b.getX(), b.getY(), b.getRadius(), Color.WHITE);
        }
    }

    private void drawProgressBar(Graphics g, double centerX, double topY, double progress, Color fillColor) {
        if (g == null || fillColor == null) {
            return;
        }

        double clampedProgress = Math.max(0.0, Math.min(1.0, progress));

        int barX = (int) (centerX - PROGRESS_BAR_WIDTH / 2.0);
        int barY = (int) topY;
        int fillWidth = (int) (PROGRESS_BAR_WIDTH * clampedProgress);

        g.setColor(PROGRESS_BAR_BACK_COLOR);
        g.fillRect(barX, barY, PROGRESS_BAR_WIDTH, PROGRESS_BAR_HEIGHT);

        g.setColor(fillColor);
        g.fillRect(barX, barY, fillWidth, PROGRESS_BAR_HEIGHT);

        g.setColor(PROGRESS_BAR_BORDER_COLOR);
        g.drawRect(barX, barY, PROGRESS_BAR_WIDTH - 1, PROGRESS_BAR_HEIGHT - 1);
    }

    // Pakai tinggi sprite aktual jika tersedia agar posisi bar selalu pas di atas/bawah karakter.
    private double spriteHalfHeight(BufferedImage image, double radius) {
        if (image == null) {
            return radius;
        }
        return image.getHeight() / 2.0;
    }

    private void drawIgniteBar(Graphics g, DestroyerSnapshot d) {
        if (d.getIgniteTicks() == 0) {
            return;
        }
        double progress = Math.min(1.0, (double) d.getIgniteTicks() / GameReducer.getIgniteDurationTick());
        double topY = d.getY() - spriteHalfHeight(destroyerImageFor(d), d.getRadius()) - PROGRESS_BAR_GAP - PROGRESS_BAR_HEIGHT;
        drawProgressBar(g, d.getX(), topY, progress, IGNITE_BAR_COLOR);
    }

    private void drawHud(Graphics g) {
        Graphics2D grap = (Graphics2D) g.create();
        this.font.drawText(grap, "Destroyer " + currentState.getDestroyerDefeated(), HUD_X, HUD_Y_START, HUD_TEXT_HEIGHT);
        this.font.drawText(grap, "Fire " + currentState.getFireExtinguished(), HUD_X, HUD_Y_START + HUD_LINE_HEIGHT, HUD_TEXT_HEIGHT);
        this.font.drawText(grap, "Achievement " + currentState.getAchievement(), HUD_X, HUD_Y_START + (2 * HUD_LINE_HEIGHT), HUD_TEXT_HEIGHT);
        // Baris indikator buff dan stok hanya ditampilkan ketika sedang aktif agar HUD tetap bersih.
        int line = 3;
        if (currentState.getSpeedBuffTicks() > 0) {
            this.font.drawText(grap, "Sepatu " + currentState.getSpeedBuffTicks() / GameReducer.getTicksPerSecond(), HUD_X, HUD_Y_START + (line * HUD_LINE_HEIGHT), HUD_TEXT_HEIGHT);
            line++;
        }
        if (currentState.getHoseBuffTicks() > 0) {
            this.font.drawText(grap, "Selang " + currentState.getHoseBuffTicks() / GameReducer.getTicksPerSecond(), HUD_X, HUD_Y_START + (line * HUD_LINE_HEIGHT), HUD_TEXT_HEIGHT);
            line++;
        }
        if (currentState.getSeedStock() > 0) {
            this.font.drawText(grap, "Bibit " + currentState.getSeedStock(), HUD_X, HUD_Y_START + (line * HUD_LINE_HEIGHT), HUD_TEXT_HEIGHT);
            line++;
        }
        if (currentState.getShieldStock() > 0) {
            this.font.drawText(grap, "Pelindung " + currentState.getShieldStock(), HUD_X, HUD_Y_START + (line * HUD_LINE_HEIGHT), HUD_TEXT_HEIGHT);
        }
        grap.dispose();
    }

    private void drawShop(Graphics g) {
        if (this.shopSnapshot == null) {
            return;
        }
        double x = shopSnapshot.getX();
        double y = shopSnapshot.getY();
        int age = shopSnapshot.getAge();
        int left = (int) (x - shopImage.getWidth() / 2.0);
        int top = (int) (y - shopImage.getHeight() / 2.0);
        g.drawImage(shopImage, left, top, null);
        // Bar kuning menyusut seiring waktu untuk menunjukkan sisa durasi toko sebelum menghilang.
        double sisa = 1.0 - age / (double) GameReducer.getShopLifetimeTicks();
        double topY = top - PROGRESS_BAR_GAP - PROGRESS_BAR_HEIGHT;
        drawProgressBar(g, x, topY, sisa, SHOP_BAR_COLOR);
    }

    private void setupMouse() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                super.mousePressed(e);
                intentSender.accept(new GameIntent(GameIntentType.MOUSE_CLICK, e.getX(), e.getY()));
            }
        });
    }

    // Key bindings (WHEN_IN_FOCUSED_WINDOW) lebih andal daripada KeyListener karena tidak rentan kehilangan fokus.
    private void setupKeyboard() {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "stop");
        getActionMap().put("stop", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                intentSender.accept(new GameIntent(GameIntentType.STOP_GAME));
            }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), ACTION_TOGGLE_DEV);
        getActionMap().put(ACTION_TOGGLE_DEV, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                toggleDevPanel();
            }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), ACTION_QUICK_ACHIEVEMENT);
        getActionMap().put(ACTION_QUICK_ACHIEVEMENT, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                intentSender.accept(new GameIntent(GameIntentType.DEV_ADD_ACHIEVEMENT, QUICK_ACHIEVEMENT_AMOUNT));
            }
        });
    }

    private void toggleDevPanel() {
        if (devPanel == null) {
            Window ownerWindow = SwingUtilities.getWindowAncestor(this);
            Frame ownerFrame = (ownerWindow instanceof Frame) ? (Frame) ownerWindow : null;
            devPanel = new DevPanel(ownerFrame, createDevCommandHandler());
        }
        // Tandai sesi segera saat panel dev dibuka agar skor tidak masuk ke leaderboard.
        intentSender.accept(new GameIntent(GameIntentType.DEV_MARK_USED));
        devPanel.toggleVisibility();
    }

    private DevCommandHandler createDevCommandHandler() {
        return new DevCommandHandler() {
            @Override
            public void onAddAchievement(int amount) {
                intentSender.accept(new GameIntent(GameIntentType.DEV_ADD_ACHIEVEMENT, amount));
            }

            @Override
            public void onGrantFreeItem(String itemName) {
                if (itemName == null || itemName.isBlank()) {
                    return;
                }
                intentSender.accept(new GameIntent(GameIntentType.DEV_FREE_ITEM, ItemType.valueOf(itemName)));
            }

            @Override
            public void onSpawnShopNow() {
                intentSender.accept(new GameIntent(GameIntentType.DEV_SPAWN_SHOP));
            }

            @Override
            public void onAddSeedStock(int delta) {
                intentSender.accept(new GameIntent(GameIntentType.DEV_ADD_SEED, delta));
            }

            @Override
            public void onAddShieldStock(int delta) {
                intentSender.accept(new GameIntent(GameIntentType.DEV_ADD_SHIELD, delta));
            }

            @Override
            public void onActivateShoesAndHoseBuffs() {
                intentSender.accept(new GameIntent(GameIntentType.DEV_ACTIVATE_BUFFS));
            }

            @Override
            public void onForceDestroyerTypeTwo(boolean promoteAll) {
                intentSender.accept(new GameIntent(GameIntentType.DEV_FORCE_TIER_TWO, promoteAll));
            }

            @Override
            public void onAdjustDestroyerCount(int delta) {
                intentSender.accept(new GameIntent(GameIntentType.DEV_ADJUST_DESTROYER, delta));
            }

            @Override
            public void onAdjustWarriorCount(int delta) {
                intentSender.accept(new GameIntent(GameIntentType.DEV_ADJUST_WARRIOR, delta));
            }

            @Override
            public void onKillAllDestroyers() {
                intentSender.accept(new GameIntent(GameIntentType.DEV_KILL_ALL_DESTROYERS));
            }

            @Override
            public void onSetAllFieldsBurnState(boolean burn) {
                intentSender.accept(new GameIntent(GameIntentType.DEV_SET_ALL_FIELDS_BURN, burn));
            }

            @Override
            public void onFreezeDestroyers() {
                intentSender.accept(new GameIntent(GameIntentType.DEV_FREEZE_DESTROYERS));
            }

            @Override
            public void onTogglePause() {
                intentSender.accept(new GameIntent(GameIntentType.DEV_TOGGLE_PAUSE));
            }

            @Override
            public void onForceGameOver() {
                intentSender.accept(new GameIntent(GameIntentType.DEV_FORCE_GAME_OVER));
            }
        };
    }

    // Jika salah satu frame gagal dimuat, kembalikan null agar caller beralih ke bentuk fallback secara utuh.
    private BufferedImage[] loadFrame(String pathPrefix, int frameCount, int startIndex) {
        BufferedImage[] frame = new BufferedImage[frameCount];
        for (int i = 0; i < frameCount; i++) {
            frame[i] = ImageLoader.load(pathPrefix + (startIndex + i) + PATH_SUFFIX);
            if (frame[i] == null) {
                return null;
            }
        }
        return frame;
    }

    private void drawField(Graphics g, FieldSnapshot f) {
        int cellX = (int) (f.getX() - GameState.getCellSize() / 2);
        int cellY = (int) (f.getY() - GameState.getCellSize() / 2);
        int size = (int) GameState.getCellSize();
        BufferedImage tile = imageFor(f.getStatus());
        if (tile == null) {
            g.setColor(fieldColor(f.getStatus()));
            g.fillRect(cellX, cellY, size, size);
        } else {
            g.drawImage(tile, cellX, cellY, size, size, null);
        }
        g.setColor(GRID_COLOR);
        g.drawRect(cellX, cellY, size, size);
        if (f.getStatus() == FieldStatus.BURNING && !f.isHasTree()) {
            drawFlames(g, f, cellX, cellY);
        }
    }

    private double burnProgress(FieldSnapshot f) {
        return Math.min(1.0, (double) f.getBurnTicks() / GameReducer.getBurnDurationTicks());
    }

    // Mengubah transparansi sementara lalu mengembalikan composite awal agar tidak memengaruhi gambar berikutnya.
    private void drawWithAlpha(Graphics g, BufferedImage image, int x, int y, float alpha) {
        Graphics2D g2 = (Graphics2D) g;
        Composite old = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2.drawImage(image, x, y, null);
        g2.setComposite(old);
    }

    private void drawBars(Graphics g) {
        for (DestroyerSnapshot d : destroyerSnapshots) {
            drawIgniteBar(g, d);
            drawDestroyerHpBar(g, d);
        }
        for (EcowarriorSnapshot w : ecowarriorSnapshots) {
            drawExtinguishedBar(g, w);
            drawWarriorHpBar(g, w);
        }
    }

    private void drawTrees(Graphics g) {
        for (TreeSnapshot t : treeSnapshots) {
            drawTree(g, t);
        }
    }

    // Digambar setelah pohon agar kubah perisai terlihat menutupi pohon di atasnya.
    private void drawShields(Graphics g) {
        for (FieldSnapshot f : fieldSnapshots) {
            if (f.isShielded()) {
                int x = (int) (f.getX() - shieldOverlayImage.getWidth() / 2.0);
                int y = (int) (f.getY() - shieldOverlayImage.getHeight() / 2.0);
                g.drawImage(shieldOverlayImage, x, y, null);
            }
        }
    }

    private void drawTree(Graphics g, TreeSnapshot t) {
        FieldSnapshot f = fieldSnapshots.get(t.getFieldIndex());
        int variant = t.getVariant();
        if (treeHealthyImages == null || treeBurntImages == null) {
            g.fillRect((int) t.getX(), (int) t.getY(), TREE_PLACEHOLDER_WIDTH, TREE_PLACEHOLDER_HEIGHT);
            return;
        }
        // Bibit hanya menukar gambar; alur gambar dan api sama dengan pohon dewasa
        // supaya tidak ada logika animasi yang digandakan.
        BufferedImage healthy = t.isSapling() ? saplingHealthyImage : treeHealthyImages[variant];
        BufferedImage burnt = t.isSapling() ? saplingBurntImage : treeBurntImages[variant];
        int x = (int) (t.getX() - healthy.getWidth() / 2.0);
        int y = (int) (t.getY() - healthy.getHeight());
        if (f.getStatus() == FieldStatus.HEALTHY) {
            g.drawImage(healthy, x, y, null);
        } else if (f.getStatus() == FieldStatus.BURNING) {
            g.drawImage(healthy, x, y, null);
            // Transisi visual pohon hangus dibuat bertahap sesuai progres pembakaran petak.
            drawWithAlpha(g, burnt, x, y, (float) burnProgress(f));
            int[][] offsets = scaledOffsets(TREE_FLAME_OFFSETS, healthy.getWidth(), healthy.getHeight());
            drawFlameSet(g, offsets, flameCountFor(f), x, y, (int) (healthy.getWidth() * TREE_FLAME_SIZE_RATIO), t.getFieldIndex());
        } else {
            g.drawImage(burnt, x, y, null);
        }
    }

    private int[][] scaledOffsets(double[][] ratios, int width, int height) {
        int[][] result = new int[ratios.length][2];
        for (int i = 0; i < ratios.length; i++) {
            result[i][0] = (int) (ratios[i][0] * width);
            result[i][1] = (int) (ratios[i][1] * height);
        }
        return result;
    }

    private BufferedImage imageFor(FieldStatus status) {
        if (status == FieldStatus.BURNT) {
            return grassBurntImage;
        }
        return grassHealthyImage;
    }

    private void drawFlames(Graphics g, FieldSnapshot f, int cellX, int cellY) {
        if (fireFrames == null) {
            g.setColor(BURNING_FALLBACK_COLOR);
            g.fillRect(cellX, cellY, (int) GameState.getCellSize(), (int) GameState.getCellSize());
            return;
        }
        int fireWidth = (int) (GameState.getCellSize() * FIRE_SIZE_RATIO);
        int tilePhase = (int) (f.getX() / GameState.getCellSize()) * TILE_PHASE_STEP + (int) (f.getY() / GameState.getCellSize());
        drawFlameSet(g, FLAME_OFFSETS, FLAME_OFFSETS.length, cellX, cellY, fireWidth, tilePhase);
    }

    private void drawFlameSet(Graphics g, int[][] offsets, int count, int basex, int baseY, int flameWidth, int phase) {
        if (fireFrames == null) {
            return;
        }
        int flameHeight = flameWidth * fireFrames[0].getHeight() / fireFrames[0].getWidth();
        long tick = System.currentTimeMillis() / FIRE_FRAME_DURATION_MS;
        for (int i = 0; i < count; i++) {
            int frame = (int) ((tick + phase + i * FIRE_PHASE_STEP) % FIRE_FRAME_COUNT);
            g.drawImage(fireFrames[frame], basex + offsets[i][0], baseY + offsets[i][1], flameWidth, flameHeight, null);
        }
    }

    // Memilih indeks frame berdasarkan jam sistem sehingga animasi tidak memerlukan counter ekstra di state.
    private BufferedImage currentFrame(BufferedImage[] frames, int frameDurationMs) {
        if (frames == null || frames.length == 0) {
            return null;
        }
        int index = (int) ((System.currentTimeMillis() / frameDurationMs) % frames.length);
        return frames[index];
    }

    private int flameCountFor(FieldSnapshot f) {
        return 1 + (int) (burnProgress(f) * TREE_FLAME_OFFSETS.length);
    }

    // Prioritas animasi warrior: terkena serangan > menembak > berlari > diam.
    // Prioritas animasi warrior: terkena serangan > memadamkan api > menembak > berlari > diam.
    private BufferedImage warriorImageFor(EcowarriorSnapshot warrior) {
        if (warrior.isHurt()) {
            return currentFrame(warriorDamageFrames, WARRIOR_DAMAGE_FRAME_MS);
        }
        if (warrior.isExtinguishing()) {
            BufferedImage[] frames = (warriorExtinguishFrames != null)
                    ? warriorExtinguishFrames
                    : warriorAttackFrames;
            return currentFrame(frames, WARRIOR_EXTINGUISH_FRAME_MS);
        }
        if (warrior.getCooldown() > 0) {
            return currentFrame(warriorAttackFrames, WARRIOR_ATTACK_FRAME_MS);
        }
        if (warrior.getTargetX() != 0) {
            return currentFrame(warriorRunFrames, WARRIOR_RUN_FRAME_MS);
        }
        return currentFrame(warriorIdleFrames, WARRIOR_IDLE_FRAME_MS);
    }

    // Prioritas animasi destroyer: membeku > menyerang warrior > menyulut pohon > berjalan.
    private BufferedImage destroyerImageFor(DestroyerSnapshot destroyer) {
        if (destroyer.isFrozen() && destroyerFrozenImage != null) {
            return destroyerFrozenImage;
        }
        if (destroyer.isAttacking() && destroyerTwoAttackFrames != null) {
            return currentFrame(destroyerTwoAttackFrames, DESTROYER_ATTACK_FRAME_MS);
        }
        // Tipe 2 hanya menukar set frame; logika pose dan animasi dipakai bersama tipe 1.
        BufferedImage[] burnFrames = destroyer.isTierTwo() ? destroyerTwoBurnFrame : destroyerBurnFrame;
        BufferedImage[] walkFrames = destroyer.isTierTwo() ? destroyerTwoWalkFrame : destroyerWalkFrame;
        if (destroyer.getIgniteTicks() > 0 && burnFrames != null) {
            return burnFrames[burnPoseIndex(destroyer)];
        }
        return currentFrame(walkFrames, DESTROYER_WALK_FRAME_MS);
    }

    private boolean isFacingLeft(EcowarriorSnapshot warrior) {
        if (warrior.getTargetX() == 0) {
            return WARRIOR_FACES_LEFT_BY_DEFAULT;
        }
        return warrior.getTargetX() < warrior.getX();
    }

    private boolean isFacingLeft(DestroyerSnapshot destroyer) {
        return destroyer.getDesX() < destroyer.getX();
    }

    private void drawWarrior(Graphics g, EcowarriorSnapshot warrior) {
        if (warrior.isHidden()) {
            return;
        }
        BufferedImage image = warriorImageFor(warrior);
        if (image == null) {
            drawCircle(g, warrior.getX(), warrior.getY(), warrior.getRadius(), Color.YELLOW);
            return;
        }
        drawSprite(g, image, warrior.getX(), warrior.getY(), isFacingLeft(warrior));
    }

    private void drawDestroyer(Graphics g, DestroyerSnapshot destroyer) {
        if (destroyer.isHidden()) {
            return;
        }
        BufferedImage image = destroyerImageFor(destroyer);
        if (image == null) {
            drawCircle(g, destroyer.getX(), destroyer.getY(), destroyer.getRadius(), Color.MAGENTA);
            return;
        }
        // Efek setengah transparan menandakan destroyer masih dalam masa kebal awal (spawn protection).
        if (destroyer.getAge() < GameReducer.getSpawnProtectionTicks()) {
            int x = (int) (destroyer.getX() - image.getWidth() / 2.0);
            int y = (int) (destroyer.getY() - image.getHeight() / 2.0);
            drawWithAlpha(g, image, x, y, 0.5f);
        } else {
            drawSprite(g, image, destroyer.getX(), destroyer.getY(), isFacingLeft(destroyer));
        }
    }

    // Membalik koordinat tujuan X (x + width ke x) untuk mencerminkan sprite secara horizontal tanpa membuat gambar baru.
    private void drawSprite(Graphics g, BufferedImage image, double centerX, double centerY, boolean faceLeft) {
        int width = image.getWidth();
        int height = image.getHeight();
        int x = (int) (centerX - width / 2.0);
        int y = (int) (centerY - height / 2.0);
        if (!faceLeft) {
            g.drawImage(image, x, y, null);
        } else {
            g.drawImage(image, x + width, y, x, y + height, 0, 0, width, height, null);
        }
    }

    private int burnPoseIndex(DestroyerSnapshot destroyer) {
        return destroyer.getIgniteTicks() * DESTROYER_BURN_FRAME_COUNT / GameReducer.getIgniteDurationTick();
    }

    private void drawExtinguishedBar(Graphics g, EcowarriorSnapshot w) {
        if (w.getExtinguishedTicks() == 0) {
            return;
        }
        double progress = Math.min(1.0, (double) w.getExtinguishedTicks() / w.getActionDuration());
        double topY = w.getY() - spriteHalfHeight(warriorImageFor(w), w.getRadius()) - PROGRESS_BAR_GAP - PROGRESS_BAR_HEIGHT;
        drawProgressBar(g, w.getX(), topY, progress, EXTINGUISHED_BAR_COLOR);
    }

    private void refreshSnapshot() {
        this.bulletSnapshots = currentState.snapshotBullet();
        this.destroyerSnapshots = currentState.snapshotDestroyer();
        this.ecowarriorSnapshots = currentState.snapshotEcowarrior();
        this.fieldSnapshots = currentState.snapshotField();
        this.treeSnapshots = currentState.snapshotTree();
        this.shopSnapshot = currentState.snapshotShop();
    }

    // Bilah HP hanya muncul jika HP berkurang agar layar tidak penuh saat seluruh unit masih sehat.
    private void drawDestroyerHpBar(Graphics g, DestroyerSnapshot d) {
        if (d.isHidden() || d.getHpRatio() >= 1.0) {
            return;
        }
        double topY = d.getY() + spriteHalfHeight(destroyerImageFor(d), d.getRadius()) + PROGRESS_BAR_GAP;
        drawProgressBar(g, d.getX(), topY, d.getHpRatio(), DESTROYER_HP_BAR_COLOR);
    }

    private void drawWarriorHpBar(Graphics g, EcowarriorSnapshot w) {
        if (w.isHidden() || w.getHpRatio() >= 1.0) {
            return;
        }
        double topY = w.getY() + spriteHalfHeight(warriorImageFor(w), w.getRadius()) + PROGRESS_BAR_GAP;
        drawProgressBar(g, w.getX(), topY, w.getHpRatio(), WARRIOR_HP_BAR_COLOR);
    }
}
