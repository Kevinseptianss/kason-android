package com.kason.pos.json;

public class JsonPayMethod {
    public String sPayment;
    public String sPaymentAmount;
    public String sService;

    public  JsonPayMethod(String sPayment, String sPaymentAmount, String sService) {
        this.sPayment = sPayment;
        this.sPaymentAmount = sPaymentAmount;
        this.sService = sService;
    }
}
