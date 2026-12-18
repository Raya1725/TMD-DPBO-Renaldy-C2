package model;

public class Tree extends GameObject{
    private final int fieldIndex;
    private final int variant;
    private boolean sapling;
    private int growTicks;

    public Tree(double x, double y, double radius, int fieldIndex, int variant){
        super(x, y, radius);
        this.fieldIndex = fieldIndex;
        this.variant = variant;
    }

    public int getFieldIndex(){
        return this.fieldIndex;
    }
    public int getVariant(){
        return this.variant;
    }
    /**
     * Menandai apakah pohon masih berupa bibit.
     * @return true jika masih bibit
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public boolean isSapling(){
        return this.sapling;
    }

    /**
     * Mengubah status bibit pohon.
     * @param sapling true jika pohon menjadi bibit
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public void setSapling(boolean sapling){
        this.sapling = sapling;
    }

    /**
     * Mengambil lama bibit sudah tumbuh dalam tick.
     * @return jumlah tick pertumbuhan
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public int getGrowTicks(){
        return this.growTicks;
    }

    /**
     * Mengubah lama bibit sudah tumbuh.
     * @param growTicks jumlah tick pertumbuhan
     * Kompleksitas: waktu O(1), memori O(1).
     */
    public void setGrowTicks(int growTicks){
        this.growTicks = growTicks;
    }

}

