package intent;

public class GameIntent {
    private GameIntentType type;
    private double x;
    private double y;

    public GameIntent(GameIntentType type){
        this.type = type;
    }
    public GameIntent(GameIntentType type, double x, double y){
        this.type = type;
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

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
}
