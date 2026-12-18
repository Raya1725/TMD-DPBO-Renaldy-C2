package intent;

/**
 * Daftar seluruh jenis aksi (intent) yang dapat diproses oleh {@code GameReducer}.
 *
 * <p>Terbagi menjadi dua kelompok: aksi permainan reguler yang dipicu oleh loop atau interaksi pemain,
 * serta perintah khusus mode pengembang (berawalan {@code DEV_}) untuk keperluan pengujian.
 */
public enum GameIntentType {
    // --- Aksi permainan reguler ---
    MOUSE_CLICK,
    TICK,
    STOP_GAME,
    CLOSE_SHOP,
    BUY_ITEM,

    // --- Perintah panel mode pengembang (dev mode) ---
    DEV_MARK_USED,
    DEV_ADD_ACHIEVEMENT,
    DEV_FREE_ITEM,
    DEV_SPAWN_SHOP,
    DEV_ADD_SEED,
    DEV_ADD_SHIELD,
    DEV_ACTIVATE_BUFFS,
    DEV_FORCE_TIER_TWO,
    DEV_ADJUST_DESTROYER,
    DEV_ADJUST_WARRIOR,
    DEV_KILL_ALL_DESTROYERS,
    DEV_SET_ALL_FIELDS_BURN,
    DEV_FREEZE_DESTROYERS,
    DEV_TOGGLE_PAUSE,
    DEV_FORCE_GAME_OVER
}
