package com.kason.pos.json;

public class JsonPostTransactionEmail {
    public String state;
    public String email;
    public String password;
    public String id;
    public String trsc;

    public  JsonPostTransactionEmail(String state, String email, String password, String id, String trsc) {
        this.state = state;
        this.email = email;
        this.password = password;
        this.id = id;
        this.trsc = trsc;
    }
}
