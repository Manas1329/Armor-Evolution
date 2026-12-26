package com.armorevolution.network;

import com.armorevolution.core.Rules;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Server -> client at login, so GUI and tooltips match the server config. */
public class MessageSyncRules implements IMessage {
    private Rules rules = new Rules();

    public MessageSyncRules() {}

    public MessageSyncRules(Rules rules) {
        this.rules = rules;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(rules.maxTier);
        buf.writeInt(rules.mandatoryDiamonds);
        buf.writeDouble(rules.armorPerTier);
        buf.writeDouble(rules.toughnessPerTier);
        buf.writeInt(rules.xpRequired.length);
        for (int xp : rules.xpRequired) buf.writeInt(xp);
        buf.writeInt(rules.whitelist.length);
        for (String name : rules.whitelist) ByteBufUtils.writeUTF8String(buf, name);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        rules = new Rules();
        rules.maxTier = buf.readInt();
        rules.mandatoryDiamonds = buf.readInt();
        rules.armorPerTier = buf.readDouble();
        rules.toughnessPerTier = buf.readDouble();
        rules.xpRequired = new int[buf.readInt()];
        for (int i = 0; i < rules.xpRequired.length; i++) rules.xpRequired[i] = buf.readInt();
        rules.whitelist = new String[buf.readInt()];
        for (int i = 0; i < rules.whitelist.length; i++) rules.whitelist[i] = ByteBufUtils.readUTF8String(buf);
    }

    public static class Handler implements IMessageHandler<MessageSyncRules, IMessage> {
        @Override
        public IMessage onMessage(MessageSyncRules message, MessageContext ctx) {
            ClientRules.set(message.rules);
            return null;
        }
    }
}
