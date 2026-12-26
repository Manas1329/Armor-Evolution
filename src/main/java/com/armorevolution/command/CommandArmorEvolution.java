package com.armorevolution.command;

import com.armorevolution.armor.ArmorAttributes;
import com.armorevolution.armor.ArmorData;
import com.armorevolution.config.ModConfig;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

public class CommandArmorEvolution extends CommandBase {
    private static final List<String> SUBCOMMANDS = Arrays.asList("addxp", "setxp", "settier", "reset");

    @Override
    public String getName() {
        return "armorevolution";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/armorevolution <addxp <amount> | setxp <amount> | settier <tier> | reset>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        EntityPlayerMP player = getCommandSenderAsPlayer(sender);
        if (args.length < 1) {
            throw new WrongUsageException(getUsage(sender));
        }

        ItemStack held = player.getHeldItemMainhand();
        if (held.isEmpty() || !ArmorData.isSupported(held, ModConfig.rules)) {
            throw new CommandException("Hold a supported armor piece in your main hand.");
        }

        String sub = args[0].toLowerCase(java.util.Locale.ROOT);
        if ("addxp".equals(sub)) {
            if (args.length != 2) throw new WrongUsageException("/armorevolution addxp <amount>");
            int amount = parseInt(args[1], 0);
            ArmorData.addXp(held, amount, ModConfig.rules);
            ArmorAttributes.update(player);
            sendSuccess(sender, "Added " + amount + " XP. Current XP: "
                    + ArmorData.getXp(held, ModConfig.rules) + " / " + ArmorData.getRequiredXp(held, ModConfig.rules));
        } else if ("setxp".equals(sub)) {
            if (args.length != 2) throw new WrongUsageException("/armorevolution setxp <amount>");
            int amount = parseInt(args[1], 0);
            ArmorData.setXp(held, amount, ModConfig.rules);
            ArmorAttributes.update(player);
            sendSuccess(sender, "Set XP to "
                    + ArmorData.getXp(held, ModConfig.rules) + " / " + ArmorData.getRequiredXp(held, ModConfig.rules));
        } else if ("settier".equals(sub)) {
            if (args.length != 2) throw new WrongUsageException("/armorevolution settier <tier>");
            int tier = parseInt(args[1], 0, ModConfig.rules.maxTier);
            ArmorData.setLevel(held, tier, ModConfig.rules);
            ArmorAttributes.update(player);
            sendSuccess(sender, "Set evolution tier to " + tier + " / " + ModConfig.rules.maxTier + ".");
        } else if ("reset".equals(sub)) {
            if (args.length != 1) throw new WrongUsageException("/armorevolution reset");
            ArmorData.reset(held);
            ArmorAttributes.update(player);
            sendSuccess(sender, "Reset armor evolution tier and XP to 0.");
        } else {
            throw new WrongUsageException(getUsage(sender));
        }
    }

    private static void sendSuccess(ICommandSender sender, String message) {
        TextComponentString text = new TextComponentString(message);
        text.getStyle().setColor(TextFormatting.GREEN);
        sender.sendMessage(text);
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, SUBCOMMANDS);
        }
        return Collections.emptyList();
    }
}
