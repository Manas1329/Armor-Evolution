package com.armorevolution.armor;

import com.armorevolution.ArmorEvolution;
import com.armorevolution.config.ModConfig;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.UUID;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

/**
 * Bonuses are applied to the wearer as unsaved attribute modifiers with one fixed
 * UUID per slot, reconciled every tick. The item keeps its vanilla modifiers, a
 * fixed UUID cannot stack with itself, and nothing is written to the player file.
 */
public final class ArmorAttributes {
    private static final EntityEquipmentSlot[] SLOTS = {
        EntityEquipmentSlot.FEET, EntityEquipmentSlot.LEGS,
        EntityEquipmentSlot.CHEST, EntityEquipmentSlot.HEAD
    };
    private static final UUID[] ARMOR_IDS = {
        UUID.fromString("7b1f3c52-6a0e-4d3b-9f1a-2c8e5d4a1001"),
        UUID.fromString("7b1f3c52-6a0e-4d3b-9f1a-2c8e5d4a1002"),
        UUID.fromString("7b1f3c52-6a0e-4d3b-9f1a-2c8e5d4a1003"),
        UUID.fromString("7b1f3c52-6a0e-4d3b-9f1a-2c8e5d4a1004")
    };
    private static final UUID[] TOUGHNESS_IDS = {
        UUID.fromString("e4a9d0c7-1b25-4f8e-8c63-9a7f2b6d2001"),
        UUID.fromString("e4a9d0c7-1b25-4f8e-8c63-9a7f2b6d2002"),
        UUID.fromString("e4a9d0c7-1b25-4f8e-8c63-9a7f2b6d2003"),
        UUID.fromString("e4a9d0c7-1b25-4f8e-8c63-9a7f2b6d2004")
    };

    private ArmorAttributes() {}

    public static void update(EntityPlayer player) {
        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack stack = player.getItemStackFromSlot(SLOTS[i]);
            int level = 0;
            if (ArmorData.isSupported(stack, ModConfig.rules)
                    && ((ItemArmor) stack.getItem()).armorType == SLOTS[i]) {
                level = ArmorData.getLevel(stack, ModConfig.rules);
            }
            set(player.getEntityAttribute(SharedMonsterAttributes.ARMOR),
                    ARMOR_IDS[i], level * ModConfig.rules.armorPerTier);
            set(player.getEntityAttribute(SharedMonsterAttributes.ARMOR_TOUGHNESS),
                    TOUGHNESS_IDS[i], level * ModConfig.rules.toughnessPerTier);
        }
    }

    private static void set(IAttributeInstance attribute, UUID id, double amount) {
        AttributeModifier current = attribute.getModifier(id);
        if (current != null) {
            if (current.getAmount() == amount) return;
            attribute.removeModifier(current);
        }
        if (amount != 0) {
            // operation 0 = flat addition
            attribute.applyModifier(new AttributeModifier(id, "Armor Evolution bonus", amount, 0).setSaved(false));
        }
    }

    /**
     * Without this, a full tier 5 set (40 armor) would be clamped to 30. The
     * field is found by its value so it works with obfuscated and MCP names.
     */
    public static void raiseVanillaCaps() {
        raise(SharedMonsterAttributes.ARMOR, 30.0D);
        raise(SharedMonsterAttributes.ARMOR_TOUGHNESS, 20.0D);
    }

    private static void raise(IAttribute attribute, double vanillaMax) {
        if (!(attribute instanceof RangedAttribute)) return;
        try {
            for (Field field : RangedAttribute.class.getDeclaredFields()) {
                if (field.getType() != double.class || Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                if (field.getDouble(attribute) == vanillaMax) {
                    field.setDouble(attribute, 1024.0D);
                    return;
                }
            }
            ArmorEvolution.logger.info("Cap of {} was already changed by another mod", attribute.getName());
        } catch (ReflectiveOperationException e) {
            ArmorEvolution.logger.error("Could not raise the cap of " + attribute.getName(), e);
        }
    }
}
