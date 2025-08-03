package com.kason.pos.json;

public class JsonLogin {
    public String State;
    public String Username;
    public String Password;

    public  JsonLogin(String State, String Username, String Password) {
        this.State = State;
        this.Username = Username;
        this.Password = Password;
    }
}
