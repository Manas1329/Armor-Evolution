package com.armorevolution.core;

/** "count of item id:meta" as stored in an armor recipe. */
public final class Requirement {
    public final String id;
    public final int meta;
    public final int count;

    public Requirement(String id, int meta, int count) {
        this.id = id;
        this.meta = meta;
        this.count = count;
    }

    public String key() {
        return id + "@" + meta;
    }
}
