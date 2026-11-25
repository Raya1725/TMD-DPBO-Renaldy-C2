package intent;

import model.*;

public class GameReducer {
    public static final int INTERVAL_SPAWN = 60;
    public static final int MAX_SPAWN = 4;
    public static final double ECO_SPEED = 10;
    public static final double DESTROYER_SPEED = 5;
    public static final double BULLET_SPEED = 10;
    public static final double SHOOT_RANGE = 30;
    public static final int COOLDOWN_TICKS = 10;
    public static final double HIT_RADIUS = 4;
    public static final double DESTROYER_RADIUS = 15;
    public static final double ECO_RADIUS = 15;
    public static final double BULLET_RADIUS = 15;
    public static final double MOVE_MARGIN = 20;
    public static final int IGNITE_INTERVAL = 10;
    public static final int BURN_DURATION_TICKS = 300;

    public GameState reduce(GameState currentState, GameIntent intent){
        if(currentState.getStatus() == GameStatus.GAME_OVER){
            return currentState;
        }
        else{
            if(intent.getType() == GameIntentType.MOUSE_CLICK){
                handleClick(currentState, intent);
            }
            else if(intent.getType() == GameIntentType.TICK){
//                tick(currentState, intent);
                spawnUnit(currentState);
            }
            else if(intent.getType() == GameIntentType.STOP_GAME){
                currentState.setStatus(GameStatus.GAME_OVER);
            }
            return currentState;
        }
    }

    private void tick(GameState currentState, GameIntent intent){

    }

    private void handleClick(GameState currentState, GameIntent intent){

    }

    private void spawnUnit(GameState currentState){
        if(currentState.getEcoWarriors().size() < MAX_SPAWN){
            currentState.setSpawnEco(currentState.getSpawnEco() + 1);
            if(currentState.getSpawnEco() == INTERVAL_SPAWN){
                currentState.getEcoWarriors().add(new EcoWarrior(GameState.POS_X_ECO, GameState.POS_Y_ECO, ECO_RADIUS, ECO_SPEED));
                currentState.setSpawnEco(0);
            }
        }
        if(currentState.getDestroyers().size() < MAX_SPAWN){
            currentState.setSpawnDestroyer(currentState.getSpawnDestroyer() + 1);
            if(currentState.getSpawnDestroyer() == INTERVAL_SPAWN){
                currentState.getDestroyers().add(new Destroyer(GameState.POS_X_DESTROYER, GameState.POS_Y_DESTROYER, DESTROYER_RADIUS, DESTROYER_SPEED));
                currentState.setSpawnDestroyer(0);
            }
        }
    }

    private void moveDestroyers(GameState currentState){
        for(Destroyer D : currentState.getDestroyers()){
            if(D.distanceTo(D.getDesX(), D.getDesY()) == 0){
                D.setDesX(MOVE_MARGIN + currentState.getRandom().nextDouble() * (GameState.AREA_WIDTH - 2 * MOVE_MARGIN));
                D.setDesY(MOVE_MARGIN + currentState.getRandom().nextDouble() * (GameState.AREA_HEIGHT - 2 * MOVE_MARGIN));
            }
            D.moveToward(D.getDesX(), D.getDesY(), D.getSpeed());
            D.setFireDropCounter(D.getFireDropCounter() + 1);
            if(D.getFireDropCounter() >= IGNITE_INTERVAL){
                igniteField(currentState, D);
            }
        }
    }

    private void igniteField(GameState currentState, Destroyer D){
        int kolom = (int) (D.getX() / GameState.CELL_SIZE);
        int baris = (int) (D.getY() / GameState.CELL_SIZE);
        Field f = currentState.getFields().get(baris * GameState.COLS + kolom);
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
            }
            if(F.getBurnTicks() >= BURN_DURATION_TICKS){
                F.setState(FieldState.BURNT);
                currentState.setBurntCount(currentState.getBurntCount() + 1);
            }
        }
        if(currentState.getBurntCount() == currentState.getFields().size()){
            currentState.setStatus(GameStatus.GAME_OVER);
        }
    }

    private boolean isTargetValid(GameObject t){
        if(t instanceof Field){
            return ((Field) t).getState() == FieldState.BURNING;
        }
        return t.getAlive();
    }
}
