package intent;

import java.util.ArrayList;

public class OfferSnapshot {
    private ItemType type;
    private int price;
    private boolean affordable;

    public OfferSnapshot(ItemType type, int price, boolean affordable){
        this.type = type;
        this.price = price;
        this.affordable = affordable;
    }

    public ItemType getType() {
        return type;
    }

    public int getPrice() {
        return price;
    }

    public boolean isAffordable() {
        return affordable;
    }
}
