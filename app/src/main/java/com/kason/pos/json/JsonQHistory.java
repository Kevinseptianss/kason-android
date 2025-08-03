package com.kason.pos.json;

public class JsonQHistory {
    public String[] paymenttype;
    public String[] grandtotal;
    public String[] itemlist;
    public String[] date;
    public String[] time;
    public String[] idorder;

    public  JsonQHistory(String[] paymenttype, String[] grandtotal, String[] itemlist, String[] date, String[] time, String[] idorder) {
        this.paymenttype = paymenttype;
        this.grandtotal = grandtotal;
        this.itemlist = itemlist;
        this.date = date;
        this.time = time;
        this.idorder = idorder;
    }
}
