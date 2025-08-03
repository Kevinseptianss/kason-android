package com.kason.pos.json;

public class JsonStocks {
    public String id;
    public String type;
    public String date;
    public String supplier;
    public String receipt;
    public String notes;
    public String[] itemid;
    public Integer[] itemqty;
    public Integer[] itemprice;
    public String[] itemunitmeasure;

    public JsonStocks(
            String id,
            String type,
            String date,
            String supplier,
            String receipt,
            String notes,
            String[] itemid,
            Integer[] itemqty,
            Integer[] itemprice,
            String[] itemunitmeasure
    ) {
        this.id = id;
        this.type = type;
        this.date = date;
        this.supplier = supplier;
        this.receipt = receipt;
        this.notes = notes;
        this.itemid = itemid;
        this.itemqty = itemqty;
        this.itemprice = itemprice;
        this.itemunitmeasure = itemunitmeasure;
    }
}
