package intent;

import model.*;

import java.util.*;

public class GameState {
    private static final double AREA_WIDTH = 800;
    private static final double AREA_HEIGHT = 600;
    private static final double POS_X_DESTROYER = 30;
    private static final double POS_Y_DESTROYER = 30;
    private static final double POS_X_ECO = 770;
    private static final double POS_Y_ECO = 570;
    private static final double CELL_SIZE = 100;
    private static final int ROWS = (int) (AREA_HEIGHT / CELL_SIZE);
    private static final int COLS = (int) (AREA_WIDTH / CELL_SIZE);
    private static final int TREE_COUNT = ROWS * COLS;
    private static final int TREE_JITTER = 25;
    private static final int TREE_RADIUS = 10;
    private static final int TREE_VARIANT_COUNT = 3;
    private static final int HAS_NO_TARGET = 0;

    private ArrayList<EcoWarrior> ecoWarriors;
    private ArrayList<Destroyer> destroyers;
    private ArrayList<Bullet> bullets;
    private ArrayList<Field> fields;
    private int destroyerDefeated;
    private int fireExtinguished;
    private String username;
    private GameStatus status;
    private GameOverReason reason;
    private int spawnEco;
    private int spawnDestroyer;
    private Random random;
    private int burntCount;
    private int achievement;
    private final ArrayList<Tree> trees;
    private int totalEarned;
    private int spent;
    private Shop shop;
    private int shopWindowTicks;
    private int nextShopTick;
    private final EnumMap<ItemType, Integer> prices;
    private final ArrayList<ItemType> shopOffer;
    private int speedBuffTicks;
    private int hoseBuffTicks;
    private int ecoCap;
    private int seedStock;
    private int shieldStock;
    private int bonusEarned;
    private boolean devModeUsed = false;
    private boolean devPaused = false;

    public GameState() {
        this.ecoWarriors = new ArrayList<>();
        this.destroyers = new ArrayList<>();
        this.bullets = new ArrayList<>();
        this.fields = new ArrayList<>();
        this.trees = new ArrayList<>();
        this.shopOffer = new ArrayList<>();
        this.prices = new EnumMap<>(ItemType.class);
        this.achievement = 0;
        this.totalEarned = 0;
        this.spent = 0;
        // Batas awal warrior sama dengan MAX_SPAWN agar Warrior Plus masih bisa dibeli.
        this.ecoCap = GameReducer.getMaxSpawn();
        for (int baris = 0; baris < ROWS; baris++) {
            for (int col = 0; col < COLS; col++) {
                double x = col * CELL_SIZE + CELL_SIZE / 2;
                double y = baris * CELL_SIZE + CELL_SIZE / 2;
                double radius = CELL_SIZE / 2;
                this.fields.add(new Field(x, y, radius));
            }
        }
        for (ItemType t : ItemType.values()) {
            this.prices.put(t, t.getBasePrice());
        }
        this.destroyerDefeated = 0;
        this.fireExtinguished = 0;
        this.username = null;
        this.status = GameStatus.PLAYING;
        this.spawnEco = 0;
        this.spawnDestroyer = 0;
        this.random = new Random();
        this.shop = null;
        this.shopWindowTicks = 0;
        this.nextShopTick = this.random.nextInt(GameReducer.getShopWindowTicks() - GameReducer.getShopLifetimeTicks());
        this.burntCount = 0;
        generateTree();
    }

    public void generateTree() {
        trees.clear();
        for (Field f : fields) {
            f.setHasTree(false);
        }
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < fields.size(); i++) {
            indices.add(i);
        }
        Collections.shuffle(indices, random);
        for (int i = 0; i < TREE_COUNT; i++) {
            int index = indices.get(i);
            Field f = fields.get(index);
            double dX = random.nextInt(2 * TREE_JITTER + 1) - TREE_JITTER;
            double dY = random.nextInt(2 * TREE_JITTER + 1) - TREE_JITTER;
            trees.add(new Tree(f.getX() + dX, f.getY() + dY, TREE_RADIUS, index, random.nextInt(TREE_VARIANT_COUNT)));
            f.setHasTree(true);
        }
        trees.sort(Comparator.comparingDouble(Tree::getY));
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

    public ArrayList<Tree> getTrees() {
        return this.trees;
    }

    public int getAchievement() {
        return this.achievement;
    }

    public void setAchievement(int achievement) {
        this.achievement = achievement;
    }

    /**
     * Mengambil bonus achievement di luar rumus kill dan api padam.
     *
     * @return total bonus
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public int getBonusEarned() {
        return this.bonusEarned;
    }

    /**
     * Mengubah bonus achievement di luar rumus kill dan api padam.
     *
     * @param bonusEarned total bonus
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public void setBonusEarned(int bonusEarned) {
        this.bonusEarned = bonusEarned;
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

    public GameOverReason getReason() {
        return this.reason;
    }

    public void setReason(GameOverReason reason) {
        this.reason = reason;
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

    public static double getAreaWidth() {
        return AREA_WIDTH;
    }

    public static double getAreaHeight() {
        return AREA_HEIGHT;
    }

    public static double getPosXDestroyer() {
        return POS_X_DESTROYER;
    }

    public static double getPosYDestroyer() {
        return POS_Y_DESTROYER;
    }

    public static double getPosXEco() {
        return POS_X_ECO;
    }

    public static double getPosYEco() {
        return POS_Y_ECO;
    }

    public static double getCellSize() {
        return CELL_SIZE;
    }

    public static int getRows() {
        return ROWS;
    }

    public static int getCols() {
        return COLS;
    }

    public static int getTreeVariantCount() {
        return TREE_VARIANT_COUNT;
    }

    /**
     * Mengambil jumlah bibit yang dimiliki pemain.
     *
     * @return stok bibit
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public int getSeedStock() {
        return seedStock;
    }

    /**
     * Mengubah jumlah bibit yang dimiliki pemain.
     *
     * @param seedStock stok bibit baru
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public void setSeedStock(int seedStock) {
        this.seedStock = seedStock;
    }

    public int getEcoCap() {
        return ecoCap;
    }

    public void setEcoCap(int ecoCap) {
        this.ecoCap = ecoCap;
    }

    public int getHoseBuffTicks() {
        return hoseBuffTicks;
    }

    public void setHoseBuffTicks(int hoseBuffTicks) {
        this.hoseBuffTicks = hoseBuffTicks;
    }

    public int getSpeedBuffTicks() {
        return speedBuffTicks;
    }

    public void setSpeedBuffTicks(int speedBuffTicks) {
        this.speedBuffTicks = speedBuffTicks;
    }

    public EnumMap<ItemType, Integer> getPrices() {
        return prices;
    }

    public ArrayList<ItemType> getShopOffer() {
        return shopOffer;
    }

    public Shop getShop() {
        return this.shop;
    }

    public int getShopWindowTicks() {
        return shopWindowTicks;
    }

    public void setShopWindowTicks(int shopWindowTicks) {
        this.shopWindowTicks = shopWindowTicks;
    }

    public int getNextShopTick() {
        return this.nextShopTick;
    }

    public void setNextShopTick(int nextShopTick) {
        this.nextShopTick = nextShopTick;
    }

    public int getTotalEarned() {
        return this.totalEarned;
    }

    public int getSpent() {
        return this.spent;
    }

    public void setTotalEarned(int totalEarned) {
        this.totalEarned = totalEarned;
    }

    public void setSpent(int spent) {
        this.spent = spent;
    }

    public void setShop(Shop shop) {
        this.shop = shop;
    }

    /**
     * Mengambil jumlah pelindung yang dimiliki pemain.
     *
     * @return stok pelindung
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public int getShieldStock() {
        return shieldStock;
    }

    /**
     * Mengubah jumlah pelindung yang dimiliki pemain.
     *
     * @param shieldStock stok pelindung baru
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public void setShieldStock(int shieldStock) {
        this.shieldStock = shieldStock;
    }

    public ArrayList<DestroyerSnapshot> snapshotDestroyer() {
        ArrayList<DestroyerSnapshot> data = new ArrayList<>();
        for (Destroyer d : destroyers) {
            data.add(new DestroyerSnapshot(
                    d.getX(),
                    d.getY(),
                    d.getRadius(),
                    d.getIgniteTicks(),
                    d.getDesX(),
                    d.getAge(),
                    d.getFrozenTicks() > 0,
                    d.getTier() == Destroyer.TIER_TWO,
                    d.isHidden(),
                    d.getTier() == Destroyer.TIER_TWO ? d.getHp() / (double) Destroyer.TIER_TWO_MAX_HP : 1.0,
                    d.getAttackCooldown() > 0
            ));
        }
        return data;
    }

    public ArrayList<FieldSnapshot> snapshotField() {
        ArrayList<FieldSnapshot> data = new ArrayList<>();
        for (Field f : fields) {
            data.add(new FieldSnapshot(
                    f.getX(),
                    f.getY(),
                    FieldStatus.valueOf(f.getState().name()),
                    f.getHasTree(),
                    f.getBurnTicks(),
                    f.getShieldTicks() > 0
            ));
        }
        return data;
    }

    public ShopSnapshot snapshotShop() {
        if (this.shop == null) {
            return null;
        }
        return new ShopSnapshot(this.shop.getX(), this.shop.getY(), this.shop.getRadius(), this.shop.getAge());
    }

    private int actionDuration(EcoWarrior w) {
        if (w.isPlanting()) {
            return GameReducer.getPlantDurationTicks();
        }
        if (w.isShielding()) {
            return GameReducer.getShieldWorkTicks();
        }
        if (hoseBuffTicks > 0) {
            return GameReducer.getHoseExtinguishedTicks();
        }
        return GameReducer.getExtinguishedDurationTick();
    }

    public ArrayList<EcowarriorSnapshot> snapshotEcowarrior() {
        ArrayList<EcowarriorSnapshot> data = new ArrayList<>();
        for (EcoWarrior w : ecoWarriors) {
            GameObject target = w.getTarget();
            double hpRatio = w.getHp() / (double) EcoWarrior.MAX_HP;
            boolean hurt = w.getHitFlashTicks() > 0;
            boolean hidden = w.isResting();
            if (target != null) {
                data.add(new EcowarriorSnapshot(
                        w.getX(), w.getY(), w.getRadius(), w.getCooldown(), w.getExtinguishedTicks(),
                        true, target.getX(), actionDuration(w), hpRatio, hurt, hidden
                ));
            } else {
                data.add(new EcowarriorSnapshot(
                        w.getX(), w.getY(), w.getRadius(), w.getCooldown(), w.getExtinguishedTicks(),
                        false, HAS_NO_TARGET, actionDuration(w), hpRatio, hurt, hidden
                ));
            }
        }
        return data;
    }

    public ArrayList<OfferSnapshot> snapshotOffer() {
        ArrayList<OfferSnapshot> data = new ArrayList<>();
        for (ItemType t : shopOffer) {
            data.add(new OfferSnapshot(
                    t,
                    prices.get(t),
                    achievement >= prices.get(t) && !(t == ItemType.EXTRA_WARRIOR && ecoCap >= GameReducer.getMaxEcoCap())
            ));
        }
        return data;
    }

    public ArrayList<BulletSnapshot> snapshotBullet() {
        ArrayList<BulletSnapshot> data = new ArrayList<>();
        for (Bullet b : bullets) {
            data.add(new BulletSnapshot(b.getX(), b.getY(), b.getRadius()));
        }
        return data;
    }

    public ArrayList<TreeSnapshot> snapshotTree() {
        ArrayList<TreeSnapshot> data = new ArrayList<>();
        for (Tree t : trees) {
            data.add(new TreeSnapshot(t.getX(), t.getY(), t.getVariant(), t.getFieldIndex(), t.isSapling()));
        }
        return data;
    }

    /**
     * Checks whether developer mode was activated during this session.
     *
     * @return {@code true} if dev mode was used, {@code false} otherwise
     * Time Complexity: O(1). Space Complexity: O(1).
     */
    public boolean isDevModeUsed() {
        return devModeUsed;
    }

    /**
     * Marks this game session as having used developer mode so leaderboard saving is skipped.
     *
     * Time Complexity: O(1). Space Complexity: O(1).
     */
    public void markDevModeUsed() {
        this.devModeUsed = true;
    }

    /**
     * Checks whether simulation ticks are paused by developer mode.
     *
     * @return {@code true} if paused via dev panel, {@code false} otherwise
     * Time Complexity: O(1). Space Complexity: O(1).
     */
    public boolean isDevPaused() {
        return devPaused;
    }

    /**
     * Sets the developer pause state without modifying {@link GameStatus}.
     *
     * @param devPaused {@code true} to pause ticks, {@code false} to resume
     * Time Complexity: O(1). Space Complexity: O(1).
     */
    public void setDevPaused(boolean devPaused) {
        this.devPaused = devPaused;
    }
}