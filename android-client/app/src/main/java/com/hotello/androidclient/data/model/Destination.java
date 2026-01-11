package com.hotello.androidclient.data.model;

public class Destination {
    private final String name;
    private final String subName;
    private final String tag;
    private final String stayCount;

    public Destination(String name, String subName, String tag, String stayCount) {
        this.name = name;
        this.subName = subName;
        this.tag = tag;
        this.stayCount = stayCount;
    }

    public String getName() {
        return name;
    }

    public String getSubName() {
        return subName;
    }

    public String getTag() {
        return tag;
    }

    public String getStayCount() {
        return stayCount;
    }
}
