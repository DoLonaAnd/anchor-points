package com.claudechat.anchors;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;

public class ClientMsgHandler implements IMessageHandler<Msg, IMessage> {
    @Override public IMessage onMessage(Msg m, MessageContext ctx) { AnchorMod.proxy.handleClient(m); return null; }
}
