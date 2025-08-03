package com.kason.pos.json;

public class JsonSaveList {
    public String savelistname;
    public String[] itemid;
    public String[] itemname;
    public Integer[] qty;
    public String[] itemnote;
    public Integer[] itemprice;
    public Integer[] itemdiscount;
    public String[] itemunit;
    public String[] itemsku;
    public String[] itemcategory;

    public  JsonSaveList(
            String savelistname,
            String[] itemid,
            String[] itemname,
            Integer[] qty,
            String[] itemnote,
            Integer[] itemprice,
            Integer[] itemdiscount,
            String[] itemunit,
            String[] itemsku,
            String[] itemcategory) {
        this.savelistname = savelistname;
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
