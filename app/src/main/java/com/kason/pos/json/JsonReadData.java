package com.kason.pos.json;

public class JsonReadData {
    public String[] transactions;
    public String[] items;
    public String[] details;
    public String[] stocks;
    public String[] staffs;
    public String[] expenses;

    public  JsonReadData(
            String[] transactions,
            String[] items,
            String[] details,
            String[] stocks,
            String[] staffs,
            String[] expenses) {
        this.transactions = transactions;
        this.items = items;
        this.details = details;
        this.stocks = stocks;
        this.staffs = staffs;
        this.expenses = expenses;
    }
}
