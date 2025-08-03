package com.kason.pos.json;

public class JsonTrscResult {
    public String state;
    public String date;
    public String time;
    public String orderid;
    public String orderrn;

    public  JsonTrscResult(
            String state,
            String date,
            String time,
            String orderid,
            String orderrn) {
        this.state = state;
        this.date = date;
        this.time = time;
        this.orderid = orderid;
        this.orderrn = orderrn;
    }
}
