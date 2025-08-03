package com.kason.pos.json;

public class JsonExpenses {
    public String id;
    public String status;
    public String date;
    public String name;
    public Integer price;
    public String notes;

    public JsonExpenses(
            String id,
            String status,
            String date,
            String name,
            Integer price,
            String notes) {
        this.id = id;
        this.status = status;
        this.date = date;
        this.name = name;
        this.price = price;
        this.notes = notes;
    }
}
