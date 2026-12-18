package intent;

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

    // Data item disimpan di enum agar satu item = satu tempat edit.
    ItemType(String label, int basePrice, String iconPath){
        this.label = label;
        this.basePrice = basePrice;
        this.iconPath = iconPath;
    }

    /**
     * Mengambil nama item untuk ditampilkan di toko.
     * @return label item
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public String getLabel(){
        return this.label;
    }

    /**
     * Mengambil harga awal item saat game baru dimulai.
     * @return harga awal dalam achievement
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public int getBasePrice(){
        return this.basePrice;
    }

    /**
     * Mengambil lokasi file ikon item.
     * @return path ikon relatif terhadap folder ecowarrior
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public String getIconPath(){
        return this.iconPath;
    }
}