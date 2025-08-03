package com.kason.pos.json;

public class JsonCustomer {
    public String idnumber;
    public String name;
    public String phone;
    public String email;

    public JsonCustomer(
            String idnumber,
            String name,
            String phone,
            String email
    ) {
        this.idnumber = idnumber;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }
}
