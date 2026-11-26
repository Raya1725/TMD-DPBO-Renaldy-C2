package view;

import intent.GameState;
import model.Bullet;
import model.Destroyer;
import model.EcoWarrior;
import model.Field;
import model.FieldState;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.AbstractAction;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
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

    private GameState currentState;
    private final Object lock;

    public GamePanel(GameState currentState, Object lock, Consumer<GameIntent> intentSender){
        this.currentState = currentState;
        this.lock = lock;
        this.intentSender = intentSender;
        setPreferredSize(new Dimension((int) GameState.getAreaWidth(), (int) GameState.getAreaHeight()));
        setupMouse();
        setupKeyboard();
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        synchronized (lock){
            drawFields(g);
            drawBunkers(g);
            drawUnit(g);
            drawHud(g);
        }
    }

    private void drawFields(Graphics g){
        int ukuran = (int) GameState.getCellSize();
        for(Field f : currentState.getFields()){
            int x = (int) (f.getX() - GameState.getCellSize() / 2);
            int y = (int) (f.getY() - GameState.getCellSize() / 2);
            g.setColor(warnaPetak(f.getState()));
            g.fillRect(x, y, ukuran, ukuran);
            g.setColor(Color.DARK_GRAY);
            g.drawRect(x, y, ukuran, ukuran);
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
            drawCircle(g, d.getX(), d.getY(), d.getRadius(), Color.MAGENTA);
        }
        for(EcoWarrior w : currentState.getEcoWarriors()){
            drawCircle(g, w.getX(), w.getY(), w.getRadius(), Color.YELLOW);
        }
        for(Bullet b : currentState.getBullets()){
            drawCircle(g, b.getX(), b.getY(), b.getRadius(), Color.WHITE);
        }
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
}
