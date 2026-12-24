package com.armorevolution.proxy;

import com.armorevolution.ArmorEvolution;
import com.armorevolution.container.ContainerArmory;
import com.armorevolution.gui.GuiArmory;
import com.armorevolution.network.ClientRules;
import com.armorevolution.tileentity.TileArmory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ClientProxy extends CommonProxy {
    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(new BlockPos(x, y, z));
        if (id == ArmorEvolution.GUI_ARMORY && tile instanceof TileArmory) {
            return new GuiArmory(new ContainerArmory(player.inventory, (TileArmory) tile, ClientRules.get()));
        }
        return null;
    }
}
