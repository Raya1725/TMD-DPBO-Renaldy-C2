package model;

public class Shop extends GameObject{
    private final int fieldIndex;
    private int age;

    public Shop(double x, double y, double radius, int fieldIndex){
        super(x, y, radius);
        this.fieldIndex = fieldIndex;
    }

    public int getAge() {
        return this.age;
    }

    public void setAge(int age){
        this.age = age;
    }

    public int getFieldIndex() {
        return this.fieldIndex;
    }
}
