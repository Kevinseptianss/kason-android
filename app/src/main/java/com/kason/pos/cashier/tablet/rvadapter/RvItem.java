package com.kason.pos.cashier.tablet.rvadapter;

public class RvItem {
    private String ItemImage;
    private String ItemName;
    private String ItemVariant;

    public RvItem() {
    }

    public RvItem(String ItemImage, String ItemName, String ItemVariant) {
        this.ItemImage = ItemImage;
        this.ItemName = ItemName;
        this.ItemVariant = ItemVariant;
    }

    public String getItemImage() {
        return ItemImage;
    }

    public String getItemName() {
        return ItemName;
    }

    public String getItemVariant() {
        return ItemVariant;
    }

    public void setItemImage(String ItemImage) {
        this.ItemImage = ItemImage;
    }

    public void setItemName(String ItemName) {
        this.ItemName = ItemName;
    }

    public void setItemVariant(String ItemVariant) {
        this.ItemVariant = ItemVariant;
    }
}
