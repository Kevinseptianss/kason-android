package com.kason.pos.json;

public class JsonSetting {
    public String setState;
    public String setQueue;
    public String setService;
    public String setCash;
    public String setCard;
    public String setDelivery;
    public String setOnline;
    public String setDeviceType;
    public String setPrinter;

    public JsonSetting(
            String setState,
            String setQueue,
            String setService,
            String setCash,
            String setCard,
            String setDelivery,
            String setOnline,
            String setDeviceType,
            String setPrinter) {
        this.setState = setState;
        this.setQueue = setQueue;
        this.setService = setService;
        this.setCash = setCash;
        this.setCard = setCard;
        this.setDelivery = setDelivery;
        this.setOnline = setOnline;
        this.setDeviceType = setDeviceType;
        this.setPrinter = setPrinter;
    }
}
