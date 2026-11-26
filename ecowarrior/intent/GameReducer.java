package intent;

import model.*;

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
    private static final double BULLET_RADIUS = 15;
    private static final double MOVE_MARGIN = 20;
    private static final int IGNITE_INTERVAL = 10;
    private static final int BURN_DURATION_TICKS = 300;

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

    private void tick(GameState currentState, GameIntent intent){
        spawnUnit(currentState);
        moveDestroyers(currentState);
        updateField(currentState);
        updateWarriors(currentState);
        moveBullets(currentState);
        sweepDeadObjects(currentState);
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
            if(D.distanceTo(D.getDesX(), D.getDesY()) == 0){
                D.setDesX(MOVE_MARGIN + currentState.getRandom().nextDouble() * (GameState.getAreaWidth() - 2 * MOVE_MARGIN));
                D.setDesY(MOVE_MARGIN + currentState.getRandom().nextDouble() * (GameState.getAreaHeight() - 2 * MOVE_MARGIN));
            }
            D.moveToward(D.getDesX(), D.getDesY(), D.getSpeed());
            D.setFireDropCounter(D.getFireDropCounter() + 1);
            if(D.getFireDropCounter() >= IGNITE_INTERVAL){
                igniteField(currentState, D);
            }
        }
    }

    private void igniteField(GameState currentState, Destroyer D){
        int kolom = (int) (D.getX() / GameState.getCellSize());
        int baris = (int) (D.getY() / GameState.getCellSize());
        Field f = currentState.getFields().get(baris * GameState.getCols() + kolom);
        if(f.getState() == FieldState.HEALTHY){
            f.setState(FieldState.BURNING);
            f.setBurnTicks(0);
        }
        D.setFireDropCounter(0);
    }

    private void updateField(GameState currentState){
        for(Field F : currentState.getFields()){
            if(F.getState() == FieldState.BURNING){
                F.setBurnTicks(F.getBurnTicks() + 1);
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
            w.setTarget(null);
            return;
        }
        if(w.distanceTo(t.getX(), t.getY()) > SHOOT_RANGE){
            w.moveToward(t.getX(), t.getY(), w.getSpeed());
            return;
        }
        if(w.getCooldown() == 0){
            currentState.getBullets().add(new Bullet(w.getX(), w.getY(), BULLET_RADIUS, BULLET_SPEED, t));
            w.setCooldown(COOLDOWN_TICKS);
        }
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

    public static int getIgniteInterval() {
        return IGNITE_INTERVAL;
    }

    public static int getBurnDurationTicks() {
        return BURN_DURATION_TICKS;
    }
}
