package intent;

/**
 * Objek pesan (intent) yang membungkus satu jenis aksi ({@link GameIntentType})
 * beserta muatan data opsional seperti koordinat klik, item toko, nilai bilangan bulat, atau flag boolean.
 *
 * <p>Seluruh interaksi pemain, tick simulasi, dan perintah dev dikirim ke reducer melalui kelas ini.
 */
public class GameIntent {
    private GameIntentType type;
    private double x;
    private double y;
    private ItemType item;
    private int value;
    private boolean flag;

    /**
     * Membuat intent tanpa muatan data tambahan (misalnya {@code TICK}, {@code STOP_GAME}, atau {@code CLOSE_SHOP}).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param type jenis intent yang dikirim
     */
    public GameIntent(GameIntentType type) {
        this.type = type;
    }

    /**
     * Membuat intent dengan muatan tipe item (misalnya saat membeli atau menggunakan item gratis).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param type jenis intent yang dikirim
     * @param item tipe item terkait
     */
    public GameIntent(GameIntentType type, ItemType item) {
        this.type = type;
        this.item = item;
    }

    /**
     * Membuat intent dengan muatan bilangan bulat (misalnya tambahan poin atau selisih jumlah unit pada dev mode).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param type  jenis intent yang dikirim
     * @param value muatan nilai bilangan bulat
     */
    public GameIntent(GameIntentType type, int value) {
        this.type = type;
        this.value = value;
    }

    /**
     * Membuat intent dengan muatan flag boolean (misalnya sakelar status bakar massal pada dev mode).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param type jenis intent yang dikirim
     * @param flag muatan nilai boolean
     */
    public GameIntent(GameIntentType type, boolean flag) {
        this.type = type;
        this.flag = flag;
    }

    /**
     * Membuat intent dengan muatan koordinat 2D (umumnya untuk aksi {@code MOUSE_CLICK}).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param type jenis intent yang dikirim
     * @param x    koordinat X di kanvas permainan
     * @param y    koordinat Y di kanvas permainan
     */
    public GameIntent(GameIntentType type, double x, double y) {
        this.type = type;
        this.x = x;
        this.y = y;
    }

    /**
     * Membuat intent dengan muatan koordinat 2D sekaligus tipe item.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param type jenis intent yang dikirim
     * @param x    koordinat X di kanvas permainan
     * @param y    koordinat Y di kanvas permainan
     * @param item tipe item terkait
     */
    public GameIntent(GameIntentType type, double x, double y, ItemType item) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.item = item;
    }

    /**
     * Mengambil muatan koordinat horizontal.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat X
     */
    public double getX() {
        return x;
    }

    /**
     * Mengambil muatan koordinat vertikal.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return koordinat Y
     */
    public double getY() {
        return y;
    }

    /**
     * Mengambil jenis intent.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return jenis {@link GameIntentType}
     */
    public GameIntentType getType() {
        return type;
    }

    /**
     * Mengubah jenis intent.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param type jenis {@link GameIntentType} baru
     */
    public void setType(GameIntentType type) {
        this.type = type;
    }

    /**
     * Mengubah muatan koordinat horizontal.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param x koordinat X baru
     */
    public void setX(double x) {
        this.x = x;
    }

    /**
     * Mengubah muatan koordinat vertikal.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param y koordinat Y baru
     */
    public void setY(double y) {
        this.y = y;
    }

    /**
     * Mengambil muatan tipe item.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return tipe {@link ItemType}, atau {@code null} jika intent tidak membawa item
     */
    public ItemType getItem() {
        return item;
    }

    /**
     * Mengubah muatan tipe item.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @param item tipe {@link ItemType} baru
     */
    public void setItem(ItemType item) {
        this.item = item;
    }

    /**
     * Mengambil muatan bilangan bulat yang dipakai perintah dev (misalnya skor atau selisih jumlah unit).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return muatan nilai bilangan bulat
     */
    public int getValue() {
        return value;
    }

    /**
     * Mengambil muatan boolean yang dipakai perintah dev (misalnya status promosi atau pembakaran).
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return muatan nilai boolean
     */
    public boolean isFlag() {
        return flag;
    }
}
