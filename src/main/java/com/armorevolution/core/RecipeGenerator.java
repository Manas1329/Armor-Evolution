package com.armorevolution.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Budget-based random recipes. Every material has a difficulty cost; the total
 * cost of a recipe must land inside the tier's budget band, and the whole recipe
 * must physically fit into the 3x3 grid.
 */
public final class RecipeGenerator {
    public static final int GRID_SLOTS = 9;
    private static final int ATTEMPTS = 500;

    private RecipeGenerator() {}

    public static List<Requirement> generate(List<MaterialEntry> pool, int tier, TierSettings settings,
                                             double quantityMultiplier, Random random) {
        Map<String, MaterialEntry> unique = new LinkedHashMap<String, MaterialEntry>();
        for (MaterialEntry e : pool) {
            if (e.allowedAt(tier) && e.stackLimit > 0) unique.put(e.key(), e);
        }
        List<MaterialEntry> eligible = new ArrayList<MaterialEntry>(unique.values());
        if (eligible.isEmpty()) return new ArrayList<Requirement>();

        double mult = quantityMultiplier > 0 ? quantityMultiplier : 1.0D;
        double minBudget = settings.minBudget * mult;
        double maxBudget = Math.max(settings.maxBudget, settings.minBudget) * mult;
        int lo = clamp(settings.minTypes, 1, Math.min(GRID_SLOTS, eligible.size()));
        int hi = clamp(settings.maxTypes, lo, Math.min(GRID_SLOTS, eligible.size()));

        List<Requirement> best = null;
        double bestMiss = Double.MAX_VALUE;
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            int types = lo + random.nextInt(hi - lo + 1);
            List<MaterialEntry> chosen = choose(eligible, tier, types, random);
            int n = chosen.size();
            int[] count = new int[n];
            int[] max = new int[n];
            int slots = 0;
            double cost = 0;
            for (int i = 0; i < n; i++) {
                MaterialEntry e = chosen.get(i);
                max[i] = Math.min(scale(e.maxCount, mult), e.stackLimit * GRID_SLOTS);
                count[i] = Math.min(scale(e.minCount, mult), max[i]);
                slots += slots(count[i], e.stackLimit);
                cost += count[i] * e.cost;
            }
            if (slots > GRID_SLOTS) continue;

            double target = minBudget + random.nextDouble() * (maxBudget - minBudget);
            List<Integer> open = new ArrayList<Integer>();
            for (int i = 0; i < n; i++) open.add(i);
            while (cost < target && !open.isEmpty()) {
                int pick = random.nextInt(open.size());
                int i = open.get(pick);
                MaterialEntry e = chosen.get(i);
                int step = Math.min(Math.max(1, (max[i] - count[i]) / 6), max[i] - count[i]);
                if (cost + step * e.cost > maxBudget) step = 1;
                int newSlots = slots - slots(count[i], e.stackLimit) + slots(count[i] + step, e.stackLimit);
                if (step <= 0 || count[i] + step > max[i] || newSlots > GRID_SLOTS
                        || cost + step * e.cost > maxBudget) {
                    open.remove(pick);
                    continue;
                }
                count[i] += step;
                slots = newSlots;
                cost += step * e.cost;
            }

            double miss = cost < minBudget ? minBudget - cost : cost > maxBudget ? cost - maxBudget : 0;
            if (miss < bestMiss) {
                bestMiss = miss;
                best = new ArrayList<Requirement>();
                for (int i = 0; i < n; i++) {
                    best.add(new Requirement(chosen.get(i).id, chosen.get(i).meta, count[i]));
                }
                if (miss == 0) return best;
            }
        }
        if (best != null) return best;

        // Only reachable with a badly edited config: one stack at most of each item.
        best = new ArrayList<Requirement>();
        for (int i = 0; i < lo; i++) {
            MaterialEntry e = eligible.get(i);
            best.add(new Requirement(e.id, e.meta, Math.min(e.minCount, e.stackLimit)));
        }
        return best;
    }

    /** Random distinct materials; one of them is always new to this tier if any is. */
    private static List<MaterialEntry> choose(List<MaterialEntry> eligible, int tier, int types, Random random) {
        List<MaterialEntry> shuffled = new ArrayList<MaterialEntry>(eligible);
        Collections.shuffle(shuffled, random);
        for (int i = 0; i < shuffled.size(); i++) {
            if (shuffled.get(i).minTier == tier) {
                shuffled.add(0, shuffled.remove(i));
                break;
            }
        }
        return new ArrayList<MaterialEntry>(shuffled.subList(0, types));
    }

    public static int slots(int count, int stackLimit) {
        return (count + stackLimit - 1) / stackLimit;
    }

    private static int scale(int count, double mult) {
        return Math.max(1, (int) Math.round(count * mult));
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
