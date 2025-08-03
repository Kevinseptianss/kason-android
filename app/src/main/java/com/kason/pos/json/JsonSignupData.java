package com.kason.pos.json;

public class JsonSignupData {
    public String email;
    public String password;
    public String status;
    public String exp;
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
    public String shoplogo;
    public int emailotp;

    public  JsonSignupData(
            String email,
            String password,
            String status,
            String exp,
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
            String shoplogo,
            int emailotp) {
        this.email = email;
        this.password = password;
        this.status = status;
        this.exp = exp;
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
        this.shoplogo = shoplogo;
        this.emailotp = emailotp;
    }
}
