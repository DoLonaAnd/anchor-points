package com.claudechat.anchors;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import net.minecraft.entity.player.EntityPlayerMP;

public class ServerMsgHandler implements IMessageHandler<Msg, IMessage> {
    @Override
    public IMessage onMessage(final Msg m, MessageContext ctx) {
        final EntityPlayerMP player = ctx.getServerHandler().field_147369_b;
        if (player == null) return null;
        AnchorMod.later(new Runnable() {
            public void run() {
                try { ServerStore.handle(player, m); }
                catch (Throwable t) { System.out.println("[AnchorPoints] error handling op " + m.op + ": " + t); }
            }
        });
        return null;
    }
}
