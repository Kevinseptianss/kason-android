package com.kason.pos.json;

public class JsonStockItem {
    public String itemid;
    public int itemqty;
    public int itemprice;
    public String itemunitmeasure;

    public JsonStockItem(
            String itemid,
            int itemqty,
            int itemprice,
            String itemunitmeasure
    ) {
        this.itemid = itemid;
        this.itemqty = itemqty;
        this.itemprice = itemprice;
        this.itemunitmeasure = itemunitmeasure;
    }
}
