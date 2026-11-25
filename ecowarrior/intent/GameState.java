package intent;

import model.Bullet;
import model.Destroyer;
import model.EcoWarrior;
import model.Field;

import java.util.ArrayList;
import java.util.Random;

public class GameState {
    public static final double AREA_WIDTH = 800;
    public static final double AREA_HEIGHT = 600;
    public static final double POS_X_DESTROYER = 30;
    public static final double POS_Y_DESTROYER = 30;
    public static final double POS_X_ECO = 770;
    public static final double POS_Y_ECO = 570;
    public static final double CELL_SIZE = 100;
    public static final int ROWS = (int) (AREA_HEIGHT / CELL_SIZE);
    public static final int COLS = (int) (AREA_WIDTH / CELL_SIZE);


    private ArrayList<EcoWarrior> ecoWarriors;
    private ArrayList<Destroyer> destroyers;
    private ArrayList<Bullet> bullets;
    private ArrayList<Field> fields;
    private int destroyerDefeated;
    private int fireExtinguished;
    private int achievement;
    private String username;
    private GameStatus status;
    private int spawnEco;
    private int spawnDestroyer;
    private Random random;
    private int burntCount;

    public GameState(){
        this.ecoWarriors = new ArrayList<>();
        this.destroyers = new ArrayList<>();
        this.bullets = new ArrayList<>();
        this.fields = new ArrayList<>();
        for(int baris = 0; baris < ROWS; baris++){
            for(int kolom = 0; kolom < COLS; kolom++){
                double x = kolom * CELL_SIZE + CELL_SIZE / 2;
                double y = kolom * CELL_SIZE + CELL_SIZE / 2;
                double radius = CELL_SIZE / 2;
                this.fields.add(new Field(x, y, radius));
            }
        }
        this.destroyerDefeated = 0;
        this.fireExtinguished = 0;
        this.achievement = 0;
        this.username = null;
        this.status = GameStatus.PLAYING;
        this.spawnEco = 0;
        this.spawnDestroyer = 0;
        this.random = new Random();
        this.burntCount = 0;
    }

    public ArrayList<Bullet> getBullets() {
        return bullets;
    }

    public ArrayList<Destroyer> getDestroyers() {
        return destroyers;
    }

    public ArrayList<EcoWarrior> getEcoWarriors() {
        return ecoWarriors;
    }

    public GameStatus getStatus() {
        return status;
    }

    public int getAchievement() {
        return achievement;
    }

    public int getDestroyerDefeated() {
        return destroyerDefeated;
    }

    public int getFireExtinguished() {
        return fireExtinguished;
    }

    public int getSpawnDestroyer() {
        return spawnDestroyer;
    }
    public int getSpawnEco() {
        return spawnEco;
    }

    public Random getRandom() {
        return random;
    }

    public String getUsername() {
        return username;
    }

    public ArrayList<Field> getFields() {
        return fields;
    }

    public int getBurntCount() {
        return burntCount;
    }

    public void setAchievement(int achievement) {
        this.achievement = achievement;
    }

    public void setBullets(ArrayList<Bullet> bullets) {
        this.bullets = bullets;
    }

    public void setDestroyerDefeated(int destroyerDefeated) {
        this.destroyerDefeated = destroyerDefeated;
    }

    public void setDestroyers(ArrayList<Destroyer> destroyers) {
        this.destroyers = destroyers;
    }

    public void setEcoWarriors(ArrayList<EcoWarrior> ecoWarriors) {
        this.ecoWarriors = ecoWarriors;
    }

    public void setFireExtinguished(int fireExtinguished) {
        this.fireExtinguished = fireExtinguished;
    }

    public void setRandom(Random random) {
        this.random = random;
    }

    public void setSpawnDestroyer(int spawnDestroyer) {
        this.spawnDestroyer = spawnDestroyer;
    }

    public void setSpawnEco(int spawnEco) {
        this.spawnEco = spawnEco;
    }

    public void setStatus(GameStatus status) {
        this.status = status;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setFields(ArrayList<Field> fields) {
        this.fields = fields;
    }

    public void setBurntCount(int burnCount) {
        this.burntCount = burnCount;
    }
}
