package view;

import intent.GameReducer;
import intent.GameState;
import model.*;

import java.awt.*;
import javax.swing.AbstractAction;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import intent.GameIntent;
import intent.GameIntentType;

public class GamePanel extends JPanel {
    private static final int BUNKER_SIZE = 40;
    private static final int BULLET_DRAW_RADIUS = 4;
    private static final int HUD_X = 10;
    private static final int HUD_Y_START = 520;
    private static final int HUD_LINE_HEIGHT = 20;
    private static final int HUD_BOX_WIDTH = 150;
    private static final int HUD_BOX_HEIGHT = 46;
    private final Consumer<GameIntent> intentSender;
    private static final String DESTROYER_WALK_PATH_PREFIX = "assets/Destroyer/demon_walk_";
    private static final String DESTROYER_BURN_PATH_PREFIX = "assets/Destroyer/demon_burn_";
    private static final int DESTROYER_FRAME_START_INDEX = 1;
    private static final int DESTROYER_WALK_FRAME_COUNT = 4;
    private static final int DESTROYER_BURN_FRAME_COUNT = 3;
    private static final int DESTROYER_WALK_FRAME_MS = 100;
    private static final boolean DESTROYER_FACES_LEFT_BY_DEFAULT = false;

    private static final String GRASS_HEALTHY_PATH = "assets/GrassTile/grass_healthy.png";
    private static final String GRASS_BURNT_PATH = "assets/GrassTile/grass_burnt.png";
    private static final String FIRE_PATH_PREFIX = "assets/Fire/fire_";
    private static final String PATH_SUFFIX = ".png";
    private static final int FIRE_FRAME_COUNT = 8;
    private static final int FIRE_FRAME_DURATION_MS = 100;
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

    private static final String WARRIOR_IDLE_PATH_PREFIX = "assets/EcoWarrior/warrior_idle_";
    private static final String WARRIOR_RUN_PATH_PREFIX = "assets/EcoWarrior/warrior_run_";
    private static final String WARRIOR_ATTACK_PATH_PREFIX = "assets/EcoWarrior/warrior_attack_";
    private static final int WARRIOR_FRAME_START_INDEX = 1;
    private static final int WARRIOR_FRAME_COUNT = 4;
    private static final int WARRIOR_IDLE_FRAME_MS = 200;
    private static final int WARRIOR_RUN_FRAME_MS = 120;
    private static final int WARRIOR_ATTACK_FRAME_MS = 80;
    private static final boolean WARRIOR_FACES_LEFT_BY_DEFAULT = true;

    private static final Color BURNING_FALLBACK_COLOR = new Color(255, 60, 0, 140);
    private static final Color GRID_COLOR = new Color(0, 0, 0, 60);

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
    private static final int PROGRESS_BAR_WIDTH = 36;
    private static final int PROGRESS_BAR_HEIGHT = 5;
    private static final int PROGRESS_BAR_GAP = 3;
    private static final Color PROGRESS_BAR_BACK_COLOR = Color.DARK_GRAY;
    private static final Color PROGRESS_BAR_BORDER_COLOR = Color.BLACK;
    private static final Color IGNITE_BAR_COLOR = Color.ORANGE;
    private static final Color EXTINGUISHED_BAR_COLOR = Color.CYAN;

    private final GameState currentState;
    private final Object lock;
    private final BufferedImage grassHealthyImage;
    private final BufferedImage grassBurntImage;
    private final BufferedImage[] fireFrames;
    private final BufferedImage[] warriorIdleFrames;
    private final BufferedImage[] warriorRunFrames;
    private final BufferedImage[] warriorAttackFrames;
    private final BufferedImage[] treeHealthyImages;
    private final BufferedImage[] treeBurntImages;
    private final BufferedImage[] destroyerWalkFrame;
    private final BufferedImage[] destroyerBurnFrame;

    public GamePanel(GameState currentState, Object lock, Consumer<GameIntent> intentSender){
        this.currentState = currentState;
        this.lock = lock;
        this.intentSender = intentSender;
        setPreferredSize(new Dimension((int) GameState.getAreaWidth(), (int) GameState.getAreaHeight()));
        this.grassHealthyImage = ImageLoader.load(GRASS_HEALTHY_PATH);
        this.grassBurntImage = ImageLoader.load(GRASS_BURNT_PATH);
        this.fireFrames = loadFrame(FIRE_PATH_PREFIX, FIRE_FRAME_COUNT, FIRE_FRAME_START_INDEX);
        this.warriorIdleFrames = loadFrame(WARRIOR_IDLE_PATH_PREFIX, WARRIOR_FRAME_COUNT, WARRIOR_FRAME_START_INDEX);
        this.warriorAttackFrames = loadFrame(WARRIOR_ATTACK_PATH_PREFIX, WARRIOR_FRAME_COUNT, WARRIOR_FRAME_START_INDEX);
        this.warriorRunFrames = loadFrame(WARRIOR_RUN_PATH_PREFIX, WARRIOR_FRAME_COUNT, WARRIOR_FRAME_START_INDEX);
        this.treeHealthyImages = loadFrame(TREE_HEALTHY_PATH_PREFIX, GameState.getTreeVariantCount(), TREE_START_INDEX);
        this.treeBurntImages = loadFrame(TREE_BURNT_PATH_PREFIX, GameState.getTreeVariantCount(), TREE_START_INDEX);
        this.destroyerWalkFrame = loadFrame(DESTROYER_WALK_PATH_PREFIX, DESTROYER_WALK_FRAME_COUNT, DESTROYER_FRAME_START_INDEX);
        this.destroyerBurnFrame = loadFrame(DESTROYER_BURN_PATH_PREFIX, DESTROYER_BURN_FRAME_COUNT, DESTROYER_FRAME_START_INDEX);
        setupMouse();
        setupKeyboard();
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        synchronized (lock){
            drawFields(g);
            drawTrees(g);
            drawBunkers(g);
            drawUnit(g);
            drawBars(g);
            drawHud(g);
        }
    }

    private void drawFields(Graphics g){
        for(Field f : currentState.getFields()){
            drawField(g, f);
        }
    }

    private Color warnaPetak(FieldState status){
        switch (status){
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

    private void drawBunkers(Graphics g){
        int xD = (int) (GameState.getPosXDestroyer() - ( (BUNKER_SIZE / 2)));
        int xE = (int) (GameState.getPosXEco() - (BUNKER_SIZE / 2));
        int yD = (int) (GameState.getPosYDestroyer() - (BUNKER_SIZE / 2));
        int yE = (int) (GameState.getPosYEco() - (BUNKER_SIZE / 2));
        g.setColor(Color.MAGENTA);
        g.fillRect(xD, yD, BUNKER_SIZE, BUNKER_SIZE);
        g.setColor(Color.YELLOW);
        g.fillRect(xE, yE, BUNKER_SIZE, BUNKER_SIZE);
    }

    private void drawCircle(Graphics g, double x, double y, double radius, Color color){
        g.setColor(color);
        int xA = (int) (x - radius);
        int yA = (int) (y - radius);
        int diameter = (int) (2 * radius);
        g.fillOval(xA, yA, diameter, diameter);
    }

    private void drawUnit(Graphics g){
        for(Destroyer d : currentState.getDestroyers()){
            drawDestroyer(g, d);
        }
        for(EcoWarrior w : currentState.getEcoWarriors()){
            drawWarrior(g, w);
        }
        for(Bullet b : currentState.getBullets()){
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

    private double spriteHalfHeight(BufferedImage image, double radius){
        if(image == null){
            return radius;
        }
        return (image.getHeight() / 2.0);
    }

    private void drawIgniteBar(Graphics g, Destroyer d){
        if(d.getIgniteTicks() == 0){
            return;
        }
        double progress = Math.min(1.0, (double) d.getIgniteTicks() / GameReducer.getIgniteTick());
        double topY = d.getY() - spriteHalfHeight(destroyerImageFor(d), d.getRadius()) - PROGRESS_BAR_GAP - PROGRESS_BAR_HEIGHT;
        drawProgressBar(g, d.getX(), topY, progress, IGNITE_BAR_COLOR);
    }

    private void drawHud(Graphics g){
        g.setColor(Color.DARK_GRAY);
        g.fillRect(HUD_X - 5, HUD_Y_START - 16, HUD_BOX_WIDTH, HUD_BOX_HEIGHT);
        g.setColor(Color.WHITE);
        g.drawString("Destroyer: " + currentState.getDestroyerDefeated(), HUD_X, HUD_Y_START);
        g.drawString("Fire: " + currentState.getFireExtinguished(), HUD_X, HUD_Y_START + HUD_LINE_HEIGHT);
    }

    private void setupMouse(){
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                super.mousePressed(e);
                intentSender.accept(new GameIntent(GameIntentType.MOUSE_CLICK, e.getX(), e.getY()));
            }
        });
    }

    private void setupKeyboard(){
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "stop");
        getActionMap().put("stop", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                intentSender.accept(new GameIntent(GameIntentType.STOP_GAME));
            }
        });
    }

    public static int getBunkerSize() {
        return BUNKER_SIZE;
    }

    public static int getBulletDrawRadius() {
        return BULLET_DRAW_RADIUS;
    }

    private BufferedImage[] loadFrame(String pathPrefix, int frameCount, int startIndex){
        BufferedImage[] frame = new BufferedImage[frameCount];
        for(int i = 0; i < frameCount; i++){
            frame[i] = ImageLoader.load(pathPrefix + (startIndex + i) + PATH_SUFFIX);
            if(frame[i] == null){
                return null;
            }
        }
        return frame;
    }

    private void drawField(Graphics g, Field f){
        int cellX = (int) (f.getX() - GameState.getCellSize() / 2);
        int cellY = (int) (f.getY() - GameState.getCellSize() / 2);
        int size = (int) (GameState.getCellSize());
        BufferedImage tile = imageFor(f.getState());
        if(tile == null){
            g.setColor(warnaPetak(f.getState()));
            g.fillRect(cellX, cellY, size, size);
        }
        else{
            g.drawImage(tile, cellX, cellY, size, size, null);
        }
        g.setColor(GRID_COLOR);
        g.drawRect(cellX, cellY, size, size);
        if(f.getState() == FieldState.BURNING && !f.getHasTree()){
            drawFlames(g, f, cellX, cellY);
        }
    }

    private double burnProgress(Field f){
        return Math.min(1.0, (double) f.getBurnTicks() / GameReducer.getBurnDurationTicks());
    }

    private void drawWithAlpha(Graphics g, BufferedImage image, int x, int y, float alpha){
        Graphics2D g2 = (Graphics2D) g;
        Composite old = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2.drawImage(image, x, y, null);
        g2.setComposite(old);
    }

    private void drawBars(Graphics g){
        for(Destroyer d : currentState.getDestroyers()){
            drawIgniteBar(g, d);
        }
        for(EcoWarrior w : currentState.getEcoWarriors()){
            drawExtinguishedBar(g, w);
        }
    }

    private void drawTrees(Graphics g){
        for(Tree t : currentState.getTrees()){
            drawTree(g, t);
        }
    }

    private void drawTree(Graphics g, Tree t){
        Field f = currentState.getFields().get(t.getFieldIndex());
        int variant = t.getVariant();
        if(treeHealthyImages == null || treeBurntImages == null){
            g.fillRect((int) t.getX(), (int) t.getY(), TREE_PLACEHOLDER_WIDTH, TREE_PLACEHOLDER_HEIGHT);
        }
        else{
            BufferedImage image = treeHealthyImages[variant];
            int x = (int) (t.getX() -  image.getWidth()/ 2.0);
            int y = (int) (t.getY() - image.getHeight());
            if(f.getState() == FieldState.HEALTHY){
                g.drawImage(treeHealthyImages[variant], x, y, null);
            }
            else if(f.getState() == FieldState.BURNING){
                g.drawImage(treeHealthyImages[variant], x, y, null);
                drawWithAlpha(g, treeBurntImages[variant], x, y, (float) burnProgress(f));
                int[][] offsets = scaledOffsets(TREE_FLAME_OFFSETS, image.getWidth(), image.getHeight());
                drawFlameSet(g, offsets, flameCountFor(f), x, y, (int) (image.getWidth() * TREE_FLAME_SIZE_RATIO), t.getFieldIndex());
            }
            else{
                g.drawImage(treeBurntImages[variant], x, y, null);
            }
        }
    }

    private int[][] scaledOffsets(double[][] ratios, int width, int height){
        int[][] result = new int[ratios.length][2];
        for(int i = 0; i < ratios.length; i++){
            result[i][0] = (int) (ratios[i][0] * width);
            result[i][1] = (int) (ratios[i][1] * height);
        }
        return result;
    }

    private BufferedImage imageFor(FieldState status){
        if(status == FieldState.BURNT){
            return grassBurntImage;
        }
        return grassHealthyImage;
    }

    private void drawFlames(Graphics g, Field f, int cellX, int cellY){
        if(fireFrames == null){
            g.setColor(BURNING_FALLBACK_COLOR);
            g.fillRect(cellX, cellY, (int) GameState.getCellSize(), (int) GameState.getCellSize());
        }
        else{
            int fireWidth = (int) (GameState.getCellSize() * FIRE_SIZE_RATIO);
            int tilePhase = (int) (f.getX() / GameState.getCellSize()) * TILE_PHASE_STEP + (int) (f.getY() / GameState.getCellSize());
            drawFlameSet(g, FLAME_OFFSETS, FLAME_OFFSETS.length, cellX, cellY, fireWidth, tilePhase);
        }
    }

    private void drawFlameSet(Graphics g, int[][] offsets, int count, int basex, int baseY, int flameWidth, int phase){
        if(fireFrames == null){
            return;
        }
        int flameHeight = flameWidth * fireFrames[0].getHeight() / fireFrames[0].getWidth();
        long tick = System.currentTimeMillis() / FIRE_FRAME_DURATION_MS;
        for(int i = 0; i < count; i++){
            int frame = (int) ((tick + phase + i * FIRE_PHASE_STEP) % FIRE_FRAME_COUNT);
            g.drawImage(fireFrames[frame], basex + offsets[i][0], baseY + offsets[i][1], flameWidth, flameHeight, null);
        }
    }

    private BufferedImage currentFrame(BufferedImage[] frames, int frameDurationMs){
        if(frames == null || frames.length == 0){
            return null;
        }
        else{
            int index = (int) ((System.currentTimeMillis() / frameDurationMs) % frames.length);
            return frames[index];
        }
    }

    private int flameCountFor(Field f){
        return 1 + (int) (burnProgress(f) * TREE_FLAME_OFFSETS.length);
    }

    private BufferedImage warriorImagefor(EcoWarrior warrior){
        if(warrior.getCooldown() > 0){
            return currentFrame(warriorAttackFrames, WARRIOR_ATTACK_FRAME_MS);
        }
        if(warrior.getTarget() != null){
            return currentFrame(warriorRunFrames, WARRIOR_RUN_FRAME_MS);
        }
        return currentFrame(warriorIdleFrames, WARRIOR_IDLE_FRAME_MS);
    }

    private BufferedImage destroyerImageFor(Destroyer D){
        if(D.getIgniteTicks() > 0 && destroyerBurnFrame != null){
            return destroyerBurnFrame[burnPoseIndex(D)];
        }
        return currentFrame(destroyerWalkFrame, DESTROYER_WALK_FRAME_MS);
    }

    private boolean isFacingLeft(EcoWarrior warrior){
        if(warrior.getTarget() == null){
            return WARRIOR_FACES_LEFT_BY_DEFAULT;
        }
        return warrior.getTarget().getX() < warrior.getX();
    }

    private boolean isFacingLeft(Destroyer D){
        return D.getDesX() < D.getX();
    }

    private void drawWarrior(Graphics g, EcoWarrior warrior){
        BufferedImage image = warriorImagefor(warrior);
        if(image == null){
            drawCircle(g, warrior.getX(), warrior.getY(), warrior.getRadius(), Color.YELLOW);
            return;
        }
        drawSprite(g, image, warrior.getX(), warrior.getY(), isFacingLeft(warrior));
    }

    private void drawDestroyer(Graphics g, Destroyer D){
        BufferedImage image = destroyerImageFor(D);
        if(image == null){
            drawCircle(g, D.getX(), D.getY(), D.getRadius(), Color.MAGENTA);
            return;
        }
        drawSprite(g, image, D.getX(), D.getY(), isFacingLeft(D));
    }

    private void drawSprite(Graphics g, BufferedImage image, double centerX, double centerY, boolean faceLeft){
        int width = image.getWidth();
        int height = image.getHeight();
        int x = (int) (centerX - width / 2.0);
        int y = (int) (centerY - height / 2.0);
        if(!faceLeft){
            g.drawImage(image, x, y, null);
        }
        else{
            g.drawImage(image, x + width, y, x, y + height, 0, 0, width, height, null);
        }
    }

    private int burnPoseIndex(Destroyer D){
        return D.getIgniteTicks() * DESTROYER_BURN_FRAME_COUNT / GameReducer.getIgniteTick();
    }

    private void drawExtinguishedBar(Graphics g, EcoWarrior w){
        if(w.getExtinguishedTick() == 0){
            return;
        }
        double progress = Math.min(1.0, (double) w.getExtinguishedTick() / GameReducer.getExtinguishedTick());
        double topY = w.getY() - spriteHalfHeight(warriorImagefor(w), w.getRadius()) - PROGRESS_BAR_GAP - PROGRESS_BAR_HEIGHT;
        drawProgressBar(g, w.getX(), topY, progress, EXTINGUISHED_BAR_COLOR);
    }
}
