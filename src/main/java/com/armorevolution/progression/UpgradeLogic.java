package com.armorevolution.progression;

import com.armorevolution.armor.ArmorData;
import com.armorevolution.core.PaymentPlanner;
import com.armorevolution.core.Requirement;
import com.armorevolution.core.Rules;
import java.util.List;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.IItemHandlerModifiable;

/** Validation (used by both sides) and the upgrade transaction (server only). */
public final class UpgradeLogic {
    public static final int ARMOR = 0;
    public static final int DIAMOND = 1;
    public static final int GRID_START = 2;
    public static final int OUTPUT = 11;
    public static final int SIZE = 12;
    public static final int MANDATORY_DIAMONDS = 4;

    public enum Status {
        NO_ARMOR, MAX_TIER, NEED_XP, NO_RECIPE, NEED_DIAMONDS, NEED_MATERIALS, OUTPUT_BLOCKED, READY
    }

    private UpgradeLogic() {}

    public static Status evaluate(IItemHandlerModifiable inv, Rules rules) {
        ItemStack armor = inv.getStackInSlot(ARMOR);
        if (!ArmorData.isSupported(armor, rules) || armor.getCount() != 1) return Status.NO_ARMOR;
        if (ArmorData.isMaxed(armor, rules)) return Status.MAX_TIER;
        if (!ArmorData.isReady(armor, rules)) return Status.NEED_XP;
        List<Requirement> recipe = ArmorData.getRecipe(armor, rules);
        if (recipe == null) return Status.NO_RECIPE;
        ItemStack diamonds = inv.getStackInSlot(DIAMOND);
        if (diamonds.getItem() != Items.DIAMOND || diamonds.getCount() < MANDATORY_DIAMONDS) {
            return Status.NEED_DIAMONDS;
        }
        if (PaymentPlanner.plan(gridKeys(inv), gridCounts(inv), recipe) == null) return Status.NEED_MATERIALS;
        if (!inv.getStackInSlot(OUTPUT).isEmpty()) return Status.OUTPUT_BLOCKED;
        return Status.READY;
    }

    /**
     * Everything is checked before anything is changed. The very same ItemStack is
     * repaired and moved to the output, so enchantments, name and NBT survive.
     */
    public static boolean upgrade(IItemHandlerModifiable inv, Rules rules) {
        if (evaluate(inv, rules) != Status.READY) return false;
        ItemStack armor = inv.getStackInSlot(ARMOR);
        int[] take = PaymentPlanner.plan(gridKeys(inv), gridCounts(inv), ArmorData.getRecipe(armor, rules));

        shrink(inv, DIAMOND, MANDATORY_DIAMONDS);
        for (int i = 0; i < take.length; i++) {
            if (take[i] > 0) shrink(inv, GRID_START + i, take[i]);
        }
        ArmorData.advanceTier(armor, rules);
        armor.setItemDamage(0);
        inv.setStackInSlot(ARMOR, ItemStack.EMPTY);
        inv.setStackInSlot(OUTPUT, armor);
        return true;
    }

    /** Identifies a stack for recipe matching; stacks with NBT never count. */
    public static String key(ItemStack stack) {
        if (stack.isEmpty() || stack.hasTagCompound() || stack.getItem().getRegistryName() == null) return null;
        return stack.getItem().getRegistryName().toString() + "@" + stack.getMetadata();
    }

    public static String[] gridKeys(IItemHandlerModifiable inv) {
        String[] keys = new String[9];
        for (int i = 0; i < 9; i++) keys[i] = key(inv.getStackInSlot(GRID_START + i));
        return keys;
    }

    public static int[] gridCounts(IItemHandlerModifiable inv) {
        int[] counts = new int[9];
        for (int i = 0; i < 9; i++) counts[i] = inv.getStackInSlot(GRID_START + i).getCount();
        return counts;
    }

    private static void shrink(IItemHandlerModifiable inv, int slot, int amount) {
        ItemStack stack = inv.getStackInSlot(slot).copy();
        stack.shrink(amount);
        inv.setStackInSlot(slot, stack.isEmpty() ? ItemStack.EMPTY : stack);
    }
}
