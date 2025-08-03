package com.kason.pos.json;

import com.google.gson.annotations.SerializedName;

public class JsonUserInfo {
    public String username;
    public String password;
    public String parentid;
    public String pin;
    public String position;

    public  JsonUserInfo(String Username, String Password, String ParentID, String PIN, String Position) {
        this.parentid = ParentID;
        this.username = Username;
        this.password = Password;
        this.pin = PIN;
        this.position = Position;
    }
}
