package com.claudechat.anchors;

public class CommonProxy {
    public void preInit(net.minecraftforge.fml.common.event.FMLPreInitializationEvent e) {}
    public void init() {}
    /** Called for server-to-client messages (client side only). */
    public void handleClient(Msg m) {}
}
