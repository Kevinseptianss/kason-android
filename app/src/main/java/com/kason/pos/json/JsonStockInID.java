package com.kason.pos.json;

public class JsonStockInID {
    public String stockid;
    public String stocktype;
    public String stockdate;
    public String stocksupplier;
    public String stockreceipt;
    public String stocknotes;
    public String stockitem;

    public JsonStockInID(
            String stockid,
            String stocktype,
            String stockdate,
            String stocksupplier,
            String stockreceipt,
            String stocknotes,
            String stockitem
    ) {
        this.stockid = stockid;
        this.stocktype = stocktype;
        this.stockdate = stockdate;
        this.stocksupplier = stocksupplier;
        this.stockreceipt = stockreceipt;
        this.stocknotes = stocknotes;
        this.stockitem = stockitem;
    }
}
