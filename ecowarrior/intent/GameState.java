package intent;

import model.*;

import java.util.*;

/**
 * Penyimpanan tunggal seluruh data runtime satu sesi permainan EcoWarrior.
 *
 * <p>Mencakup dimensi arena, daftar seluruh entitas aktif, skor dan inventori pemain,
 * timer spawn/toko/buff, status jeda dev mode, serta metode pembuat snapshot
 * agar lapisan tampilan tidak mengakses objek model secara langsung.
 */
public class GameState {
    private static final double AREA_WIDTH = 800;
    private static final double AREA_HEIGHT = 600;
    // Titik markas (bunker) destroyer di sudut kiri atas dan warrior di sudut kanan bawah.
    private static final double POS_X_DESTROYER = 30;
    private static final double POS_Y_DESTROYER = 30;
    private static final double POS_X_ECO = 770;
    private static final double POS_Y_ECO = 570;
    private static final double CELL_SIZE = 100;
    private static final int ROWS = (int) (AREA_HEIGHT / CELL_SIZE);
    private static final int COLS = (int) (AREA_WIDTH / CELL_SIZE);
    private static final int TREE_COUNT = ROWS * COLS;
    // Jarak acak maksimum dari titik tengah sel agar posisi pohon terlihat alami.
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

    /**
     * Menginisialisasi state permainan baru dengan grid lahan kosong, harga awal item toko,
     * jadwal kemunculan toko pertama, dan susunan pohon acak.
     *
     * <p>Kompleksitas Waktu: O(F log F), dengan F = {@code ROWS * COLS} (48 petak) karena pengurutan pohon.
     * Kompleksitas Memori: O(F) untuk daftar petak dan pohon awal.
     */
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
        // Kurangi SHOP_LIFETIME_TICKS agar durasi tampil toko tidak melampaui akhir jendela waktu spawn.
        this.nextShopTick = this.random.nextInt(GameReducer.getShopWindowTicks() - GameReducer.getShopLifetimeTicks());
        this.burntCount = 0;
        generateTree();
    }

    /**
     * Menghasilkan ulang seluruh pohon pada petak lahan dengan pergeseran acak (jitter)
     * dan varian sprite acak, lalu mengurutkannya berdasarkan koordinat Y untuk kedalaman gambar (depth sorting).
     *
     * <p>Kompleksitas Waktu: O(F log F), dengan F adalah jumlah petak lahan (48).
     * Kompleksitas Memori: O(F) untuk daftar indeks acak dan daftar pohon.
     */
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
        // Urutkan menurut sumbu Y supaya pohon di bawah otomatis menutupi bagian bawah pohon di atasnya.
        trees.sort(Comparator.comparingDouble(Tree::getY));
    }

    /**
     * Mengambil daftar peluru yang sedang melaju di arena.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return daftar objek {@link Bullet}
     */
    public ArrayList<Bullet> getBullets() {
        return bullets;
    }

    /**
     * Mengambil daftar destroyer yang sedang aktif di arena.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return daftar objek {@link Destroyer}
     */
    public ArrayList<Destroyer> getDestroyers() {
        return destroyers;
    }

    /**
     * Mengambil daftar unit EcoWarrior yang sedang aktif di arena.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return daftar objek {@link EcoWarrior}
     */
    public ArrayList<EcoWarrior> getEcoWarriors() {
        return ecoWarriors;
    }

    /**
     * Mengambil status siklus hidup permainan saat ini.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return status {@link GameStatus}
     */
    public GameStatus getStatus() {
        return status;
    }

    /**
     * Mengambil jumlah destroyer yang telah dikalahkan pada sesi ini.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah destroyer yang dikalahkan
     */
    public int getDestroyerDefeated() {
        return destroyerDefeated;
    }

    /**
     * Mengambil jumlah petak api yang telah dipadamkan warrior pada sesi ini.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah api yang dipadamkan
     */
    public int getFireExtinguished() {
        return fireExtinguished;
    }

    /**
     * Mengambil penghitung tick menuju kemunculan destroyer berikutnya.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return nilai penghitung spawn destroyer
     */
    public int getSpawnDestroyer() {
        return spawnDestroyer;
    }

    /**
     * Mengambil penghitung tick menuju kemunculan warrior berikutnya.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return nilai penghitung spawn warrior
     */
    public int getSpawnEco() {
        return spawnEco;
    }

    /**
     * Mengambil generator bilangan acak yang dipakai bersama oleh seluruh logika permainan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return instance {@link Random}
     */
    public Random getRandom() {
        return random;
    }

    /**
     * Mengambil nama pemain aktif pada sesi ini.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return nama pemain
     */
    public String getUsername() {
        return username;
    }

    /**
     * Mengambil daftar seluruh petak grid lahan hutan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return daftar objek {@link Field}
     */
    public ArrayList<Field> getFields() {
        return fields;
    }

    /**
     * Mengambil jumlah petak lahan yang saat ini berstatus hangus ({@link FieldState#BURNT}).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah petak hangus
     */
    public int getBurntCount() {
        return burntCount;
    }

    /**
     * Mengambil daftar seluruh entitas pohon di arena.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return daftar objek {@link Tree}
     */
    public ArrayList<Tree> getTrees() {
        return this.trees;
    }

    /**
     * Mengambil saldo achievement yang tersedia untuk dibelanjakan di toko.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return saldo achievement saat ini
     */
    public int getAchievement() {
        return this.achievement;
    }

    /**
     * Mengubah saldo achievement saat ini.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param achievement nilai saldo baru
     */
    public void setAchievement(int achievement) {
        this.achievement = achievement;
    }

    /**
     * Mengambil bonus achievement di luar rumus kill dan api padam.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return total bonus
     */
    public int getBonusEarned() {
        return this.bonusEarned;
    }

    /**
     * Mengubah bonus achievement di luar rumus kill dan api padam.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param bonusEarned total bonus baru
     */
    public void setBonusEarned(int bonusEarned) {
        this.bonusEarned = bonusEarned;
    }

    /**
     * Mengganti daftar peluru aktif.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param bullets daftar {@link Bullet} baru
     */
    public void setBullets(ArrayList<Bullet> bullets) {
        this.bullets = bullets;
    }

    /**
     * Mengubah jumlah destroyer yang dikalahkan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param destroyerDefeated nilai baru jumlah destroyer yang dikalahkan
     */
    public void setDestroyerDefeated(int destroyerDefeated) {
        this.destroyerDefeated = destroyerDefeated;
    }

    /**
     * Mengganti daftar destroyer aktif.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param destroyers daftar {@link Destroyer} baru
     */
    public void setDestroyers(ArrayList<Destroyer> destroyers) {
        this.destroyers = destroyers;
    }

    /**
     * Mengganti daftar unit EcoWarrior aktif.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param ecoWarriors daftar {@link EcoWarrior} baru
     */
    public void setEcoWarriors(ArrayList<EcoWarrior> ecoWarriors) {
        this.ecoWarriors = ecoWarriors;
    }

    /**
     * Mengubah jumlah api yang dipadamkan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param fireExtinguished nilai baru jumlah api yang dipadamkan
     */
    public void setFireExtinguished(int fireExtinguished) {
        this.fireExtinguished = fireExtinguished;
    }

    /**
     * Mengganti generator bilangan acak yang digunakan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param random instance {@link Random} baru
     */
    public void setRandom(Random random) {
        this.random = random;
    }

    /**
     * Mengambil alasan berakhirnya permainan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return alasan {@link GameOverReason}, atau {@code null} jika permainan belum berakhir
     */
    public GameOverReason getReason() {
        return this.reason;
    }

    /**
     * Mengubah alasan berakhirnya permainan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param reason alasan {@link GameOverReason}
     */
    public void setReason(GameOverReason reason) {
        this.reason = reason;
    }

    /**
     * Mengubah penghitung tick spawn destroyer.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param spawnDestroyer nilai penghitung baru
     */
    public void setSpawnDestroyer(int spawnDestroyer) {
        this.spawnDestroyer = spawnDestroyer;
    }

    /**
     * Mengubah penghitung tick spawn warrior.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param spawnEco nilai penghitung baru
     */
    public void setSpawnEco(int spawnEco) {
        this.spawnEco = spawnEco;
    }

    /**
     * Mengubah status siklus hidup permainan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param status status {@link GameStatus} baru
     */
    public void setStatus(GameStatus status) {
        this.status = status;
    }

    /**
     * Mengubah nama pemain aktif.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param username nama pemain baru
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Mengganti daftar seluruh petak grid lahan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param fields daftar {@link Field} baru
     */
    public void setFields(ArrayList<Field> fields) {
        this.fields = fields;
    }

    /**
     * Mengubah jumlah petak lahan yang hangus terbakar.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param burnCount jumlah petak hangus baru
     */
    public void setBurntCount(int burnCount) {
        this.burntCount = burnCount;
    }

    /**
     * Mengambil lebar arena permainan dalam piksel.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return lebar arena
     */
    public static double getAreaWidth() {
        return AREA_WIDTH;
    }

    /**
     * Mengambil tinggi arena permainan dalam piksel.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return tinggi arena
     */
    public static double getAreaHeight() {
        return AREA_HEIGHT;
    }

    /**
     * Mengambil koordinat X bunker (titik spawn) destroyer.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat X bunker destroyer
     */
    public static double getPosXDestroyer() {
        return POS_X_DESTROYER;
    }

    /**
     * Mengambil koordinat Y bunker (titik spawn) destroyer.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat Y bunker destroyer
     */
    public static double getPosYDestroyer() {
        return POS_Y_DESTROYER;
    }

    /**
     * Mengambil koordinat X bunker (titik spawn dan istirahat) EcoWarrior.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat X bunker warrior
     */
    public static double getPosXEco() {
        return POS_X_ECO;
    }

    /**
     * Mengambil koordinat Y bunker (titik spawn dan istirahat) EcoWarrior.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat Y bunker warrior
     */
    public static double getPosYEco() {
        return POS_Y_ECO;
    }

    /**
     * Mengambil ukuran sisi satu petak grid dalam piksel.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return ukuran sel grid
     */
    public static double getCellSize() {
        return CELL_SIZE;
    }

    /**
     * Mengambil jumlah baris pada grid lahan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah baris grid
     */
    public static int getRows() {
        return ROWS;
    }

    /**
     * Mengambil jumlah kolom pada grid lahan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah kolom grid
     */
    public static int getCols() {
        return COLS;
    }

    /**
     * Mengambil jumlah varian tampilan sprite pohon.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jumlah varian pohon
     */
    public static int getTreeVariantCount() {
        return TREE_VARIANT_COUNT;
    }

    /**
     * Mengambil jumlah bibit yang dimiliki pemain.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return stok bibit
     */
    public int getSeedStock() {
        return seedStock;
    }

    /**
     * Mengubah jumlah bibit yang dimiliki pemain.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param seedStock stok bibit baru
     */
    public void setSeedStock(int seedStock) {
        this.seedStock = seedStock;
    }

    /**
     * Mengambil batas maksimum unit EcoWarrior yang boleh aktif bersamaan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return kapasitas warrior
     */
    public int getEcoCap() {
        return ecoCap;
    }

    /**
     * Mengubah batas maksimum unit EcoWarrior.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param ecoCap kapasitas warrior baru
     */
    public void setEcoCap(int ecoCap) {
        this.ecoCap = ecoCap;
    }

    /**
     * Mengambil sisa durasi efek buff selang (pemadaman cepat) dalam tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return sisa tick buff selang
     */
    public int getHoseBuffTicks() {
        return hoseBuffTicks;
    }

    /**
     * Mengubah sisa durasi efek buff selang dalam tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param hoseBuffTicks sisa tick buff selang baru
     */
    public void setHoseBuffTicks(int hoseBuffTicks) {
        this.hoseBuffTicks = hoseBuffTicks;
    }

    /**
     * Mengambil sisa durasi efek buff sepatu (kecepatan gerak) dalam tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return sisa tick buff kecepatan
     */
    public int getSpeedBuffTicks() {
        return speedBuffTicks;
    }

    /**
     * Mengubah sisa durasi efek buff sepatu dalam tick.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param speedBuffTicks sisa tick buff kecepatan baru
     */
    public void setSpeedBuffTicks(int speedBuffTicks) {
        this.speedBuffTicks = speedBuffTicks;
    }

    /**
     * Mengambil peta harga dinamis terkini untuk seluruh item toko.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@link EnumMap} berisi harga tiap {@link ItemType}
     */
    public EnumMap<ItemType, Integer> getPrices() {
        return prices;
    }

    /**
     * Mengambil daftar item yang sedang ditawarkan saat toko dibuka.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return daftar {@link ItemType} tawaran toko
     */
    public ArrayList<ItemType> getShopOffer() {
        return shopOffer;
    }

    /**
     * Mengambil entitas toko yang sedang tampil di peta.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return objek {@link Shop}, atau {@code null} jika sedang tidak ada toko aktif
     */
    public Shop getShop() {
        return this.shop;
    }

    /**
     * Mengambil progres tick di dalam jendela waktu kemunculan toko saat ini.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return nilai tick jendela toko berjalan
     */
    public int getShopWindowTicks() {
        return shopWindowTicks;
    }

    /**
     * Mengubah progres tick jendela waktu toko.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param shopWindowTicks nilai tick baru
     */
    public void setShopWindowTicks(int shopWindowTicks) {
        this.shopWindowTicks = shopWindowTicks;
    }

    /**
     * Mengambil jadwal tick kemunculan toko berikutnya dalam jendela aktif.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return tick target kemunculan toko
     */
    public int getNextShopTick() {
        return this.nextShopTick;
    }

    /**
     * Mengubah jadwal tick kemunculan toko berikutnya.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param nextShopTick tick target baru
     */
    public void setNextShopTick(int nextShopTick) {
        this.nextShopTick = nextShopTick;
    }

    /**
     * Mengambil total akumulasi achievement kotor sebelum dikurangi belanja toko
     * (digunakan untuk peningkatan kesulitan).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return total poin achievement yang pernah diperoleh
     */
    public int getTotalEarned() {
        return this.totalEarned;
    }

    /**
     * Mengambil total poin achievement yang sudah dibelanjakan di toko.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return total poin yang dibelanjakan
     */
    public int getSpent() {
        return this.spent;
    }

    /**
     * Mengubah total akumulasi achievement kotor.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param totalEarned nilai total perolehan baru
     */
    public void setTotalEarned(int totalEarned) {
        this.totalEarned = totalEarned;
    }

    /**
     * Mengubah total poin achievement yang sudah dibelanjakan.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param spent nilai total belanja baru
     */
    public void setSpent(int spent) {
        this.spent = spent;
    }

    /**
     * Menempatkan atau menghapus entitas toko aktif di arena.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param shop instance {@link Shop} baru, atau {@code null} untuk menghilangkan toko
     */
    public void setShop(Shop shop) {
        this.shop = shop;
    }

    /**
     * Mengambil jumlah pelindung yang dimiliki pemain.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return stok pelindung
     */
    public int getShieldStock() {
        return shieldStock;
    }

    /**
     * Mengubah jumlah pelindung yang dimiliki pemain.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param shieldStock stok pelindung baru
     */
    public void setShieldStock(int shieldStock) {
        this.shieldStock = shieldStock;
    }

    /**
     * Membuat daftar snapshot seluruh destroyer aktif untuk dirender secara aman oleh UI.
     *
     * <p>Kompleksitas Waktu: O(D), dengan D adalah jumlah destroyer aktif.
     * Kompleksitas Memori: O(D).
     *
     * @return daftar {@link DestroyerSnapshot}
     */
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
                    // Hanya destroyer tipe 2 yang memiliki bilah HP bertingkat; tipe 1 selalu bernilai rasio 1.0.
                    d.getTier() == Destroyer.TIER_TWO ? d.getHp() / (double) Destroyer.TIER_TWO_MAX_HP : 1.0,
                    d.getAttackCooldown() > 0
            ));
        }
        return data;
    }

    /**
     * Membuat daftar snapshot seluruh petak grid lahan hutan untuk lapisan tampilan.
     *
     * <p>Kompleksitas Waktu: O(F), dengan F adalah jumlah petak lahan.
     * Kompleksitas Memori: O(F).
     *
     * @return daftar {@link FieldSnapshot}
     */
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

    /**
     * Membuat snapshot toko aktif jika sedang muncul di arena.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return objek {@link ShopSnapshot}, atau {@code null} jika tidak ada toko aktif
     */
    public ShopSnapshot snapshotShop() {
        if (this.shop == null) {
            return null;
        }
        return new ShopSnapshot(this.shop.getX(), this.shop.getY(), this.shop.getRadius(), this.shop.getAge());
    }

    // Menentukan total durasi aksi aktif warrior supaya bilah progres di UI sesuai dengan jenis tugasnya.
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

    /**
     * Membuat daftar snapshot seluruh unit EcoWarrior aktif untuk kebutuhan rendering UI.
     *
     * <p>Kompleksitas Waktu: O(W), dengan W adalah jumlah warrior aktif.
     * Kompleksitas Memori: O(W).
     *
     * @return daftar {@link EcowarriorSnapshot}
     */
    /**
     * Membuat daftar snapshot seluruh unit EcoWarrior aktif untuk kebutuhan rendering UI.
     *
     * <p>Kompleksitas Waktu: O(W), dengan W adalah jumlah warrior aktif.
     * Kompleksitas Memori: O(W).
     *
     * @return daftar {@link EcowarriorSnapshot}
     */
    public ArrayList<EcowarriorSnapshot> snapshotEcowarrior() {
        ArrayList<EcowarriorSnapshot> data = new ArrayList<>();
        for (EcoWarrior w : ecoWarriors) {
            GameObject target = w.getTarget();
            double hpRatio = w.getHp() / (double) EcoWarrior.MAX_HP;
            boolean hurt = w.getHitFlashTicks() > 0;
            boolean hidden = w.isResting();
            // Hanya aktif saat target berupa Field yang sedang dipadamkan (bukan menanam/pelindung).
            boolean extinguishing = target instanceof Field
                    && !w.isPlanting()
                    && !w.isShielding()
                    && w.getExtinguishedTicks() > 0;
            if (target != null) {
                data.add(new EcowarriorSnapshot(
                        w.getX(), w.getY(), w.getRadius(), w.getCooldown(), w.getExtinguishedTicks(),
                        true, target.getX(), actionDuration(w), hpRatio, hurt, hidden, extinguishing
                ));
            } else {
                data.add(new EcowarriorSnapshot(
                        w.getX(), w.getY(), w.getRadius(), w.getCooldown(), w.getExtinguishedTicks(),
                        false, HAS_NO_TARGET, actionDuration(w), hpRatio, hurt, hidden, false
                ));
            }
        }
        return data;
    }

    /**
     * Membuat daftar snapshot tawaran item di toko lengkap dengan status apakah item dapat dibeli.
     *
     * <p>Kompleksitas Waktu: O(O), dengan O adalah jumlah tawaran di toko (umumnya 3).
     * Kompleksitas Memori: O(O).
     *
     * @return daftar {@link OfferSnapshot}
     */
    public ArrayList<OfferSnapshot> snapshotOffer() {
        ArrayList<OfferSnapshot> data = new ArrayList<>();
        for (ItemType t : shopOffer) {
            data.add(new OfferSnapshot(
                    t,
                    prices.get(t),
                    // Item Warrior Plus otomatis dinonaktifkan jika batas maksimum warrior sudah tercapai.
                    achievement >= prices.get(t) && !(t == ItemType.EXTRA_WARRIOR && ecoCap >= GameReducer.getMaxEcoCap())
            ));
        }
        return data;
    }

    /**
     * Membuat daftar snapshot seluruh proyektil peluru yang sedang aktif.
     *
     * <p>Kompleksitas Waktu: O(B), dengan B adalah jumlah peluru aktif.
     * Kompleksitas Memori: O(B).
     *
     * @return daftar {@link BulletSnapshot}
     */
    public ArrayList<BulletSnapshot> snapshotBullet() {
        ArrayList<BulletSnapshot> data = new ArrayList<>();
        for (Bullet b : bullets) {
            data.add(new BulletSnapshot(b.getX(), b.getY(), b.getRadius()));
        }
        return data;
    }

    /**
     * Membuat daftar snapshot seluruh pohon dan bibit di arena untuk kebutuhan rendering UI.
     *
     * <p>Kompleksitas Waktu: O(T), dengan T adalah jumlah pohon.
     * Kompleksitas Memori: O(T).
     *
     * @return daftar {@link TreeSnapshot}
     */
    public ArrayList<TreeSnapshot> snapshotTree() {
        ArrayList<TreeSnapshot> data = new ArrayList<>();
        for (Tree t : trees) {
            data.add(new TreeSnapshot(t.getX(), t.getY(), t.getVariant(), t.getFieldIndex(), t.isSapling()));
        }
        return data;
    }

    /**
     * Memeriksa apakah mode pengembang (dev mode) pernah diaktifkan selama sesi ini.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika dev mode pernah dipakai, {@code false} jika tidak
     */
    public boolean isDevModeUsed() {
        return devModeUsed;
    }

    /**
     * Menandai sesi permainan sebagai telah menggunakan mode pengembang agar penyimpanan
     * skor ke leaderboard dilewati saat permainan berakhir.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     */
    public void markDevModeUsed() {
        this.devModeUsed = true;
    }

    /**
     * Memeriksa apakah eksekusi tick simulasi sedang dijeda melalui panel pengembang.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return {@code true} jika dijeda oleh panel dev, {@code false} jika berjalan normal
     */
    public boolean isDevPaused() {
        return devPaused;
    }

    /**
     * Mengatur status jeda mode pengembang tanpa mengubah nilai {@link GameStatus}
     * (agar jendela toko tidak terbuka secara tidak sengaja).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param devPaused {@code true} untuk menjeda tick simulasi, {@code false} untuk melanjutkan
     */
    public void setDevPaused(boolean devPaused) {
        this.devPaused = devPaused;
    }
}
