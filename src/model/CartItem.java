package model;

public class CartItem {

    public int itemId;
    public String name;
    public int price;
    public int qty;

    public CartItem(int id,String name,int price,int qty){

        this.itemId=id;
        this.name=name;
        this.price=price;
        this.qty=qty;
    }
}