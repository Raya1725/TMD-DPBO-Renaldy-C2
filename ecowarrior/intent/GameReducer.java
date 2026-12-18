package intent;

import model.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

/**
 * Pusat logika simulasi permainan EcoWarrior yang menerima {@link GameIntent}
 * dan menerapkannya ke {@link GameState}.
 *
 * <p>Mengatur siklus tick permainan, pergerakan dan AI destroyer (tipe 1 dan 2),
 * aksi EcoWarrior (tembak, padamkan api, tanam bibit, pasang pelindung, buka toko),
 * sistem ekonomi toko, kenaikan tingkat kesulitan, serta perintah mode pengembang (dev).
 */
public class GameReducer {
    // --- Konstanta pergerakan, tempur, dan ukuran entitas ---
    private static final int INTERVAL_SPAWN = 120;
    private static final int MAX_SPAWN = 4;
    private static final double ECO_SPEED = 4;
    private static final double DESTROYER_SPEED = 3;
    private static final double BULLET_SPEED = 10;
    private static final int COOLDOWN_TICKS = 10;
    private static final double HIT_RADIUS = 4;
    private static final double DESTROYER_RADIUS = 15;
    private static final double ECO_RADIUS = 15;
    private static final double BULLET_RADIUS = 4;
    private static final double MOVE_MARGIN = 20;

    // --- Konstanta api dan penyebaran kebakaran pada grid 4 arah ---
    private static final int BURN_DURATION_TICKS = 420;
    private static final int BURN_COOLDOWN_TICKS = 180;
    private static final int SPREAD_TICKS = 300;
    private static final int[] NEIGHBOR_ROW = {-1, 1, 0, 0};
    private static final int[] NEIGHBOR_COL = {0, 0, -1, 1};
    private static final int IGNITE_DURATION_TICK = 120;
    private static final int EXTINGUISHED_DURATION_TICK = 90;
    private static final int SPAWN_PROTECTION_TICKS = 120;

    // --- Konstanta toko, harga dinamis, dan item ---
    private static final int SHOP_WINDOW_TICKS = 3600;
    private static final int SHOP_LIFETIME_TICKS = 900;
    private static final int SHOP_RADIUS = 24;
    private static final double SEED_CHANCE = 0.7;
    private static final int OFFER_SIZE = 3;
    private static final int PRICE_STEP = 10;
    private static final int TICKS_PER_SECOND = 60;
    private static final int BUFF_DURATION_TICKS = 30 * TICKS_PER_SECOND;
    private static final double SPEED_SHOES_MULTIPLIER = 1.5;
    private static final int HOSE_EXTINGUISHED_TICKS = 45;
    private static final int MAX_ECO_CAP = 8;
    private static final int PLANT_DURATION_TICKS = 45;
    private static final int SAPLING_GROW_TICKS = 10 * TICKS_PER_SECOND;
    private static final int SHIELD_WORK_TICKS = 45;
    private static final int SHIELD_DURATION_TICKS = 20 * TICKS_PER_SECOND;
    private static final int FREEZE_DURATION_TICKS = 8 * TICKS_PER_SECOND;
    private static final int FREEZE_DURATION_TIER_TWO_TICKS = 5 * TICKS_PER_SECOND;

    // --- Konstanta eskalasi kesulitan, destroyer tipe 2, dan serangan balik ---
    private static final int[] DESTROYER_CAP_THRESHOLDS = {50, 100, 200, 300, 400, 500};
    private static final int TIER_TWO_START_SCORE = 600;
    private static final int TIER_TWO_STEP_SCORE = 100;
    private static final int CONVERT_HIDE_TICKS = 3 * TICKS_PER_SECOND;
    private static final int WARRIOR_REST_TICKS = 10 * TICKS_PER_SECOND;
    private static final int TIER_TWO_BURNS_BEFORE_ATTACK = 3;
    private static final double TIER_TWO_ATTACK_RANGE = 30;
    private static final int TIER_TWO_ATTACK_INTERVAL_TICKS = 30;
    private static final int TIER_TWO_MAX_ATTACK_TICKS = 10 * TICKS_PER_SECOND;
    private static final int TIER_TWO_KILL_BONUS = 3;
    private static final int HIT_FLASH_TICKS = 20;
    // Pisahkan jarak interaksi dekat (api, bibit, pelindung, toko) dari jarak tembak proyektil.
    private static final double INTERACT_RANGE = 15;
    private static final double SHOOT_RANGE = 150;

    /**
     * Menerapkan satu {@link GameIntent} ke {@link GameState} yang sedang aktif.
     *
     * <p>Kompleksitas Waktu: O(D + W + F + T + B) pada aksi {@code TICK},
     * serta O(1) hingga O(D + F) pada perintah dev.
     * Kompleksitas Memori: O(1) memori tambahan di luar alokasi sementara pada pemilihan acak.
     *
     * @param currentState state permainan aktif yang akan diubah
     * @param intent       aksi yang akan diproses
     * @return {@link GameState} yang telah diperbarui
     */
    public GameState reduce(GameState currentState, GameIntent intent) {
        if (currentState == null || intent == null || intent.getType() == null) {
            return currentState;
        }
        if (currentState.getStatus() == GameStatus.GAME_OVER) {
            return currentState;
        }
        if (isDevIntent(intent.getType())) {
            handleDevIntent(currentState, intent);
            return currentState;
        }
        if (intent.getType() == GameIntentType.STOP_GAME) {
            currentState.setReason(GameOverReason.STOPPED);
            currentState.setStatus(GameStatus.GAME_OVER);
            return currentState;
        }
        if (currentState.getStatus() == GameStatus.PAUSED) {
            handlePaused(currentState, intent);
            return currentState;
        }
        // Pisahkan pause dev dari GameStatus.PAUSED agar checkShopOpen() tidak membuka ShopDialog.
        if (currentState.isDevPaused()) {
            return currentState;
        }
        if (intent.getType() == GameIntentType.MOUSE_CLICK) {
            handleClick(currentState, intent);
        } else if (intent.getType() == GameIntentType.TICK) {
            tick(currentState);
        }
        return currentState;
    }

    // Urutan satu langkah simulasi: perbarui timer/buff, entitas musuh, lahan, toko, warrior, peluru, lalu bersihkan objek mati.
    private void tick(GameState currentState) {
        updateBuffs(currentState);
        spawnUnit(currentState);
        moveDestroyers(currentState);
        updateConversions(currentState);
        updateField(currentState);
        growSaplings(currentState);
        checkGameOver(currentState);
        updateShop(currentState);
        updateWarriors(currentState);
        moveBullets(currentState);
        sweepDeadObjects(currentState);
    }

    private void progressIgnite(GameState currentState, Destroyer destroyer, Tree tree) {
        destroyer.setIgniteTicks(destroyer.getIgniteTicks() + 1);
        if (destroyer.getIgniteTicks() >= IGNITE_DURATION_TICK) {
            burnTree(currentState, destroyer, tree);
        }
    }

    // Mencari target berdasarkan prioritas klik, memastikan belum diincar warrior lain, lalu menugaskan warrior terdekat yang menganggur.
    private void handleClick(GameState currentState, GameIntent intent) {
        GameObject candidate = findCandidate(currentState, intent.getX(), intent.getY());
        if (candidate == null) {
            return;
        }
        if (isAlreadyTargeted(currentState, candidate)) {
            return;
        }
        EcoWarrior w = findNearestFreeWarrior(currentState, candidate);
        if (w != null) {
            w.setPlanting(isPlantTarget(candidate));
            w.setShielding(isShieldTarget(candidate));
            w.setTarget(candidate);
        }
    }

    private boolean isDevIntent(GameIntentType type) {
        return type.name().startsWith("DEV_");
    }

    // Dev intents tetap diproses saat pause agar panel dev selalu responsif ketika demo.
    private void handleDevIntent(GameState currentState, GameIntent intent) {
        currentState.markDevModeUsed();
        switch (intent.getType()) {
            case DEV_MARK_USED -> { }
            case DEV_ADD_ACHIEVEMENT -> devAddAchievement(currentState, intent.getValue());
            case DEV_FREE_ITEM -> devGrantFreeItem(currentState, intent.getItem());
            case DEV_SPAWN_SHOP -> spawnShop(currentState);
            case DEV_ADD_SEED -> currentState.setSeedStock(Math.max(0, currentState.getSeedStock() + intent.getValue()));
            case DEV_ADD_SHIELD -> currentState.setShieldStock(Math.max(0, currentState.getShieldStock() + intent.getValue()));
            case DEV_ACTIVATE_BUFFS -> devActivateBuffs(currentState);
            case DEV_FORCE_TIER_TWO -> devForceTierTwo(currentState, intent.isFlag());
            case DEV_ADJUST_DESTROYER -> devAdjustDestroyers(currentState, intent.getValue());
            case DEV_ADJUST_WARRIOR -> devAdjustWarriors(currentState, intent.getValue());
            case DEV_KILL_ALL_DESTROYERS -> devKillAllDestroyers(currentState);
            case DEV_SET_ALL_FIELDS_BURN -> devSetAllFieldsBurn(currentState, intent.isFlag());
            case DEV_FREEZE_DESTROYERS -> devFreezeAllDestroyers(currentState);
            case DEV_TOGGLE_PAUSE -> devTogglePause(currentState);
            case DEV_FORCE_GAME_OVER -> devForceGameOver(currentState);
            default -> { }
        }
    }

    private void devAddAchievement(GameState currentState, int amount) {
        if (amount <= 0) {
            return;
        }
        currentState.setBonusEarned(currentState.getBonusEarned() + amount);
        countAchievement(currentState);
    }

    private void devGrantFreeItem(GameState currentState, ItemType item) {
        if (item == null) {
            return;
        }
        if (item == ItemType.EXTRA_WARRIOR && currentState.getEcoCap() >= MAX_ECO_CAP) {
            return;
        }
        applyItem(currentState, item);
    }

    private void devActivateBuffs(GameState currentState) {
        currentState.setSpeedBuffTicks(currentState.getSpeedBuffTicks() + BUFF_DURATION_TICKS);
        currentState.setHoseBuffTicks(currentState.getHoseBuffTicks() + BUFF_DURATION_TICKS);
    }

    private void devForceTierTwo(GameState currentState, boolean promoteAll) {
        List<Destroyer> destroyers = currentState.getDestroyers();
        boolean done = false;
        for (int i = 0; i < destroyers.size() && !done; i++) {
            Destroyer destroyer = destroyers.get(i);
            if (destroyer.getTier() == Destroyer.TIER_ONE) {
                finishConversion(destroyer);
                done = !promoteAll;
            }
        }
    }

    private void devAdjustDestroyers(GameState currentState, int delta) {
        if (delta > 0) {
            for (int i = 0; i < delta; i++) {
                Destroyer d = new Destroyer(
                        GameState.getPosXDestroyer(),
                        GameState.getPosYDestroyer(),
                        DESTROYER_RADIUS,
                        DESTROYER_SPEED
                );
                d.setFireDropCounter(BURN_COOLDOWN_TICKS);
                currentState.getDestroyers().add(d);
            }
            return;
        }
        int toRemove = Math.min(-delta, currentState.getDestroyers().size());
        for (int i = 0; i < toRemove; i++) {
            Destroyer removed = currentState.getDestroyers().remove(currentState.getDestroyers().size() - 1);
            // Tandai mati agar warrior dan peluru yang mengincarnya segera membatalkan target.
            removed.setAlive(false);
        }
    }

    private void devAdjustWarriors(GameState currentState, int delta) {
        if (delta > 0) {
            for (int i = 0; i < delta; i++) {
                currentState.getEcoWarriors().add(
                        new EcoWarrior(GameState.getPosXEco(), GameState.getPosYEco(), ECO_RADIUS, ECO_SPEED)
                );
            }
            currentState.setEcoCap(Math.max(currentState.getEcoCap(), currentState.getEcoWarriors().size()));
            return;
        }
        int toRemove = Math.min(-delta, currentState.getEcoWarriors().size());
        for (int i = 0; i < toRemove; i++) {
            EcoWarrior removed = currentState.getEcoWarriors().remove(currentState.getEcoWarriors().size() - 1);
            clearAttackTargetFor(currentState, removed);
        }
        // Sesuaikan ecoCap agar spawnUnit tidak langsung memunculkan ulang warrior yang baru dihapus.
        currentState.setEcoCap(currentState.getEcoWarriors().size());
    }

    private void clearAttackTargetFor(GameState currentState, EcoWarrior removed) {
        for (Destroyer destroyer : currentState.getDestroyers()) {
            if (destroyer.getAttackTarget() == removed) {
                endAttack(destroyer);
            }
        }
    }

    private void devKillAllDestroyers(GameState currentState) {
        for (Destroyer destroyer : currentState.getDestroyers()) {
            destroyer.setAlive(false);
        }
        sweepDeadObjects(currentState);
    }

    private void devSetAllFieldsBurn(GameState currentState, boolean burn) {
        if (!burn) {
            extinguishAllFires(currentState);
            return;
        }
        for (Field field : currentState.getFields()) {
            if (field.getState() == FieldState.HEALTHY) {
                field.setShieldTicks(0);
                field.setState(FieldState.BURNING);
                field.setBurnTicks(0);
            }
        }
    }

    private void devFreezeAllDestroyers(GameState currentState) {
        for (Destroyer destroyer : currentState.getDestroyers()) {
            int duration = destroyer.getTier() == Destroyer.TIER_TWO
                    ? FREEZE_DURATION_TIER_TWO_TICKS
                    : FREEZE_DURATION_TICKS;
            destroyer.setFrozenTicks(duration);
        }
    }

    private void devTogglePause(GameState currentState) {
        currentState.setDevPaused(!currentState.isDevPaused());
    }

    private void devForceGameOver(GameState currentState) {
        currentState.setReason(GameOverReason.FOREST_BURNT);
        currentState.setStatus(GameStatus.GAME_OVER);
    }

    private double warriorSpeed(GameState currentState, EcoWarrior w) {
        if (currentState.getSpeedBuffTicks() > 0) {
            return w.getSpeed() * SPEED_SHOES_MULTIPLIER;
        }
        return w.getSpeed();
    }

    // Memunculkan warrior atau destroyer baru secara berkala selama jumlah aktif masih di bawah batas maksimumnya.
    private void spawnUnit(GameState currentState) {
        if (currentState.getEcoWarriors().size() < currentState.getEcoCap()) {
            currentState.setSpawnEco(currentState.getSpawnEco() + 1);
            if (currentState.getSpawnEco() == INTERVAL_SPAWN) {
                currentState.getEcoWarriors().add(new EcoWarrior(GameState.getPosXEco(), GameState.getPosYEco(), ECO_RADIUS, ECO_SPEED));
                currentState.setSpawnEco(0);
            }
        }
        if (currentState.getDestroyers().size() < destroyerCap(currentState)) {
            currentState.setSpawnDestroyer(currentState.getSpawnDestroyer() + 1);
            if (currentState.getSpawnDestroyer() == INTERVAL_SPAWN) {
                Destroyer newDestroyer = new Destroyer(GameState.getPosXDestroyer(), GameState.getPosYDestroyer(), DESTROYER_RADIUS, DESTROYER_SPEED);
                // Isi langsung fireDropCounter agar destroyer baru tidak perlu menunggu cooldown untuk membakar pohon pertamanya.
                newDestroyer.setFireDropCounter(BURN_COOLDOWN_TICKS);
                currentState.getDestroyers().add(newDestroyer);
                currentState.setSpawnDestroyer(0);
            }
        }
    }

    private void updateBuffs(GameState currentState) {
        currentState.setSpeedBuffTicks(Math.max(0, currentState.getSpeedBuffTicks() - 1));
        currentState.setHoseBuffTicks(Math.max(0, currentState.getHoseBuffTicks() - 1));
    }

    // Mengatur perilaku tiap destroyer: membeku, konversi tipe 2, mengejar warrior, berburu pohon, atau berjalan acak.
    private void moveDestroyers(GameState currentState) {
        for (Destroyer destroyer : currentState.getDestroyers()) {
            if (destroyer.getFrozenTicks() > 0) {
                destroyer.setFrozenTicks(destroyer.getFrozenTicks() - 1);
            } else if (destroyer.isConverting()) {
                advanceConversion(destroyer);
            }
            destroyer.setAge(destroyer.getAge() + 1);
            destroyer.setFireDropCounter(destroyer.getFireDropCounter() + 1);
            if (destroyer.getAttackTarget() != null) {
                chaseWarrior(currentState, destroyer);
            } else if (destroyer.getFireDropCounter() >= BURN_COOLDOWN_TICKS) {
                huntTree(currentState, destroyer);
            } else {
                wander(currentState, destroyer);
            }
        }
    }

    private boolean isTreeBurnable(GameState currentState, Tree tree) {
        Field field = currentState.getFields().get(tree.getFieldIndex());
        return field.getState() == FieldState.HEALTHY && field.getShieldTicks() == 0;
    }

    private Tree pickTree(GameState currentState) {
        List<Tree> candidates = new ArrayList<>();
        for (Tree t : currentState.getTrees()) {
            if (isTreeBurnable(currentState, t)) {
                candidates.add(t);
            }
        }
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(currentState.getRandom().nextInt(candidates.size()));
    }

    private void handlePaused(GameState currentState, GameIntent intent) {
        if (intent.getType() == GameIntentType.CLOSE_SHOP) {
            currentState.setShop(null);
            currentState.setStatus(GameStatus.PLAYING);
        } else if (intent.getType() == GameIntentType.STOP_GAME) {
            currentState.setReason(GameOverReason.STOPPED);
            currentState.setStatus(GameStatus.GAME_OVER);
        } else if (intent.getType() == GameIntentType.BUY_ITEM) {
            buyItem(currentState, intent.getItem());
        }
    }

    private GameObject findShopAt(GameState currentState, double x, double y) {
        if (currentState.getShop() != null && currentState.getShop().distanceTo(x, y) <= currentState.getShop().getRadius()) {
            return currentState.getShop();
        }
        return null;
    }

    private void huntTree(GameState currentState, Destroyer destroyer) {
        if (destroyer.getTargetTree() == null || !isTreeBurnable(currentState, destroyer.getTargetTree())) {
            destroyer.setIgniteTicks(0);
            destroyer.setTargetTree(pickTree(currentState));
            if (destroyer.getTargetTree() == null) {
                wander(currentState, destroyer);
                return;
            }
        }
        Tree tree = destroyer.getTargetTree();
        destroyer.setDesX(tree.getX());
        destroyer.setDesY(tree.getY());
        destroyer.moveToward(tree.getX(), tree.getY(), destroyer.getSpeed());
        if (destroyer.distanceTo(tree.getX(), tree.getY()) == 0) {
            progressIgnite(currentState, destroyer, tree);
        }
    }

    // Memvalidasi ketersediaan tawaran, saldo achievement, dan batas warrior sebelum menaikkan harga item sebesar PRICE_STEP.
    private void buyItem(GameState currentState, ItemType item) {
        if (!currentState.getShopOffer().contains(item)) {
            return;
        }
        int price = currentState.getPrices().get(item);
        if (currentState.getAchievement() < price) {
            return;
        }
        if (item == ItemType.EXTRA_WARRIOR && currentState.getEcoCap() >= MAX_ECO_CAP) {
            return;
        }
        currentState.setSpent(currentState.getSpent() + price);
        currentState.getPrices().put(item, price + PRICE_STEP);
        countAchievement(currentState);
        applyItem(currentState, item);
    }

    private void applyItem(GameState currentState, ItemType item) {
        switch (item) {
            case SPEED_SHOES -> currentState.setSpeedBuffTicks(currentState.getSpeedBuffTicks() + BUFF_DURATION_TICKS);
            case HOSE -> currentState.setHoseBuffTicks(currentState.getHoseBuffTicks() + BUFF_DURATION_TICKS);
            case EXTRA_WARRIOR -> {
                currentState.setEcoCap(currentState.getEcoCap() + 1);
                currentState.getEcoWarriors().add(new EcoWarrior(GameState.getPosXEco(), GameState.getPosYEco(), ECO_RADIUS, ECO_SPEED));
            }
            case SEED -> currentState.setSeedStock(currentState.getSeedStock() + 1);
            case RAIN -> extinguishAllFires(currentState);
            case SHIELD -> currentState.setShieldStock(currentState.getShieldStock() + 1);
            case FREEZE -> freezeDestroyers(currentState);
            default -> { }
        }
    }

    private void burnTree(GameState currentState, Destroyer destroyer, Tree tree) {
        Field f = currentState.getFields().get(tree.getFieldIndex());
        if (f.getState() == FieldState.HEALTHY) {
            f.setState(FieldState.BURNING);
            f.setBurnTicks(0);
        }
        destroyer.setFireDropCounter(0);
        destroyer.setIgniteTicks(0);
        destroyer.setTargetTree(null);
        countBurn(currentState, destroyer);
    }

    private void wander(GameState currentState, Destroyer d) {
        if (d.distanceTo(d.getDesX(), d.getDesY()) == 0) {
            d.setDesX(MOVE_MARGIN + currentState.getRandom().nextDouble() * (GameState.getAreaWidth() - 2 * MOVE_MARGIN));
            d.setDesY(MOVE_MARGIN + currentState.getRandom().nextDouble() * (GameState.getAreaHeight() - 2 * MOVE_MARGIN));
        }
        d.moveToward(d.getDesX(), d.getDesY(), d.getSpeed());
    }

    // Mengurangi sisa pelindung, menaikkan timer kebakaran, menyebarkan api ke tetangga, dan menghanguskan petak saat waktu habis.
    private void updateField(GameState currentState) {
        for (int i = 0; i < currentState.getFields().size(); i++) {
            Field field = currentState.getFields().get(i);
            if (field.getShieldTicks() > 0) {
                field.setShieldTicks(field.getShieldTicks() - 1);
            }
            if (field.getState() == FieldState.BURNING) {
                field.setBurnTicks(field.getBurnTicks() + 1);
                if (field.getBurnTicks() == SPREAD_TICKS) {
                    spreadFire(currentState, i);
                }
                if (field.getBurnTicks() >= BURN_DURATION_TICKS) {
                    field.setState(FieldState.BURNT);
                    currentState.setBurntCount(currentState.getBurntCount() + 1);
                }
            }
        }
        if (currentState.getBurntCount() >= currentState.getFields().size()) {
            currentState.setStatus(GameStatus.GAME_OVER);
        }
    }

    // Menetapkan alasan FOREST_BURNT saat seluruh petak lahan telah hangus.
    private void checkGameOver(GameState currentState) {
        if (currentState.getBurntCount() >= currentState.getFields().size()) {
            currentState.setReason(GameOverReason.FOREST_BURNT);
            currentState.setStatus(GameStatus.GAME_OVER);
        }
    }

    // Memisahkan totalEarned (untuk tangga kesulitan) dari achievement (saldo belanja toko setelah dikurangi spent).
    private void countAchievement(GameState currentState) {
        currentState.setTotalEarned(
                Tachievement.hitungAchievement(currentState.getDestroyerDefeated(), currentState.getFireExtinguished())
                        + currentState.getBonusEarned()
        );
        currentState.setAchievement(currentState.getTotalEarned() - currentState.getSpent());
    }

    // Menyebarkan api ke 4 petak tetangga ortogonal (atas, bawah, kiri, kanan) yang sehat dan tidak berpelindung.
    private void spreadFire(GameState currentState, int index) {
        int rows = GameState.getRows();
        int cols = GameState.getCols();
        int row = index / GameState.getCols();
        int col = index % GameState.getCols();
        for (int i = 0; i < NEIGHBOR_ROW.length; i++) {
            int r = row + NEIGHBOR_ROW[i];
            int c = col + NEIGHBOR_COL[i];
            if (r >= 0 && r < rows && c >= 0 && c < cols) {
                Field neighbor = currentState.getFields().get(r * cols + c);
                if (neighbor.getState() == FieldState.HEALTHY && neighbor.getShieldTicks() == 0) {
                    neighbor.setState(FieldState.BURNING);
                    neighbor.setBurnTicks(0);
                }
            }
        }
    }

    // Mengundi OFFER_SIZE item acak dengan peluang SEED_CHANCE agar Bibit selalu tersedia saat hutan mulai hangus.
    private ArrayList<ItemType> rollOffer(GameState currentState) {
        ArrayList<ItemType> pool = new ArrayList<>();
        ArrayList<ItemType> offer = new ArrayList<>();
        for (ItemType t : ItemType.values()) {
            if (t != ItemType.SEED) {
                pool.add(t);
            }
        }
        Collections.shuffle(pool, currentState.getRandom());
        int count = OFFER_SIZE;
        if (currentState.getRandom().nextDouble() < SEED_CHANCE) {
            offer.add(ItemType.SEED);
            count -= 1;
        }
        for (int i = 0; i < count; i++) {
            offer.add(pool.get(i));
        }
        return offer;
    }

    private boolean isTargetValid(GameObject t) {
        if (t instanceof Field) {
            return ((Field) t).getState() == FieldState.BURNING;
        }
        return t.isAlive();
    }

    private void updateWarriors(GameState currentState) {
        for (EcoWarrior w : currentState.getEcoWarriors()) {
            updateWarrior(w, currentState);
        }
    }

    private int extinguishedDuration(GameState currentState) {
        if (currentState.getHoseBuffTicks() > 0) {
            return HOSE_EXTINGUISHED_TICKS;
        }
        return EXTINGUISHED_DURATION_TICK;
    }

    private void updateWarrior(EcoWarrior w, GameState currentState) {
        if (w.getHitFlashTicks() > 0) {
            w.setHitFlashTicks(w.getHitFlashTicks() - 1);
        }
        if (w.isRetreating()) {
            advanceRetreat(currentState, w);
            return;
        }
        if (w.getCooldown() > 0) {
            w.setCooldown(w.getCooldown() - 1);
        }
        if (w.getTarget() == null) {
            return;
        }
        GameObject t = w.getTarget();
        if (!isWarriorTargetValid(w, t)) {
            clearTarget(w);
            return;
        }
        if (w.distanceTo(t.getX(), t.getY()) > actionRange(t)) {
            w.moveToward(t.getX(), t.getY(), warriorSpeed(currentState, w));
            return;
        }
        if (t instanceof Field) {
            if (w.isPlanting()) {
                progressPlant(currentState, w, (Field) t);
            } else if (w.isShielding()) {
                progressShield(currentState, w, (Field) t);
            } else {
                progressExtinguished(currentState, w, (Field) t);
            }
            return;
        }
        if (t instanceof Shop) {
            openShop(currentState, w);
            return;
        }
        shootAt(currentState, w, t);
    }

    // Menerapkan dampak keberhasilan aksi warrior: memadamkan api, mengurangi HP tipe 2, atau mengalahkan destroyer.
    private void applyHit(GameState currentState, GameObject target) {
        if (target instanceof Field) {
            Field f = (Field) target;
            f.setState(FieldState.HEALTHY);
            f.setBurnTicks(0);
            currentState.setFireExtinguished(currentState.getFireExtinguished() + 1);
            countAchievement(currentState);
        } else {
            if (isTierTwo(target)) {
                Destroyer tierTwo = (Destroyer) target;
                tierTwo.setHp(tierTwo.getHp() - 1);
                if (tierTwo.getHp() > 0) {
                    return;
                }
                currentState.setBonusEarned(currentState.getBonusEarned() + TIER_TWO_KILL_BONUS);
            }
            target.setAlive(false);
            currentState.setDestroyerDefeated(currentState.getDestroyerDefeated() + 1);
            countAchievement(currentState);
        }
    }

    private void moveBullets(GameState currentState) {
        for (Bullet b : currentState.getBullets()) {
            if (!isTargetValid(b.getTarget())) {
                b.setAlive(false);
            } else {
                GameObject t = b.getTarget();
                b.moveToward(t.getX(), t.getY(), b.getSpeed());
                if (b.distanceTo(t.getX(), t.getY()) <= HIT_RADIUS) {
                    b.setAlive(false);
                    applyHit(currentState, t);
                }
            }
        }
    }

    private void openShop(GameState currentState, EcoWarrior w) {
        currentState.getShopOffer().clear();
        currentState.getShopOffer().addAll(rollOffer(currentState));
        currentState.setStatus(GameStatus.PAUSED);
        clearTarget(w);
    }

    private void clearTarget(EcoWarrior warrior) {
        warrior.setTarget(null);
        warrior.setExtinguishedTicks(0);
        warrior.setPlanting(false);
        warrior.setShielding(false);
    }

    // Destroyer yang sedang tersembunyi di bunker atau masih dalam spawn protection tidak dapat diklik pemain.
    private GameObject findDestroyerAt(GameState currentState, double x, double y) {
        for (Destroyer destroyer : currentState.getDestroyers()) {
            if (destroyer.isAlive()
                    && !destroyer.isHidden()
                    && destroyer.distanceTo(x, y) <= destroyer.getRadius()
                    && destroyer.getAge() >= SPAWN_PROTECTION_TICKS) {
                return destroyer;
            }
        }
        return null;
    }

    private GameObject findBurningFieldAt(GameState currentState, double x, double y) {
        if (x < 0 || x >= GameState.getAreaWidth() || y < 0 || y >= GameState.getAreaHeight()) {
            return null;
        }
        int col = (int) (x / GameState.getCellSize());
        int row = (int) (y / GameState.getCellSize());
        Field f = currentState.getFields().get(row * GameState.getCols() + col);
        if (f.getState() == FieldState.BURNING) {
            return f;
        }
        return null;
    }

    // Prioritas klik: Destroyer -> Toko -> Lahan Terbakar -> Lahan Hangus (jika punya bibit) -> Lahan Sehat (jika punya pelindung).
    private GameObject findCandidate(GameState currentState, double x, double y) {
        GameObject destroyer = findDestroyerAt(currentState, x, y);
        GameObject shop = findShopAt(currentState, x, y);
        if (destroyer != null) {
            return destroyer;
        }
        if (shop != null) {
            return shop;
        }
        GameObject burning = findBurningFieldAt(currentState, x, y);
        if (burning != null) {
            return burning;
        }
        GameObject burnt = findBurntFieldAt(currentState, x, y);
        if (burnt != null) {
            return burnt;
        }
        return findHealthyFieldAt(currentState, x, y);
    }

    private boolean isAlreadyTargeted(GameState currentState, GameObject candidate) {
        for (EcoWarrior w : currentState.getEcoWarriors()) {
            if (w.getTarget() == candidate) {
                return true;
            }
        }
        return false;
    }

    private EcoWarrior findNearestFreeWarrior(GameState currentState, GameObject candidate) {
        EcoWarrior nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (EcoWarrior w : currentState.getEcoWarriors()) {
            double distance = w.distanceTo(candidate.getX(), candidate.getY());
            if (w.getTarget() == null && !w.isRetreating() && distance < nearestDistance) {
                nearest = w;
                nearestDistance = distance;
            }
        }
        return nearest;
    }

    private void sweepDeadObjects(GameState currentState) {
        currentState.getDestroyers().removeIf(d -> !d.isAlive());
        currentState.getBullets().removeIf(b -> !b.isAlive());
    }

    private void shootAt(GameState currentState, EcoWarrior warrior, GameObject target) {
        if (warrior.getCooldown() == 0) {
            currentState.getBullets().add(new Bullet(warrior.getX(), warrior.getY(), BULLET_RADIUS, BULLET_SPEED, target));
            warrior.setCooldown(COOLDOWN_TICKS);
        }
    }

    private void progressExtinguished(GameState currentState, EcoWarrior warrior, Field field) {
        warrior.setExtinguishedTicks(warrior.getExtinguishedTicks() + 1);
        if (warrior.getExtinguishedTicks() >= extinguishedDuration(currentState)) {
            applyHit(currentState, field);
            clearTarget(warrior);
        }
    }

    private void updateShop(GameState currentState) {
        if (currentState.getShop() == null && currentState.getShopWindowTicks() == currentState.getNextShopTick()) {
            spawnShop(currentState);
        } else if (currentState.getShop() != null) {
            currentState.getShop().setAge(currentState.getShop().getAge() + 1);
            if (currentState.getShop().getAge() >= SHOP_LIFETIME_TICKS) {
                currentState.getShop().setAlive(false);
                currentState.setShop(null);
            }
        }
        currentState.setShopWindowTicks(currentState.getShopWindowTicks() + 1);
        if (currentState.getShopWindowTicks() >= SHOP_WINDOW_TICKS) {
            currentState.setShopWindowTicks(0);
            currentState.setNextShopTick(rollShopTick(currentState));
        }
    }

    private void spawnShop(GameState currentState) {
        ArrayList<Field> fields = currentState.getFields();
        int index = currentState.getRandom().nextInt(fields.size());
        Field field = fields.get(index);
        Shop shop = new Shop(field.getX(), field.getY(), SHOP_RADIUS, index);
        currentState.setShop(shop);
    }

    private int rollShopTick(GameState currentState) {
        return currentState.getRandom().nextInt(SHOP_WINDOW_TICKS - SHOP_LIFETIME_TICKS);
    }

    // Validitas Field bergantung pada tugas: api harus BURNING, bibit harus BURNT, pelindung harus HEALTHY tanpa shield.
    // isTargetValid dibiarkan terpisah karena juga dipakai untuk validasi target peluru.
    private boolean isWarriorTargetValid(EcoWarrior w, GameObject t) {
        if (t instanceof Field && w.isPlanting()) {
            return ((Field) t).getState() == FieldState.BURNT;
        }
        if (t instanceof Field && w.isShielding()) {
            Field field = (Field) t;
            return field.getState() == FieldState.HEALTHY && field.getShieldTicks() == 0;
        }
        return isTargetValid(t);
    }

    private boolean isPlantTarget(GameObject candidate) {
        return candidate instanceof Field && ((Field) candidate).getState() == FieldState.BURNT;
    }

    // Piksel diubah ke Field lewat pembagian ukuran sel. Kompleksitas: O(1).
    private Field fieldAt(GameState currentState, double x, double y) {
        int col = (int) (x / GameState.getCellSize());
        int row = (int) (y / GameState.getCellSize());
        return currentState.getFields().get(row * GameState.getCols() + col);
    }

    private GameObject findBurntFieldAt(GameState currentState, double x, double y) {
        if (!hasFreeSeed(currentState)) {
            return null;
        }
        Field field = fieldAt(currentState, x, y);
        if (field.getState() == FieldState.BURNT) {
            return field;
        }
        return null;
    }

    // Bibit dianggap bebas hanya jika stok melebihi jumlah warrior yang sedang menanam,
    // sebab stok baru berkurang saat tanam selesai. Kompleksitas: O(W), W = jumlah warrior.
    private boolean hasFreeSeed(GameState currentState) {
        int planting = 0;
        for (EcoWarrior w : currentState.getEcoWarriors()) {
            if (w.isPlanting()) {
                planting++;
            }
        }
        return currentState.getSeedStock() > planting;
    }

    // Counter extinguishedTicks dipakai ulang sebagai progress tanam supaya bar warrior
    // tidak perlu dibuat dua kali.
    private void progressPlant(GameState currentState, EcoWarrior warrior, Field field) {
        warrior.setExtinguishedTicks(warrior.getExtinguishedTicks() + 1);
        if (warrior.getExtinguishedTicks() >= PLANT_DURATION_TICKS) {
            plantSapling(currentState, field);
            clearTarget(warrior);
        }
    }

    // burntCount dikurangi agar destroyer bisa membakar field ini lagi dan syarat game over
    // tetap konsisten.
    private void plantSapling(GameState currentState, Field field) {
        field.setState(FieldState.HEALTHY);
        field.setBurnTicks(0);
        currentState.setBurntCount(currentState.getBurntCount() - 1);
        currentState.setSeedStock(currentState.getSeedStock() - 1);
        Tree tree = findTreeOnField(currentState, field);
        tree.setSapling(true);
        tree.setGrowTicks(0);
    }

    // Kompleksitas: waktu O(T), T = jumlah pohon (48).
    private Tree findTreeOnField(GameState currentState, Field field) {
        for (Tree tree : currentState.getTrees()) {
            if (currentState.getFields().get(tree.getFieldIndex()) == field) {
                return tree;
            }
        }
        return null;
    }

    // Bibit hanya tumbuh saat field sehat, dan pertumbuhan berhenti (tidak di-reset) saat terbakar.
    // Kompleksitas: O(T) per tick.
    private void growSaplings(GameState currentState) {
        for (Tree tree : currentState.getTrees()) {
            if (tree.isSapling() && currentState.getFields().get(tree.getFieldIndex()).getState() == FieldState.HEALTHY) {
                tree.setGrowTicks(tree.getGrowTicks() + 1);
                if (tree.getGrowTicks() >= SAPLING_GROW_TICKS) {
                    tree.setSapling(false);
                }
            }
        }
    }

    // Setiap ambang skor yang terlewati menambah satu slot destroyer. totalEarned dipakai (bukan saldo)
    // agar belanja tidak menurunkan tingkat kesulitan. Kompleksitas: waktu O(K), K = jumlah ambang (6).
    private int destroyerCap(GameState currentState) {
        int cap = MAX_SPAWN;
        for (int threshold : DESTROYER_CAP_THRESHOLDS) {
            if (currentState.getTotalEarned() >= threshold) {
                cap++;
            }
        }
        return cap;
    }

    // Target tipe 2 naik 1 per langkah skor dan tidak melebihi batas destroyer.
    // Kompleksitas: waktu O(K), memori O(1).
    private int tierTwoTarget(GameState currentState) {
        int score = currentState.getTotalEarned();
        if (score < TIER_TWO_START_SCORE) {
            return 0;
        }
        int steps = (score - TIER_TWO_START_SCORE) / TIER_TWO_STEP_SCORE + 1;
        return Math.min(steps, destroyerCap(currentState));
    }

    // Destroyer yang sedang konversi ikut dihitung agar satu ambang tidak memicu dua konversi.
    // Kompleksitas: waktu O(D), D = jumlah destroyer.
    private void updateConversions(GameState currentState) {
        int promoted = 0;
        for (Destroyer destroyer : currentState.getDestroyers()) {
            if (destroyer.getTier() == Destroyer.TIER_TWO || destroyer.isConverting()) {
                promoted++;
            }
        }
        if (promoted < tierTwoTarget(currentState)) {
            startConversion(currentState);
        }
    }

    // Hanya destroyer yang sedang tidak membakar dan tidak beku yang boleh pulang ke bunker,
    // supaya progress ignite dan efek beku tidak terputus di tengah jalan.
    private boolean isConvertible(Destroyer destroyer) {
        return destroyer.getTier() == Destroyer.TIER_ONE && !destroyer.isConverting()
                && destroyer.getIgniteTicks() == 0 && destroyer.getFrozenTicks() == 0;
    }

    private void startConversion(GameState currentState) {
        for (Destroyer destroyer : currentState.getDestroyers()) {
            if (isConvertible(destroyer)) {
                destroyer.setConverting(true);
                return;
            }
        }
    }

    // Tahap 1: berjalan ke bunker. Tahap 2: bersembunyi CONVERT_HIDE_TICKS lalu keluar sebagai tipe 2.
    private void advanceConversion(Destroyer destroyer) {
        double bunkerX = GameState.getPosXDestroyer();
        double bunkerY = GameState.getPosYDestroyer();
        if (destroyer.getHiddenTicks() == 0 && destroyer.distanceTo(bunkerX, bunkerY) > 0) {
            destroyer.moveToward(bunkerX, bunkerY, destroyer.getSpeed());
            return;
        }
        destroyer.setHiddenTicks(destroyer.getHiddenTicks() + 1);
        if (destroyer.getHiddenTicks() >= CONVERT_HIDE_TICKS) {
            finishConversion(destroyer);
        }
    }

    // Umur direset ke 0 agar destroyer tipe 2 mendapat spawn protection seperti destroyer baru,
    // dan tujuan jalan diset ke posisi sekarang agar ia memilih tujuan acak yang baru.
    private void finishConversion(Destroyer destroyer) {
        destroyer.setTier(Destroyer.TIER_TWO);
        destroyer.setHp(Destroyer.TIER_TWO_MAX_HP);
        destroyer.setBurnCount(0);
        destroyer.setConverting(false);
        destroyer.setHiddenTicks(0);
        destroyer.setAge(0);
        destroyer.setIgniteTicks(0);
        destroyer.setTargetTree(null);
        destroyer.setFireDropCounter(BURN_COOLDOWN_TICKS);
        destroyer.setDesX(destroyer.getX());
        destroyer.setDesY(destroyer.getY());
    }

    /**
     * Mengambil durasi penyulutan api oleh destroyer pada satu pohon.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return durasi penyulutan dalam tick
     */
    public static int getIgniteDurationTick() {
        return IGNITE_DURATION_TICK;
    }

    /**
     * Mengambil durasi normal pemadaman satu petak api oleh warrior.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return durasi pemadaman dalam tick
     */
    public static int getExtinguishedDurationTick() {
        return EXTINGUISHED_DURATION_TICK;
    }

    /**
     * Mengambil total durasi terbakar satu petak sebelum menjadi hangus.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return durasi pembakaran dalam tick
     */
    public static int getBurnDurationTicks() {
        return BURN_DURATION_TICKS;
    }

    /**
     * Mengambil lama masa kebal klik (spawn protection) bagi destroyer baru.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return durasi perlindungan dalam tick
     */
    public static int getSpawnProtectionTicks() {
        return SPAWN_PROTECTION_TICKS;
    }

    /**
     * Mengambil lama waktu toko tampil di peta sebelum otomatis menghilang.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return durasi tampil toko dalam tick
     */
    public static int getShopLifetimeTicks() {
        return SHOP_LIFETIME_TICKS;
    }

    /**
     * Mengambil panjang siklus jendela waktu kemunculan toko.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return durasi jendela toko dalam tick
     */
    public static int getShopWindowTicks() {
        return SHOP_WINDOW_TICKS;
    }

    /**
     * Mengambil batas awal maksimum kemunculan unit (sebelum eskalasi kesulitan atau item Warrior Plus).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah maksimum awal unit
     */
    public static int getMaxSpawn() {
        return MAX_SPAWN;
    }

    /**
     * Mengambil batas mutlak kapasitas unit EcoWarrior setelah ditambah item Warrior Plus.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return batas maksimum EcoWarrior
     */
    public static int getMaxEcoCap() {
        return MAX_ECO_CAP;
    }

    /**
     * Mengambil asumsi jumlah tick simulasi per detik untuk konversi tampilan waktu.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah tick per detik ({@value #TICKS_PER_SECOND})
     */
    public static int getTicksPerSecond() {
        return TICKS_PER_SECOND;
    }

    /**
     * Mengambil durasi pemadaman api yang dipercepat saat buff selang aktif.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return durasi pemadaman buff selang dalam tick
     */
    public static int getHoseExtinguishedTicks() {
        return HOSE_EXTINGUISHED_TICKS;
    }

    /**
     * Mengambil lama warrior menanam satu bibit.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return durasi tanam dalam tick
     */
    public static int getPlantDurationTicks() {
        return PLANT_DURATION_TICKS;
    }

    private boolean isShieldTarget(GameObject candidate) {
        return candidate instanceof Field && ((Field) candidate).getState() == FieldState.HEALTHY;
    }

    // Predicate dipakai agar penghitungan warrior per tugas tidak ditulis ulang untuk setiap jenis tugas.
    // Kompleksitas: waktu O(W), W = jumlah warrior.
    private int countWarriors(GameState currentState, Predicate<EcoWarrior> condition) {
        int count = 0;
        for (EcoWarrior w : currentState.getEcoWarriors()) {
            if (condition.test(w)) {
                count++;
            }
        }
        return count;
    }

    // Stok baru berkurang saat pasang selesai, jadi warrior yang sedang berjalan ikut dihitung
    // agar stok 1 tidak bisa dipakai dua warrior sekaligus.
    private boolean hasFreeShield(GameState currentState) {
        return currentState.getShieldStock() > countWarriors(currentState, EcoWarrior::isShielding);
    }

    private GameObject findHealthyFieldAt(GameState currentState, double x, double y) {
        if (!hasFreeShield(currentState)) {
            return null;
        }
        Field field = fieldAt(currentState, x, y);
        if (field.getState() == FieldState.HEALTHY && field.getShieldTicks() == 0) {
            return field;
        }
        return null;
    }

    // Counter extinguishedTicks dipakai ulang sebagai progress kerja, sama seperti menanam.
    private void progressShield(GameState currentState, EcoWarrior warrior, Field field) {
        warrior.setExtinguishedTicks(warrior.getExtinguishedTicks() + 1);
        if (warrior.getExtinguishedTicks() >= SHIELD_WORK_TICKS) {
            field.setShieldTicks(SHIELD_DURATION_TICKS);
            currentState.setShieldStock(currentState.getShieldStock() - 1);
            clearTarget(warrior);
        }
    }

    // applyHit tidak dipakai karena akan menambah angka Fire; hujan sengaja tanpa poin.
    // Kompleksitas: waktu O(F), F = jumlah field (48).
    private void extinguishAllFires(GameState currentState) {
        for (Field field : currentState.getFields()) {
            if (field.getState() == FieldState.BURNING) {
                field.setState(FieldState.HEALTHY);
                field.setBurnTicks(0);
            }
        }
    }

    // Daftar disalin lalu diacak supaya urutan asli destroyer tidak berubah; separuh (dibulatkan ke atas) dibekukan.
    // Kompleksitas: waktu O(D), D = jumlah destroyer.
    private void freezeDestroyers(GameState currentState) {
        ArrayList<Destroyer> candidates = new ArrayList<>(currentState.getDestroyers());
        Collections.shuffle(candidates, currentState.getRandom());
        int count = (candidates.size() + 1) / 2;
        for (int i = 0; i < count; i++) {
            Destroyer target = candidates.get(i);
            target.setFrozenTicks(target.getTier() == Destroyer.TIER_TWO ? FREEZE_DURATION_TIER_TWO_TICKS : FREEZE_DURATION_TICKS);
        }
    }

    /**
     * Mengambil lama warrior memasang satu pelindung.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return durasi kerja dalam tick
     */
    public static int getShieldWorkTicks() {
        return SHIELD_WORK_TICKS;
    }

    private boolean isTierTwo(GameObject target) {
        return target instanceof Destroyer && ((Destroyer) target).getTier() == Destroyer.TIER_TWO;
    }

    // Hanya tipe 2 yang menghitung pohon, karena hanya ia yang boleh menyerang warrior.
    // Kompleksitas: waktu O(W), W = jumlah warrior.
    private void countBurn(GameState currentState, Destroyer destroyer) {
        if (destroyer.getTier() != Destroyer.TIER_TWO) {
            return;
        }
        destroyer.setBurnCount(destroyer.getBurnCount() + 1);
        if (destroyer.getBurnCount() >= TIER_TWO_BURNS_BEFORE_ATTACK) {
            startAttack(currentState, destroyer);
        }
    }

    // Jika tidak ada warrior yang bisa diserang, hitungan dibiarkan agar dicoba lagi pada pohon berikutnya.
    // Kompleksitas: waktu O(W), memori O(1).
    private void startAttack(GameState currentState, Destroyer destroyer) {
        EcoWarrior victim = nearestAttackableWarrior(currentState, destroyer);
        if (victim == null) {
            return;
        }
        destroyer.setAttackTarget(victim);
        destroyer.setAttackTicks(0);
        destroyer.setAttackCooldown(0);
    }

    // Warrior yang sedang mundur kebal, jadi dilewati.
    // Kompleksitas: waktu O(W), memori O(1).
    private EcoWarrior nearestAttackableWarrior(GameState currentState, Destroyer destroyer) {
        EcoWarrior nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (EcoWarrior w : currentState.getEcoWarriors()) {
            double distance = destroyer.distanceTo(w.getX(), w.getY());
            if (!w.isRetreating() && distance < nearestDistance) {
                nearest = w;
                nearestDistance = distance;
            }
        }
        return nearest;
    }

    // Tujuan jalan diarahkan ke warrior tiap tick agar sprite menghadap warrior.
    // Kompleksitas: waktu O(1), memori O(1).
    private void chaseWarrior(GameState currentState, Destroyer destroyer) {
        EcoWarrior victim = destroyer.getAttackTarget();
        destroyer.setAttackTicks(destroyer.getAttackTicks() + 1);
        if (destroyer.getAttackCooldown() > 0) {
            destroyer.setAttackCooldown(destroyer.getAttackCooldown() - 1);
        }
        if (victim.isRetreating() || destroyer.getAttackTicks() >= TIER_TWO_MAX_ATTACK_TICKS) {
            endAttack(destroyer);
            return;
        }
        destroyer.setDesX(victim.getX());
        destroyer.setDesY(victim.getY());
        if (destroyer.distanceTo(victim.getX(), victim.getY()) > TIER_TWO_ATTACK_RANGE) {
            destroyer.moveToward(victim.getX(), victim.getY(), destroyer.getSpeed());
        } else if (destroyer.getAttackCooldown() == 0) {
            damageWarrior(victim, destroyer);
            destroyer.setAttackCooldown(TIER_TWO_ATTACK_INTERVAL_TICKS);
        }
    }

    // Hitungan pohon di-reset agar siklus 3 pohon dimulai lagi setelah serangan berakhir.
    private void endAttack(Destroyer destroyer) {
        destroyer.setAttackTarget(null);
        destroyer.setAttackTicks(0);
        destroyer.setAttackCooldown(0);
        destroyer.setBurnCount(0);
    }

    // Warrior yang sedang menjalankan klik pemain tidak dialihkan; hanya yang menganggur membalas.
    // Kompleksitas: waktu O(1), memori O(1).
    private void damageWarrior(EcoWarrior warrior, Destroyer attacker) {
        warrior.setHp(warrior.getHp() - 1);
        warrior.setHitFlashTicks(HIT_FLASH_TICKS);
        if (warrior.isRetreating()) {
            clearTarget(warrior);
            warrior.setRestTicks(0);
        } else if (warrior.getTarget() == null) {
            warrior.setTarget(attacker);
        }
    }

    // Istirahat baru dihitung setelah tiba di bunker. Kompleksitas: waktu O(1), memori O(1).
    private void advanceRetreat(GameState currentState, EcoWarrior warrior) {
        double bunkerX = GameState.getPosXEco();
        double bunkerY = GameState.getPosYEco();
        if (warrior.getRestTicks() == 0 && warrior.distanceTo(bunkerX, bunkerY) > 0) {
            warrior.moveToward(bunkerX, bunkerY, warriorSpeed(currentState, warrior));
            return;
        }
        warrior.setRestTicks(warrior.getRestTicks() + 1);
        if (warrior.getRestTicks() >= WARRIOR_REST_TICKS) {
            warrior.setHp(EcoWarrior.MAX_HP);
            warrior.setRestTicks(0);
        }
    }
    // Hanya target Destroyer yang memakai jarak tembak jauh; Field dan Shop tetap butuh jarak dekat.
// Kompleksitas: waktu O(1), memori O(1).
    private double actionRange(GameObject target) {
        if (target instanceof Destroyer) {
            return SHOOT_RANGE;
        }
        return INTERACT_RANGE;
    }
}
