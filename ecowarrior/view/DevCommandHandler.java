package view;

/**
 * Contract for handling developer mode actions dispatched from {@link DevPanel}.
 *
 * <p>Decouples the dev UI from {@code GameReducer} and {@code GamePanel} so
 * commands can be routed cleanly through the existing intent architecture.
 */
public interface DevCommandHandler {

    /**
     * Adds achievement points to the current game session.
     *
     * @param amount positive number of points to add
     */
    void onAddAchievement(int amount);

    /**
     * Grants a shop item for free by its identifier.
     *
     * @param itemName non-blank item identifier matching {@code ItemType}
     */
    void onGrantFreeItem(String itemName);

    /** Forces the in-game shop to appear immediately. */
    void onSpawnShopNow();

    /**
     * Adjusts seed stock by a given delta.
     *
     * @param delta positive or negative stock change
     */
    void onAddSeedStock(int delta);

    /**
     * Adjusts shield stock by a given delta.
     *
     * @param delta positive or negative stock change
     */
    void onAddShieldStock(int delta);

    /** Activates both Speed Shoes and Hose buffs simultaneously. */
    void onActivateShoesAndHoseBuffs();

    /**
     * Promotes destroyers to Type 2.
     *
     * @param promoteAll {@code true} to promote all active destroyers,
     *                   {@code false} to promote one destroyer per click
     */
    void onForceDestroyerTypeTwo(boolean promoteAll);

    /**
     * Adjusts the number of active destroyers.
     *
     * @param delta positive to spawn, negative to remove
     */
    void onAdjustDestroyerCount(int delta);

    /**
     * Adjusts the number of active warriors.
     *
     * @param delta positive to spawn, negative to remove
     */
    void onAdjustWarriorCount(int delta);

    /** Eliminates all currently active destroyers. */
    void onKillAllDestroyers();

    /**
     * Sets the burn state for every field on the map.
     *
     * @param burn {@code true} to ignite all fields, {@code false} to extinguish all
     */
    void onSetAllFieldsBurnState(boolean burn);

    /** Freezes all active destroyers. */
    void onFreezeDestroyers();

    /** Toggles the game pause state. */
    void onTogglePause();

    /** Forces the current game session into the Game Over state. */
    void onForceGameOver();
}