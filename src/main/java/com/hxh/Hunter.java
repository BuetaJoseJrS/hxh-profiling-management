package com.hxh;

public class Hunter {
    private String name;
    private String nenType;

    public Hunter(String name, String nenType) {
        this.name = name;
        this.nenType = nenType;
    }

    public String getName() { return name; }
    // NEW: Setter needed for Update
    public void setName(String name) { this.name = name; }

    public String getNenType() { return nenType; }
    // NEW: Setter needed for Update
    public void setNenType(String nenType) { this.nenType = nenType; }
}