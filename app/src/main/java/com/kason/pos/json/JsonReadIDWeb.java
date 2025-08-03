package com.kason.pos.json;

public class JsonReadIDWeb {
    public String transactionid;
    public String transactionrn;
    public int transactionqueue;
    public String date;
    public String time;

    public  JsonReadIDWeb(String transactionid, String transactionrn, int transactionqueue, String date, String time) {
        this.transactionid = transactionid;
        this.transactionrn = transactionrn;
        this.transactionqueue = transactionqueue;
        this.date = date;
        this.time = time;
    }
}
