package com.kason.pos.json;

public class JsonReadGrandTotal {
    public String itemid;
    public String itemname;
    public int qty;
    public String itemnote;
    public int itemprice;
    public int itemdiscount;
    public String itemunit;
    public String itemsku;
    public String itemcategory;

    public  JsonReadGrandTotal(
            String itemid,
            String itemname,
            int qty,
            String itemnote,
            int itemprice,
            int itemdiscount,
            String itemunit,
            String itemsku,
            String itemcategory) {
        this.itemid = itemid;
        this.itemname = itemname;
        this.qty = qty;
        this.itemnote = itemnote;
        this.itemprice = itemprice;
        this.itemdiscount = itemdiscount;
        this.itemunit = itemunit;
        this.itemsku = itemsku;
        this.itemcategory = itemcategory;
    }
}
