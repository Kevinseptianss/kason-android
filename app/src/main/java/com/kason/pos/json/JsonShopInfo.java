package com.kason.pos.json;

public class JsonShopInfo {
    public int shoptax;
    public int shoptaxonline;
    public int shopservice;
    public String shopname;
    public String shopaddress;
    public String shopphone;
    public String shopstate;
    public String shopcity;
    public String shopprovince;
    public String shopnote;
    public String shoplogo;
    public String shopstatus;
    public String shopzipcode;

    public  JsonShopInfo(
                int shoptax,
                int shoptaxonline,
                int shopservice,
                String shopname,
                String shopaddress,
                String shopphone,
                String shopstate,
                String shopcity,
                String shopprovince,
                String shopnote,
                String shoplogo,
                String shopstatus,
                String shopzipcode) {
        this.shoptax = shoptax;
        this.shoptaxonline = shoptaxonline;
        this.shopservice = shopservice;
        this.shopname = shopname;
        this.shopaddress = shopaddress;
        this.shopphone = shopphone;
        this.shopstate = shopstate;
        this.shopcity = shopcity;
        this.shopprovince = shopprovince;
        this.shopnote = shopnote;
        this.shoplogo = shoplogo;
        this.shopstatus = shopstatus;
        this.shopzipcode = shopzipcode;
    }
}
