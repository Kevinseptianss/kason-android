package com.kason.pos.json;

public class JsonPostTransaction {
    public String state;
    public String username;
    public String password;
    public String parentid;
    public String trsc;

    public  JsonPostTransaction(String state, String username, String password, String parentid, String trsc) {
        this.state = state;
        this.username = username;
        this.password = password;
        this.parentid = parentid;
        this.trsc = trsc;
    }
}
