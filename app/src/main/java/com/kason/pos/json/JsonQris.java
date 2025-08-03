package com.kason.pos.json;

public class JsonQris {
    public String state;
    public String qrcode;
    public String orderrn;

    public JsonQris(
            String state,
            String qrcode,
            String orderrn) {
        this.state = state;
        this.qrcode = qrcode;
        this.orderrn = orderrn;
    }
}
