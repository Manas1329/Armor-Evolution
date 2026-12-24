package com.armorevolution.core;

/** One line of the material pool: id,meta,minTier,maxTier,minCount,maxCount,cost */
public final class MaterialEntry {
    public final String id;
    public final int meta, minTier, maxTier, minCount, maxCount;
    public final double cost;
    /** Max stack size of the item; filled in from the item registry. */
    public final int stackLimit;

    public MaterialEntry(String id, int meta, int minTier, int maxTier,
                         int minCount, int maxCount, double cost, int stackLimit) {
        this.id = id;
        this.meta = meta;
        this.minTier = minTier;
        this.maxTier = maxTier;
        this.minCount = minCount;
        this.maxCount = maxCount;
        this.cost = cost;
        this.stackLimit = stackLimit;
    }

    public MaterialEntry withStackLimit(int limit) {
        return new MaterialEntry(id, meta, minTier, maxTier, minCount, maxCount, cost, limit);
    }

    public String key() {
        return id + "@" + meta;
    }

    /** maxTier 0 means "no upper limit". */
    public boolean allowedAt(int tier) {
        return tier >= minTier && (maxTier == 0 || tier <= maxTier);
    }

    /** Returns null for a malformed line. */
    public static MaterialEntry parse(String line) {
        if (line == null) return null;
        String[] p = line.split(",");
        if (p.length != 7) return null;
        try {
            MaterialEntry e = new MaterialEntry(p[0].trim(), Integer.parseInt(p[1].trim()),
                    Integer.parseInt(p[2].trim()), Integer.parseInt(p[3].trim()),
                    Integer.parseInt(p[4].trim()), Integer.parseInt(p[5].trim()),
                    Double.parseDouble(p[6].trim()), 64);
            boolean valid = !e.id.isEmpty() && e.meta >= 0 && e.minCount > 0
                    && e.maxCount >= e.minCount && e.cost > 0;
            return valid ? e : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
