package com.kason.pos.json;

public class JsonTransaction {
    public String date;
    public String time;
    public String orderid;
    public String orderrn;
    public String cashier;
    public String service;
    public int queue;
    public String status;
    public String custid;
    public String[] itemid;
    public String[] itemname;
    public Integer[] itemqty;
    public String[] itemnote;
    public Integer[] itemprice;
    public Integer[] itemdisc;
    public String[] unitmeasure;
    public String[] sku;
    public String[] category;
    public String paymenttype;
    public String paymentamount;
    public int storetax;
    public int storeservice;

    public JsonTransaction(
            String date,
            String time,
            String orderid,
            String orderrn,
            String cashier,
            String service,
            int queue,
            String status,
            String custid,
            String[] itemid,
            String[] itemname,
            Integer[] itemqty,
            String[] itemnote,
            Integer[] itemprice,
            Integer[] itemdisc,
            String[] unitmeasure,
            String[] sku,
            String[] category,
            String paymenttype,
            String paymentamount,
            int storetax,
            int storeservice
    ) {
        this.date = date;
        this.time = time;
        this.orderid = orderid;
        this.orderrn = orderrn;
        this.cashier = cashier;
        this.service = service;
        this.queue = queue;
        this.status = status;
        this.custid = custid;
        this.itemid = itemid;
        this.itemname = itemname;
        this.itemqty = itemqty;
        this.itemnote = itemnote;
        this.itemprice = itemprice;
        this.itemdisc = itemdisc;
        this.unitmeasure = unitmeasure;
        this.sku = sku;
        this.category = category;
        this.paymenttype = paymenttype;
        this.paymentamount = paymentamount;
        this.storetax = storetax;
        this.storeservice = storeservice;
    }
}
