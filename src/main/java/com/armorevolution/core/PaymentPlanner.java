package com.armorevolution.core;

import java.util.List;

/** Works out which grid slots pay for a recipe. Never touches unrelated items. */
public final class PaymentPlanner {
    private PaymentPlanner() {}

    public static int supplied(String[] keys, int[] counts, String wanted) {
        int total = 0;
        for (int i = 0; i < keys.length; i++) {
            if (wanted.equals(keys[i])) total += counts[i];
        }
        return total;
    }

    /**
     * @return how many to remove from each slot, or null if anything is missing.
     *         All-or-nothing: the caller consumes only after a non-null result.
     */
    public static int[] plan(String[] keys, int[] counts, List<Requirement> recipe) {
        int[] take = new int[keys.length];
        for (Requirement r : recipe) {
            int left = r.count;
            for (int i = 0; i < keys.length && left > 0; i++) {
                if (!r.key().equals(keys[i])) continue;
                int used = Math.min(left, counts[i] - take[i]);
                take[i] += used;
                left -= used;
            }
            if (left > 0) return null;
        }
        return take;
    }
}
