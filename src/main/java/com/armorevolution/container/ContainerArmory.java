package com.armorevolution.container;

import com.armorevolution.armor.ArmorData;
import com.armorevolution.config.ModConfig;
import com.armorevolution.core.Requirement;
import com.armorevolution.core.Rules;
import com.armorevolution.progression.UpgradeLogic;
import com.armorevolution.recipes.RecipeManager;
import com.armorevolution.tileentity.TileArmory;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

/**
 * Slot numbers 0-11 match the tile inventory, 12-38 are the player's main
 * inventory and 39-47 the hotbar. Every slot holds real items (there is no
 * preview copy), which rules out output-slot duplication.
 */
public class ContainerArmory extends Container {
    public static final int BUTTON_REINFORCE = 0;
    private static final int PLAYER_START = UpgradeLogic.SIZE;
    private static final int PLAYER_END = UpgradeLogic.SIZE + 36;

    private final TileArmory tile;
    private final Rules rules;

    /** @param rules server config on the server, synced values on the client */
    public ContainerArmory(InventoryPlayer player, TileArmory tile, Rules rules) {
        this.tile = tile;
        this.rules = rules;
        ItemStackHandler inv = tile.getInventory();

        addSlotToContainer(new ArmorySlot(inv, UpgradeLogic.ARMOR, 17, 20));
        addSlotToContainer(new ArmorySlot(inv, UpgradeLogic.DIAMOND, 17, 46));
        for (int i = 0; i < 9; i++) {
            addSlotToContainer(new ArmorySlot(inv, UpgradeLogic.GRID_START + i,
                    60 + (i % 3) * 18, 17 + (i / 3) * 18));
        }
        addSlotToContainer(new ArmorySlot(inv, UpgradeLogic.OUTPUT, 219, 35));

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(player, col + row * 9 + 9, 48 + col * 18, 153 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlotToContainer(new Slot(player, col, 48 + col * 18, 211));
        }
    }

    public TileArmory getTile() {
        return tile;
    }

    private boolean isRequired(ItemStack stack) {
        ItemStack armor = tile.getInventory().getStackInSlot(UpgradeLogic.ARMOR);
        List<Requirement> recipe = armor.isEmpty() ? null : ArmorData.getRecipe(armor, rules);
        String key = UpgradeLogic.key(stack);
        if (recipe == null || key == null) return false;
        for (Requirement r : recipe) {
            if (r.key().equals(key)) return true;
        }
        return false;
    }

    private class ArmorySlot extends SlotItemHandler {
        private final int index;

        ArmorySlot(ItemStackHandler inv, int index, int x, int y) {
            super(inv, index, x, y);
            this.index = index;
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            if (tile.isInvalid() || stack.isEmpty() || index == UpgradeLogic.OUTPUT) return false;
            if (index == UpgradeLogic.ARMOR) return ArmorData.isSupported(stack, rules);
            if (index == UpgradeLogic.DIAMOND) return stack.getItem() == Items.DIAMOND;
            return isRequired(stack);
        }

        @Override
        public int getSlotStackLimit() {
            return index == UpgradeLogic.ARMOR || index == UpgradeLogic.OUTPUT ? 1 : 64;
        }

        @Override
        public int getItemStackLimit(ItemStack stack) {
            return Math.min(getSlotStackLimit(), stack.getMaxStackSize());
        }

        @Override
        public boolean canTakeStack(EntityPlayer player) {
            return !tile.isInvalid() && !getStack().isEmpty();
        }

        @Override
        public void onSlotChanged() {
            super.onSlotChanged();
            if (index == UpgradeLogic.ARMOR && !tile.getWorld().isRemote) {
                RecipeManager.ensureRecipe(getStack());
            }
            tile.markDirty(); // shift-click edits stacks in place
        }
    }

    @Override
    public void detectAndSendChanges() {
        // Only runs on the server. Reveals the recipe once XP is full.
        if (!tile.getWorld().isRemote
                && RecipeManager.ensureRecipe(tile.getInventory().getStackInSlot(UpgradeLogic.ARMOR))) {
            tile.markDirty();
        }
        super.detectAndSendChanges();
    }

    /** Vanilla's container button packet; the server re-checks everything. */
    @Override
    public boolean enchantItem(EntityPlayer player, int id) {
        if (id != BUTTON_REINFORCE || player.world.isRemote || player.isSpectator() || !tile.isUsableBy(player)) {
            return false;
        }
        if (!UpgradeLogic.upgrade(tile.getInventory(), ModConfig.rules)) return false;
        if (ModConfig.playReinforcementSound) {
            tile.getWorld().playSound(null, tile.getPos(), SoundEvents.BLOCK_ANVIL_USE,
                    SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
        tile.markDirty();
        detectAndSendChanges();
        return true;
    }

    @Override
    public void onContainerClosed(EntityPlayer playerIn) {
        super.onContainerClosed(playerIn);
        if (playerIn.world.isRemote) return;
        ItemStackHandler inv = tile.getInventory();
        boolean changed = false;
        changed |= returnSlot(playerIn, inv, UpgradeLogic.DIAMOND);
        for (int i = 0; i < 9; i++) {
            changed |= returnSlot(playerIn, inv, UpgradeLogic.GRID_START + i);
        }
        if (changed) {
            tile.markDirty();
        }
    }

    private static boolean returnSlot(EntityPlayer player, ItemStackHandler inv, int slot) {
        ItemStack stack = inv.extractItem(slot, Integer.MAX_VALUE, false);
        if (stack.isEmpty()) return false;
        if (!player.inventory.addItemStackToInventory(stack) && !stack.isEmpty()) {
            player.dropItem(stack, false);
        }
        return true;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return tile.isUsableBy(player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = inventorySlots.get(index);
        if (slot == null || !slot.getHasStack() || !slot.canTakeStack(player)) return ItemStack.EMPTY;
        ItemStack stack = slot.getStack();
        ItemStack original = stack.copy();

        if (index < PLAYER_START) {
            if (!mergeItemStack(stack, PLAYER_START, PLAYER_END, true)) return ItemStack.EMPTY;
        } else {
            boolean moved = false;
            if (ArmorData.isSupported(stack, rules)) {
                moved = mergeItemStack(stack, UpgradeLogic.ARMOR, UpgradeLogic.ARMOR + 1, false);
            } else {
                Slot diamondSlot = inventorySlots.get(UpgradeLogic.DIAMOND);
                // Fill the mandatory slot first, then the grid if the recipe wants diamonds.
                boolean needMandatory = diamondSlot.getStack().getCount() < UpgradeLogic.MANDATORY_DIAMONDS;
                boolean wanted = isRequired(stack);
                if (stack.getItem() == Items.DIAMOND && (needMandatory || !wanted)) {
                    moved = mergeItemStack(stack, UpgradeLogic.DIAMOND, UpgradeLogic.DIAMOND + 1, false);
                }
                if (wanted && !stack.isEmpty()) {
                    moved |= mergeItemStack(stack, UpgradeLogic.GRID_START, UpgradeLogic.OUTPUT, false);
                }
            }
            if (!moved) {
                // Ordinary inventory <-> hotbar shift-click.
                int hotbar = PLAYER_START + 27;
                moved = index < hotbar ? mergeItemStack(stack, hotbar, PLAYER_END, false)
                        : mergeItemStack(stack, PLAYER_START, hotbar, false);
            }
            if (!moved) return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) slot.putStack(ItemStack.EMPTY);
        else slot.onSlotChanged();
        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return original;
    }
}
