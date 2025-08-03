package com.kason.pos.json;

public class JsonPostStateEmail {
    public String state;
    public String email;
    public String password;
    public String id;

    public JsonPostStateEmail(String State, String Email, String Password, String ID) {
        this.state = State;
        this.email = Email;
        this.password = Password;
        this.id = ID;
    }
}
