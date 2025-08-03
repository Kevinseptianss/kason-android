package com.kason.pos.json;

public class JsonItems {
    public String id;
    public String barcode;
    public String category;
    public String image;
    public String imagetyp;
    public String name;
    public int price;
    public String showed;
    public String sku;
    public String unitmeasure;
    public String stocks;

    public JsonItems(
            String id,
            String barcode,
            String category,
            String image,
            String imagetyp,
            String name,
            int price,
            String showed,
            String sku,
            String unitmeasure,
            String stocks) {
        this.id = id;
        this.barcode = barcode;
        this.category = category;
        this.image = image;
        this.imagetyp = imagetyp;
        this.name = name;
        this.price = price;
        this.showed = showed;
        this.sku = sku;
        this.unitmeasure = unitmeasure;
        this.stocks = stocks;
    }
}
