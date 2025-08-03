package com.kason.pos.json;

public class JsonStoreInfo {
    public String storename;
    public String storeemail;
    public String storephone;
    public String storepassword;
    public String storekey;

    public JsonStoreInfo(
            String storename,
            String storeemail,
            String storephone,
            String storepassword,
            String storekey
    ) {
        this.storename = storename;
        this.storeemail = storeemail;
        this.storephone = storephone;
        this.storepassword = storepassword;
        this.storekey = storekey;
    }
}
