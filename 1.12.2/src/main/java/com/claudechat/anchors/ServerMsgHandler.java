package com.claudechat.anchors;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class ServerMsgHandler implements IMessageHandler<Msg, IMessage> {
    @Override
    public IMessage onMessage(final Msg m, MessageContext ctx) {
        final EntityPlayerMP player = ctx.getServerHandler().field_147369_b;
        final MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (player == null || server == null) return null;
        server.func_152344_a(new Runnable() {
            public void run() {
                try { ServerStore.handle(server, player, m); }
                catch (Throwable t) { System.out.println("[AnchorPoints] error handling op " + m.op + ": " + t); }
            }
        });
        return null;
    }
}
