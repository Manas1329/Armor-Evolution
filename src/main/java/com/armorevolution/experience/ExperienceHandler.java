package com.armorevolution.experience;

import com.armorevolution.ArmorEvolution;
import com.armorevolution.armor.ArmorData;
import com.armorevolution.config.ModConfig;
import com.armorevolution.core.XpMath;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * In 1.12.2 EntityPlayer.damageEntity runs:
 *   LivingHurtEvent -> ISpecialArmor.applyArmor (damages armor) -> LivingDamageEvent.
 * We record durability in the first event and compare in the second, so XP equals
 * the durability really lost (Unbreaking included) and we add no damage ourselves.
 */
@Mod.EventBusSubscriber(modid = ArmorEvolution.MODID)
public final class ExperienceHandler {
    private static final class Snapshot {
        final ItemStack[] stacks = new ItemStack[4];
        final int[] damage = new int[4];
    }

    private static final Map<EntityPlayer, Snapshot> PENDING = new WeakHashMap<EntityPlayer, Snapshot>();

    private ExperienceHandler() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void beforeArmor(LivingHurtEvent event) {
        if (!(event.getEntityLiving() instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.getEntityLiving();
        if (player.world.isRemote) return;
        settle(player);
        if (event.getAmount() <= 0 || event.getAmount() < ModConfig.minimumDamage) return;
        if (event.getSource().isUnblockable() || isIgnored(event.getSource().getDamageType())) return;

        Snapshot snapshot = new Snapshot();
        for (int i = 0; i < 4; i++) {
            ItemStack stack = player.inventory.armorInventory.get(i);
            snapshot.stacks[i] = stack;
            snapshot.damage[i] = stack.getItemDamage();
        }
        PENDING.put(player, snapshot);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void afterArmor(LivingDamageEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer && !event.getEntityLiving().world.isRemote) {
            settle((EntityPlayer) event.getEntityLiving());
        }
    }

    /** Fallback: LivingDamageEvent is not fired when armor absorbs a hit completely. */
    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !event.player.world.isRemote) {
            settle(event.player);
        }
    }

    private static void settle(EntityPlayer player) {
        Snapshot snapshot = PENDING.remove(player);
        if (snapshot == null) return;
        for (int i = 0; i < 4; i++) {
            ItemStack stack = player.inventory.armorInventory.get(i);
            // Same object check: skips pieces that broke or were swapped.
            if (stack != snapshot.stacks[i] || !ArmorData.isSupported(stack, ModConfig.rules)) continue;
            int lost = stack.getItemDamage() - snapshot.damage[i];
            ArmorData.addXp(stack, XpMath.gain(lost, ModConfig.xpMultiplier), ModConfig.rules);
        }
    }

    private static boolean isIgnored(String damageType) {
        for (String ignored : ModConfig.ignoredDamageTypes) {
            if (ignored.trim().equals(damageType)) return true;
        }
        return false;
    }
}
