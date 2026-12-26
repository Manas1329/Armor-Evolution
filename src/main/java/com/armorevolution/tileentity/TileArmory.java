package com.armorevolution.tileentity;

import com.armorevolution.progression.UpgradeLogic;
import com.armorevolution.recipes.RecipeManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.items.ItemStackHandler;

/**
 * Persistent Armory inventory. No item handler capability is exposed, on purpose:
 * hoppers and pipes cannot interfere with an upgrade.
 */
public class TileArmory extends TileEntity {
    private final ItemStackHandler inventory = new ItemStackHandler(UpgradeLogic.SIZE) {
        @Override
        protected void onContentsChanged(int slot) {
            if (slot == UpgradeLogic.ARMOR && world != null && !world.isRemote) {
                RecipeManager.ensureRecipe(inventory.getStackInSlot(UpgradeLogic.ARMOR));
            }
            markDirty();
        }
    };

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public boolean isUsableBy(EntityPlayer player) {
        return !isInvalid() && world.getTileEntity(pos) == this
                && player.getDistanceSq(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        NBTTagCompound saved = compound.getCompoundTag("Inventory");
        saved.removeTag("Size"); // a damaged "Size" must not shrink the inventory
        inventory.deserializeNBT(saved);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setTag("Inventory", inventory.serializeNBT());
        return compound;
    }
}
