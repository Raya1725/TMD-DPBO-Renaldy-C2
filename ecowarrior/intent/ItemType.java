package intent;

/**
 * Katalog seluruh item yang dapat dibeli di toko permainan beserta nama tampilan,
 * harga awal, dan lokasi berkas ikonnya.
 */
public enum ItemType {
    SEED("Bibit", 30, "assets/item/item_seed.png"),
    EXTRA_WARRIOR("Warrior Plus", 40, "assets/item/item_extra_warrior.png"),
    SPEED_SHOES("Sepatu", 25, "assets/item/item_speed_shoes.png"),
    HOSE("Selang", 25, "assets/item/item_hose.png"),
    RAIN("Hujan", 50, "assets/item/item_rain.png"),
    SHIELD("Pelindung", 30, "assets/item/item_shield.png"),
    FREEZE("Pembeku", 40, "assets/item/item_freeze.png");

    private final String label;
    private final int basePrice;
    private final String iconPath;

    // Seluruh metadata item disatukan di enum agar penambahan/perubahan item cukup di satu tempat.
    ItemType(String label, int basePrice, String iconPath) {
        this.label = label;
        this.basePrice = basePrice;
        this.iconPath = iconPath;
    }

    /**
     * Mengambil nama item untuk ditampilkan di toko.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return label item
     */
    public String getLabel() {
        return this.label;
    }

    /**
     * Mengambil harga awal item saat game baru dimulai.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return harga awal dalam poin achievement
     */
    public int getBasePrice() {
        return this.basePrice;
    }

    /**
     * Mengambil lokasi berkas ikon item.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return path ikon relatif terhadap folder proyek {@code ecowarrior}
     */
    public String getIconPath() {
        return this.iconPath;
    }
}
