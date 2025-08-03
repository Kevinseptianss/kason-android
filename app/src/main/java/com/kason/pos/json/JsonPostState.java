package com.kason.pos.json;

public class JsonPostState {
    public String state;
    public String username;
    public String password;
    public String parentid;

    public JsonPostState(String State, String Username, String Password, String ParentID) {
        this.state = State;
        this.username = Username;
        this.password = Password;
        this.parentid = ParentID;
    }
}
