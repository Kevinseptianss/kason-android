package com.kason.pos.json;

public class JsonAutoSave {
    public String sdate;
    public String ssupplier;
    public String snotes;

    public JsonAutoSave (
            String sdate,
            String ssupplier,
            String snotes
    ) {
        this.sdate = sdate;
        this.ssupplier = ssupplier;
        this.snotes = snotes;
    }
}
