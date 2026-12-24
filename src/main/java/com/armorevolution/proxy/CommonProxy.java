package com.armorevolution.proxy;

import com.armorevolution.ArmorEvolution;
import com.armorevolution.config.ModConfig;
import com.armorevolution.container.ContainerArmory;
import com.armorevolution.tileentity.TileArmory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class CommonProxy implements IGuiHandler {
    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(new BlockPos(x, y, z));
        if (id == ArmorEvolution.GUI_ARMORY && tile instanceof TileArmory) {
            return new ContainerArmory(player.inventory, (TileArmory) tile, ModConfig.rules);
        }
        return null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }
}
