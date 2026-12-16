package com.logistream.model;
public class InventoryItem {
    private final String itemName; private int quantity;
    public InventoryItem(String itemName,int quantity){this.itemName=itemName;this.quantity=quantity;}
    public String getItemName(){return itemName;} public int getQuantity(){return quantity;}
    public void add(int amount){if(amount>0)quantity+=amount;}
    public boolean remove(int amount){if(amount<=0||amount>quantity)return false;quantity-=amount;return true;}
}
