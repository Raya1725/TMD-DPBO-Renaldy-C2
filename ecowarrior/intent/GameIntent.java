package intent;

public class GameIntent {
    private GameIntentType type;
    private double x;
    private double y;
    private ItemType item;
    private int value;
    private boolean flag;

    public GameIntent(GameIntentType type) {
        this.type = type;
    }

    public GameIntent(GameIntentType type, ItemType item) {
        this.type = type;
        this.item = item;
    }

    public GameIntent(GameIntentType type, int value) {
        this.type = type;
        this.value = value;
    }

    public GameIntent(GameIntentType type, boolean flag) {
        this.type = type;
        this.flag = flag;
    }

    public GameIntent(GameIntentType type, double x, double y) {
        this.type = type;
        this.x = x;
        this.y = y;
    }

    public GameIntent(GameIntentType type, double x, double y, ItemType item) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.item = item;
    }

    /**
     * Returns the horizontal coordinate payload.
     *
     * @return x coordinate
     * Time Complexity: O(1). Space Complexity: O(1).
     */
    public double getX() {
        return x;
    }

    /**
     * Returns the vertical coordinate payload.
     *
     * @return y coordinate
     * Time Complexity: O(1). Space Complexity: O(1).
     */
    public double getY() {
        return y;
    }

    /**
     * Returns the intent type.
     *
     * @return intent type
     * Time Complexity: O(1). Space Complexity: O(1).
     */
    public GameIntentType getType() {
        return type;
    }

    public void setType(GameIntentType type) {
        this.type = type;
    }

    public void setX(double x) {
        this.x = x;
    }

    public void setY(double y) {
        this.y = y;
    }

    /**
     * Returns the item payload.
     *
     * @return item type, or {@code null} if not applicable
     * Time Complexity: O(1). Space Complexity: O(1).
     */
    public ItemType getItem() {
        return item;
    }

    public void setItem(ItemType item) {
        this.item = item;
    }

    /**
     * Returns the integer payload used by dev commands (e.g., score or unit delta).
     *
     * @return integer payload
     * Time Complexity: O(1). Space Complexity: O(1).
     */
    public int getValue() {
        return value;
    }

    /**
     * Returns the boolean payload used by dev commands (e.g., promote all or burn state).
     *
     * @return boolean flag
     * Time Complexity: O(1). Space Complexity: O(1).
     */
    public boolean isFlag() {
        return flag;
    }
}