package com.armorevolution.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.Test;

public class CoreTest {
    private static List<MaterialEntry> pool() {
        List<MaterialEntry> list = new ArrayList<MaterialEntry>();
        for (String line : DefaultPool.ENTRIES) {
            MaterialEntry e = MaterialEntry.parse(line);
            assertTrue(line, e != null);
            list.add(e.id.endsWith("ender_pearl") ? e.withStackLimit(16) : e);
        }
        return list;
    }

    @Test
    public void xpIsProportionalCeiledAndCapped() {
        assertEquals(0, XpMath.gain(0, 4));
        assertEquals(4, XpMath.gain(1, 4));
        assertEquals(20, XpMath.gain(5, 4));
        assertEquals(3, XpMath.gain(2, 1.25));
        assertEquals(512, XpMath.add(510, 400, 512));
        assertEquals(512, XpMath.add(512, 1, 512));
        assertEquals(4, XpMath.add(-50, 4, 512));
        assertEquals(512, XpMath.add(Integer.MAX_VALUE, Integer.MAX_VALUE, 512));
    }

    @Test
    public void thresholdsDoublePerTier() {
        Rules rules = new Rules();
        int[] expected = {512, 1024, 2048, 4096, 8192, 16384};
        for (int i = 0; i < expected.length; i++) assertEquals(expected[i], rules.required(i));
    }

    @Test
    public void recipesRespectBudgetTypesAndGrid() {
        List<MaterialEntry> pool = pool();
        for (int tier = 1; tier <= 5; tier++) {
            int i = tier - 1;
            TierSettings s = new TierSettings(DefaultPool.MIN_TYPES[i], DefaultPool.MAX_TYPES[i],
                    DefaultPool.MIN_BUDGET[i], DefaultPool.MAX_BUDGET[i]);
            for (int seed = 0; seed < 20000; seed++) {
                List<Requirement> r = RecipeGenerator.generate(pool, tier, s, 1.0, new Random(seed));
                String where = "tier " + tier + " seed " + seed;
                assertTrue(where, r.size() >= s.minTypes && r.size() <= s.maxTypes);
                double cost = 0;
                int slots = 0;
                boolean signature = tier == 1;
                Set<String> seen = new HashSet<String>();
                for (Requirement req : r) {
                    MaterialEntry e = find(pool, req);
                    assertTrue(where, seen.add(req.key()));
                    assertTrue(where, e.allowedAt(tier));
                    assertTrue(where, req.count >= e.minCount && req.count <= e.maxCount);
                    signature |= e.minTier == tier;
                    cost += req.count * e.cost;
                    slots += RecipeGenerator.slots(req.count, e.stackLimit);
                }
                assertTrue(where + " cost " + cost, cost >= s.minBudget && cost <= s.maxBudget);
                assertTrue(where + " slots " + slots, slots <= 9);
                assertTrue(where, signature);
                if (tier == 5) assertTrue(where + " star", seen.contains("minecraft:nether_star@0"));
            }
        }
    }

    @Test
    public void emptyPoolGivesEmptyRecipe() {
        assertTrue(RecipeGenerator.generate(new ArrayList<MaterialEntry>(), 1,
                new TierSettings(3, 3, 1, 2), 1.0, new Random(1)).isEmpty());
    }

    @Test
    public void paymentSpansSlotsAndIsAllOrNothing() {
        String[] keys = {"a@0", "b@0", "a@0", "junk@0", null};
        int[] counts = {20, 5, 20, 64, 0};
        int[] take = PaymentPlanner.plan(keys, counts,
                Arrays.asList(new Requirement("a", 0, 32), new Requirement("b", 0, 5)));
        assertEquals("[20, 5, 12, 0, 0]", Arrays.toString(take));
        assertNull(PaymentPlanner.plan(keys, counts, Arrays.asList(new Requirement("a", 0, 41))));
        assertNull(PaymentPlanner.plan(keys, counts, Arrays.asList(new Requirement("a", 1, 1))));
    }

    @Test
    public void badConfigLinesAreRejected() {
        assertNull(MaterialEntry.parse("minecraft:iron_ingot,0,1"));
        assertNull(MaterialEntry.parse("minecraft:iron_ingot,0,1,0,9,3,1"));
        assertNull(MaterialEntry.parse("minecraft:iron_ingot,0,1,0,x,3,1"));
    }

    private static MaterialEntry find(List<MaterialEntry> pool, Requirement r) {
        for (MaterialEntry e : pool) {
            if (e.key().equals(r.key())) return e;
        }
        throw new AssertionError(r.key());
    }
}
