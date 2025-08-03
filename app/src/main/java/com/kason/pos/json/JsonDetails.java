package com.kason.pos.json;

public class JsonDetails {
    public String id;
    public String email;
    public String password;
    public String status;
    public String exp;
    public String shoplogo;
    public String shoplogotyp;
    public String shopname;
    public String shopstate;
    public String shopcity;
    public String shopprovince;
    public String shopaddress;
    public String shopzipcode;
    public String shopphone;
    public int shoptax;
    public int shoptaxonline;
    public int shopservice;
    public String shopnote;
    public String parentid;
    public String pin;
    public String position;

    public JsonDetails(
            String id,
            String email,
            String password,
            String status,
            String exp,
            String shoplogo,
            String shoplogotyp,
            String shopname,
            String shopstate,
            String shopcity,
            String shopprovince,
            String shopaddress,
            String shopzipcode,
            String shopphone,
            int shoptax,
            int shoptaxonline,
            int shopservice,
            String shopnote,
            String parentid,
            String pin,
            String position
    ) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.status = status;
        this.exp = exp;
        this.shoplogo = shoplogo;
        this.shoplogotyp = shoplogotyp;
        this.shopname = shopname;
        this.shopstate = shopstate;
        this.shopcity = shopcity;
        this.shopprovince = shopprovince;
        this.shopaddress = shopaddress;
        this.shopzipcode = shopzipcode;
        this.shopphone = shopphone;
        this.shoptax = shoptax;
        this.shoptaxonline = shoptaxonline;
        this.shopservice = shopservice;
        this.shopnote = shopnote;
        this.parentid = parentid;
        this.pin = pin;
        this.position = position;
    }
}
