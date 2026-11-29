package intent;

import model.*;
import java.util.ArrayList;
import java.util.List;

public class GameReducer {
    private static final int INTERVAL_SPAWN = 60;
    private static final int MAX_SPAWN = 4;
    private static final double ECO_SPEED = 10;
    private static final double DESTROYER_SPEED = 5;
    private static final double BULLET_SPEED = 10;
    private static final double SHOOT_RANGE = 30;
    private static final int COOLDOWN_TICKS = 10;
    private static final double HIT_RADIUS = 4;
    private static final double DESTROYER_RADIUS = 15;
    private static final double ECO_RADIUS = 15;
    private static final double BULLET_RADIUS = 4;
    private static final double MOVE_MARGIN = 20;
    private static final int BURN_DURATION_TICKS = 420;
    private static final int BURN_COOLDOWN_TICKS = 180;
    private static final int SPREAD_TICKS = 300;
    private static final int[] NEIGHBOR_ROW = {-1, 1, 0, 0};
    private static final int[] NEIGHBOR_COL = {0, 0, -1, 1};
    private static final int IGNITE_TICK = 90;
    private static final int EXTINGUISHED_TICK = 60;

    public GameState reduce(GameState currentState, GameIntent intent){
        if(currentState.getStatus() == GameStatus.GAME_OVER){
            return currentState;
        }
        else{
            if(intent.getType() == GameIntentType.MOUSE_CLICK){
                handleClick(currentState, intent);
            }
            else if(intent.getType() == GameIntentType.TICK){
                tick(currentState, intent);
            }
            else if(intent.getType() == GameIntentType.STOP_GAME){
                currentState.setStatus(GameStatus.GAME_OVER);
            }
            return currentState;
        }
    }

    public static int getBurnCooldownTicks(){
        return BURN_COOLDOWN_TICKS;
    }

    private void tick(GameState currentState, GameIntent intent){
        spawnUnit(currentState);
        moveDestroyers(currentState);
        updateField(currentState);
        updateWarriors(currentState);
        moveBullets(currentState);
        sweepDeadObjects(currentState);
    }

    private void progressIgnite(GameState currentState, Destroyer D, Tree T){
        D.setIgniteTicks(D.getIgniteTicks() + 1);
        if(D.getIgniteTicks() >= IGNITE_TICK){
            burnTree(currentState, D, T);
        }
    }

    private void handleClick(GameState currentState, GameIntent intent){
        GameObject kandidat = findCandidate(currentState, intent.getX(), intent.getY());
        if(kandidat == null){
            return;
        }
        if(isAlreadyTargeted(currentState, kandidat)){
            return;
        }
        EcoWarrior w = findNearestFreeWarrior(currentState, kandidat);
        if(w != null){
            w.setTarget(kandidat);
        }
    }

    private void spawnUnit(GameState currentState){
        if(currentState.getEcoWarriors().size() < MAX_SPAWN){
            currentState.setSpawnEco(currentState.getSpawnEco() + 1);
            if(currentState.getSpawnEco() == INTERVAL_SPAWN){
                currentState.getEcoWarriors().add(new EcoWarrior(GameState.getPosXEco(), GameState.getPosYEco(), ECO_RADIUS, ECO_SPEED));
                currentState.setSpawnEco(0);
            }
        }
        if(currentState.getDestroyers().size() < MAX_SPAWN){
            currentState.setSpawnDestroyer(currentState.getSpawnDestroyer() + 1);
            if(currentState.getSpawnDestroyer() == INTERVAL_SPAWN){
                currentState.getDestroyers().add(new Destroyer(GameState.getPosXDestroyer(), GameState.getPosYDestroyer(), DESTROYER_RADIUS, DESTROYER_SPEED));
                currentState.setSpawnDestroyer(0);
            }
        }
    }

    private void moveDestroyers(GameState currentState){
        for(Destroyer D : currentState.getDestroyers()){
            D.setFireDropCounter(D.getFireDropCounter() + 1);
            if(D.getFireDropCounter() >= BURN_COOLDOWN_TICKS){
                huntTree(currentState, D);
            }
            else{
                wander(currentState, D);
            }
        }
    }

    private boolean isTreeBurnable(GameState currentState, Tree T){
        return currentState.getFields().get(T.getFieldIndex()).getState() == FieldState.HEALTHY;
    }

    private Tree pickTree(GameState currentState){
        List<Tree> candidates = new ArrayList<>();
        for(Tree t : currentState.getTrees()){
            if(isTreeBurnable(currentState, t)){
                candidates.add(t);
            }
        }
        if(candidates.isEmpty()){
            return null;
        }
        return candidates.get(currentState.getRandom().nextInt(candidates.size()));
    }

    private void huntTree(GameState currentState, Destroyer D){
        if(D.getTargetTree() == null || !isTreeBurnable(currentState, D.getTargetTree())){
            D.setIgniteTicks(0);
            D.setTargetTree(pickTree(currentState));
            if(D.getTargetTree() == null){
                wander(currentState, D);
                return;
            }
        }
        Tree tree = D.getTargetTree();
        D.setDesX(tree.getX());
        D.setDesY(tree.getY());
        D.moveToward(tree.getX(), tree.getY(), D.getSpeed());
        if(D.distanceTo(tree.getX(), tree.getY()) == 0){
            progressIgnite(currentState, D, tree);
        }
    }

    private void burnTree(GameState currentState, Destroyer D, Tree T){
        Field f = currentState.getFields().get(T.getFieldIndex());
        if(f.getState() == FieldState.HEALTHY){
            f.setState(FieldState.BURNING);
            f.setBurnTicks(0);
        }
        D.setFireDropCounter(0);
        D.setIgniteTicks(0);
        D.setTargetTree(null);
    }

    private void wander(GameState currentState, Destroyer D){
        if(D.distanceTo(D.getDesX(), D.getDesY()) == 0){
            D.setDesX(MOVE_MARGIN + currentState.getRandom().nextDouble() * (GameState.getAreaWidth() - 2 * MOVE_MARGIN));
            D.setDesY(MOVE_MARGIN + currentState.getRandom().nextDouble() * (GameState.getAreaHeight() - 2 * MOVE_MARGIN));
        }
        D.moveToward(D.getDesX(), D.getDesY(), D.getSpeed());
    }


    private void updateField(GameState currentState){
        for(int i = 0; i < currentState.getFields().size(); i++){
            Field F = currentState.getFields().get(i);
            if(F.getState() == FieldState.BURNING){
                F.setBurnTicks(F.getBurnTicks() + 1);
                if(F.getBurnTicks() == SPREAD_TICKS){
                    spreadFire(currentState, i);
                }
                if(F.getBurnTicks() >= BURN_DURATION_TICKS){
                    F.setState(FieldState.BURNT);
                    currentState.setBurntCount(currentState.getBurntCount() + 1);
                }
            }
        }
        if(currentState.getBurntCount() >= currentState.getFields().size()){
            currentState.setStatus(GameStatus.GAME_OVER);
        }
    }

    private void spreadFire(GameState currentState, int index){
        int rows = GameState.getRows();
        int cols = GameState.getCols();
        int row = index / GameState.getCols();
        int col = index % GameState.getCols();
        for(int i = 0; i < NEIGHBOR_ROW.length; i++){
            int r = row + NEIGHBOR_ROW[i];
            int c = col + NEIGHBOR_COL[i];
            if(r >= 0 && r < rows && c >= 0 && c < cols){
                Field neighbor = currentState.getFields().get(r * cols + c);
                if(neighbor.getState() == FieldState.HEALTHY){
                    neighbor.setState(FieldState.BURNING);
                    neighbor.setBurnTicks(0);
                }
            }
        }
    }

    private boolean isTargetValid(GameObject t){
        if(t instanceof Field){
            return ((Field) t).getState() == FieldState.BURNING;
        }
        return t.getAlive();
    }

    private void updateWarriors(GameState currentState){
        for(EcoWarrior w : currentState.getEcoWarriors()){
            updateWarrior(w, currentState);
        }
    }

    private void updateWarrior(EcoWarrior w, GameState currentState){
        if(w.getCooldown() > 0){
            w.setCooldown(w.getCooldown() - 1);
        }
        if(w.getTarget() == null){
            return;
        }
        GameObject t = w.getTarget();
        if(!isTargetValid(t)){
            w.setExtinguishedTick(0);
            w.setTarget(null);
            return;
        }
        if(w.distanceTo(t.getX(), t.getY()) > SHOOT_RANGE){
            w.moveToward(t.getX(), t.getY(), w.getSpeed());
            return;
        }
        if(t instanceof Field){
            extinguished(currentState, w, (Field) t);
            return;
        }
        shootAt(currentState, w, t);
    }

    private void applyHit(GameState currentState, GameObject target){
        if(target instanceof Field){
            Field f = (Field) target;
            f.setState(FieldState.HEALTHY);
            f.setBurnTicks(0);
            currentState.setFireExtinguished(currentState.getFireExtinguished() + 1);
        }
        else{
            target.setAlive(false);
            currentState.setDestroyerDefeated(currentState.getDestroyerDefeated() + 1);
        }
    }

    private void moveBullets(GameState currentState){
        for(Bullet b : currentState.getBullets()){
            if(! isTargetValid(b.getTarget())) {
                b.setAlive(false);
            }
            else{
                GameObject t = b.getTarget();
                b.moveToward(t.getX(), t.getY(), b.getSpeed());
                if(b.distanceTo(t.getX(), t.getY()) <= HIT_RADIUS){
                    b.setAlive(false);
                    applyHit(currentState, t);
                }
            }
        }
    }

    private GameObject findCandidate(GameState currentState, double x, double y){
        GameObject kandidat = null;
        for(Destroyer D : currentState.getDestroyers()){
            if(D.getAlive() && D.distanceTo(x, y) <= D.getRadius()){
                kandidat = D;
            }
        }
        if(kandidat == null){
            if(x < 0 || x >= GameState.getAreaWidth() || y < 0 || y >= GameState.getAreaHeight()){
                return null;
            }
            int kolom = (int) (x/GameState.getCellSize());
            int baris = (int) (y/GameState.getCellSize());
            Field f = currentState.getFields().get(baris * GameState.getCols() + kolom);
            if(f.getState() == FieldState.BURNING){
                kandidat = f;
            }
        }
        return kandidat;
    }

    private boolean isAlreadyTargeted(GameState currentState, GameObject kandidat){
        boolean sudah = false;
        for(EcoWarrior w : currentState.getEcoWarriors()){
            if(w.getTarget() == kandidat){
                sudah = true;
            }
        }
        return sudah;
    }

    private EcoWarrior findNearestFreeWarrior(GameState currentState, GameObject kandidat){
        EcoWarrior terbaik = null;
        double jarakTerbaik = Double.MAX_VALUE;
        for(EcoWarrior w : currentState.getEcoWarriors()){
            double jarak = w.distanceTo(kandidat.getX(), kandidat.getY());
            if(w.getTarget() == null && jarak < jarakTerbaik){
                terbaik = w;
                jarakTerbaik = jarak;
            }
        }
        return terbaik;
    }

    private void sweepDeadObjects(GameState currentState){
        currentState.getDestroyers().removeIf(d -> !d.getAlive());
        currentState.getBullets().removeIf(b -> !b.getAlive());
    }

    private void shootAt(GameState currentState, EcoWarrior W, GameObject t){
        if(W.getCooldown() == 0){
            currentState.getBullets().add(new Bullet(W.getX(), W.getY(), BULLET_RADIUS, BULLET_SPEED, t));
            W.setCooldown(COOLDOWN_TICKS);
        }
    }

    private void extinguished(GameState currentState, EcoWarrior W, Field f){
        W.setExtinguishedTick(W.getExtinguishedTick() + 1);
        if(W.getExtinguishedTick() >= EXTINGUISHED_TICK){
            applyHit(currentState, f);
        }
    }

    public static int getIntervalSpawn() {
        return INTERVAL_SPAWN;
    }

    public static int getMaxSpawn() {
        return MAX_SPAWN;
    }

    public static double getEcoSpeed() {
        return ECO_SPEED;
    }

    public static double getDestroyerSpeed() {
        return DESTROYER_SPEED;
    }

    public static double getBulletSpeed() {
        return BULLET_SPEED;
    }

    public static double getShootRange() {
        return SHOOT_RANGE;
    }

    public static int getCooldownTicks() {
        return COOLDOWN_TICKS;
    }

    public static double getHitRadius() {
        return HIT_RADIUS;
    }

    public static double getDestroyerRadius() {
        return DESTROYER_RADIUS;
    }

    public static double getEcoRadius() {
        return ECO_RADIUS;
    }

    public static double getBulletRadius() {
        return BULLET_RADIUS;
    }

    public static double getMoveMargin() {
        return MOVE_MARGIN;
    }

    public static int getIgniteTick(){
        return IGNITE_TICK;
    }
    public static int getExtinguishedTick(){
        return EXTINGUISHED_TICK;
    }


    public static int getBurnDurationTicks() {
        return BURN_DURATION_TICKS;
    }
}
