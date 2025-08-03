package com.kason.pos.json;

public class JsonStaffs {
    public String id;
    public String parentid;
    public String password;
    public String pin;
    public String position;
    public String username;

    public  JsonStaffs(
            String id,
            String parentid,
            String password,
            String pin,
            String position) {
        this.id = id;
        this.parentid = parentid;
        this.password = password;
        this.pin = pin;
        this.position = position;
    }
}
