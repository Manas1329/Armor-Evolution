package com.armorevolution.recipes;

import com.armorevolution.ArmorEvolution;
import com.armorevolution.armor.ArmorData;
import com.armorevolution.config.ModConfig;
import com.armorevolution.core.MaterialEntry;
import com.armorevolution.core.RecipeGenerator;
import com.armorevolution.core.Requirement;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/** Server side: creates a piece's recipe once and stores it on the armor. */
public final class RecipeManager {
    private static final List<MaterialEntry> POOL = new ArrayList<MaterialEntry>();
    private static final Random RANDOM = new Random();

    private RecipeManager() {}

    public static void buildPool() {
        POOL.clear();
        for (String line : ModConfig.materialPool) {
            MaterialEntry entry = MaterialEntry.parse(line);
            Item item = entry == null ? null : item(entry.id);
            if (item == null) {
                ArmorEvolution.logger.warn("Ignoring material pool line: {}", line);
                continue;
            }
            POOL.add(entry.withStackLimit(new ItemStack(item, 1, entry.meta).getMaxStackSize()));
        }
    }

    /**
     * Gives ready armor a recipe if it has no valid one for its current tier. An
     * existing valid recipe is never replaced, so it cannot be rerolled.
     *
     * @return true if the armor's NBT was changed
     */
    public static boolean ensureRecipe(ItemStack stack) {
        if (!ArmorData.isReady(stack, ModConfig.rules)) return false;
        List<Requirement> existing = ArmorData.getRecipe(stack, ModConfig.rules);
        if (existing != null && allItemsExist(existing)) return false;

        int tier = ArmorData.getLevel(stack, ModConfig.rules) + 1;
        Random random = ModConfig.randomizedRecipes ? RANDOM
                : new Random(31L * stack.getItem().getRegistryName().hashCode() + tier);
        List<Requirement> recipe = RecipeGenerator.generate(POOL, tier, ModConfig.tierSettings(tier),
                ModConfig.quantityMultiplier, random);
        if (recipe.isEmpty()) return false;
        ArmorData.setRecipe(stack, recipe, ModConfig.rules);
        return true;
    }

    public static Item item(String id) {
        ResourceLocation name = new ResourceLocation(id);
        return ForgeRegistries.ITEMS.containsKey(name) ? ForgeRegistries.ITEMS.getValue(name) : null;
    }

    private static boolean allItemsExist(List<Requirement> recipe) {
        for (Requirement r : recipe) {
            if (item(r.id) == null) return false;
        }
        return true;
    }
}
