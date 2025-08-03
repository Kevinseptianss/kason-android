package com.kason.pos.json;

public class JsonStockIn {
    public String stocktype;
    public String stockdate;
    public String stocksupplier;
    public String stockreceipt;
    public String stocknotes;
    public String stockitem;

    public JsonStockIn(
            String stocktype,
            String stockdate,
            String stocksupplier,
            String stockreceipt,
            String stocknotes,
            String stockitem
    ) {
        this.stocktype = stocktype;
        this.stockdate = stockdate;
        this.stocksupplier = stocksupplier;
        this.stockreceipt = stockreceipt;
        this.stocknotes = stocknotes;
        this.stockitem = stockitem;
    }
}
