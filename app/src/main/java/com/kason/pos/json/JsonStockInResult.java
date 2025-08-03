package com.kason.pos.json;

public class JsonStockInResult {
    public String state;
    public String stockin;

    public JsonStockInResult(
            String state,
            String stockin
    ) {
        this.state = state;
        this.stockin = stockin;
    }
}
