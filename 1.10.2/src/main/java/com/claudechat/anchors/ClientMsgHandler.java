package com.claudechat.anchors;

import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Never touches client classes directly, so it is safe to load on a dedicated server. */
public class ClientMsgHandler implements IMessageHandler<Msg, IMessage> {
    @Override
    public IMessage onMessage(Msg m, MessageContext ctx) {
        AnchorMod.proxy.handleClient(m);
        return null;
    }
}
