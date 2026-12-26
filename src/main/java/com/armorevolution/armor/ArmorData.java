package com.armorevolution.armor;

import com.armorevolution.core.Requirement;
import com.armorevolution.core.Rules;
import com.armorevolution.core.XpMath;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

/**
 * All progression state lives in the armor's own NBT. Reads tolerate missing or
 * corrupted values; writes only ever touch the AE_ keys.
 */
public final class ArmorData {
    public static final String XP = "AE_XP";
    public static final String LEVEL = "AE_LEVEL";
    public static final String RECIPE = "AE_Recipe";
    private static final int NBT_COMPOUND = 10;

    private ArmorData() {}

    public static boolean isSupported(ItemStack stack, Rules rules) {
        return !stack.isEmpty() && stack.getItem() instanceof ItemArmor
                && stack.getItem().getRegistryName() != null
                && rules.isWhitelisted(stack.getItem().getRegistryName().toString());
    }

    public static int getLevel(ItemStack stack, Rules rules) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) return 0;
        return Math.max(0, Math.min(tag.getInteger(LEVEL), rules.maxTier));
    }

    public static boolean isMaxed(ItemStack stack, Rules rules) {
        return getLevel(stack, rules) >= rules.maxTier;
    }

    public static int getRequiredXp(ItemStack stack, Rules rules) {
        return rules.required(getLevel(stack, rules));
    }

    public static int getXp(ItemStack stack, Rules rules) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null || isMaxed(stack, rules)) return 0;
        return Math.max(0, Math.min(tag.getInteger(XP), getRequiredXp(stack, rules)));
    }

    public static boolean isReady(ItemStack stack, Rules rules) {
        return isSupported(stack, rules) && !isMaxed(stack, rules)
                && getXp(stack, rules) >= getRequiredXp(stack, rules);
    }

    public static void addXp(ItemStack stack, int gain, Rules rules) {
        if (gain <= 0 || isMaxed(stack, rules)) return;
        int current = getXp(stack, rules);
        int next = XpMath.add(current, gain, getRequiredXp(stack, rules));
        if (next != current) tag(stack).setInteger(XP, next);
    }

    public static void setXp(ItemStack stack, int xp, Rules rules) {
        if (isMaxed(stack, rules)) {
            tag(stack).setInteger(XP, 0);
            return;
        }
        int clamped = Math.max(0, Math.min(xp, getRequiredXp(stack, rules)));
        tag(stack).setInteger(XP, clamped);
    }

    public static void setLevel(ItemStack stack, int level, Rules rules) {
        int clamped = Math.max(0, Math.min(level, rules.maxTier));
        NBTTagCompound tag = tag(stack);
        tag.setInteger(LEVEL, clamped);
        tag.setInteger(XP, 0);
        tag.removeTag(RECIPE);
    }

    public static void reset(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) return;
        tag.removeTag(XP);
        tag.removeTag(LEVEL);
        tag.removeTag(RECIPE);
    }

    /** Moves the piece up one tier and clears XP and the used recipe. */
    public static void advanceTier(ItemStack stack, Rules rules) {
        int next = getLevel(stack, rules) + 1;
        NBTTagCompound tag = tag(stack);
        tag.setInteger(LEVEL, next);
        tag.setInteger(XP, 0);
        tag.removeTag(RECIPE);
    }

    /** The stored recipe for the current tier, or null if none has been generated. */
    public static List<Requirement> getRecipe(ItemStack stack, Rules rules) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null || !tag.hasKey(RECIPE, NBT_COMPOUND)) return null;
        NBTTagCompound recipe = tag.getCompoundTag(RECIPE);
        if (recipe.getInteger("Tier") != getLevel(stack, rules) + 1) return null;
        NBTTagList items = recipe.getTagList("Items", NBT_COMPOUND);
        if (items.tagCount() < 1 || items.tagCount() > 9) return null;
        List<Requirement> result = new ArrayList<Requirement>();
        for (int i = 0; i < items.tagCount(); i++) {
            NBTTagCompound e = items.getCompoundTagAt(i);
            Requirement r = new Requirement(e.getString("Id"), e.getInteger("Meta"), e.getInteger("Count"));
            if (r.id.isEmpty() || r.count <= 0 || r.count > 576) return null;
            result.add(r);
        }
        return result;
    }

    public static void setRecipe(ItemStack stack, List<Requirement> recipe, Rules rules) {
        NBTTagList items = new NBTTagList();
        for (Requirement r : recipe) {
            NBTTagCompound e = new NBTTagCompound();
            e.setString("Id", r.id);
            e.setInteger("Meta", r.meta);
            e.setInteger("Count", r.count);
            items.appendTag(e);
        }
        NBTTagCompound compound = new NBTTagCompound();
        compound.setInteger("Tier", getLevel(stack, rules) + 1);
        compound.setTag("Items", items);
        tag(stack).setTag(RECIPE, compound);
    }

    private static NBTTagCompound tag(ItemStack stack) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        return stack.getTagCompound();
    }
}
