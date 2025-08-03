package com.kason.pos.json;

public class JsonUserChild {
    public String parentid;
    public String username;
    public String password;
    public String pin;
    public String position;
    public String[] autoprint;

    public  JsonUserChild(String parentid, String username, String password, String pin, String position, String[] autoprint) {
        this.parentid = parentid;
        this.username = username;
        this.password = password;
        this.pin = pin;
        this.position = position;
        this.autoprint = autoprint;
    }
}
