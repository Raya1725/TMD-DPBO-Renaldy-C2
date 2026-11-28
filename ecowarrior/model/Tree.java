package model;

public class Tree extends GameObject{
    private final int fieldIndex;
    private final int variant;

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

}

