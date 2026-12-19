package com.claudechat.anchors;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.NetworkCheckHandler;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Anchor Points: save named positions, browse/sort/filter them, teleport (OP or creative).
 * Optional on both sides: it only works for a player when both that player and the server have it.
 */
@Mod(modid = AnchorMod.MODID, name = "Anchor Points", version = AnchorMod.VERSION, acceptedMinecraftVersions = "[1.7.10]")
public class AnchorMod {
    public static final String MODID = "anchorpoints";
    public static final String VERSION = "1.1.0";

    @SidedProxy(clientSide = "com.claudechat.anchors.client.ClientProxy", serverSide = "com.claudechat.anchors.CommonProxy")
    public static CommonProxy proxy;
    public static SimpleNetworkWrapper net;
    public static volatile boolean remoteServerHasMod = false;
    private static final ConcurrentLinkedQueue<Runnable> LATER = new ConcurrentLinkedQueue<Runnable>();

    /** Run on the server thread (network handlers run on the netty thread in 1.7.10). */
    static void later(Runnable r) { LATER.add(r); }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        net = NetworkRegistry.INSTANCE.newSimpleChannel("anchorpts");
        net.registerMessage(ServerMsgHandler.class, Msg.class, 0, Side.SERVER);
        net.registerMessage(ClientMsgHandler.class, Msg.class, 1, Side.CLIENT);
        FMLCommonHandler.instance().bus().register(this);
        proxy.preInit();
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.START) return;
        Runnable r;
        while ((r = LATER.poll()) != null) r.run();
    }

    @Mod.EventHandler
    public void serverStopped(FMLServerStoppedEvent e) { ServerStore.reset(); }

    @NetworkCheckHandler
    public boolean checkRemote(Map<String, String> mods, Side remoteSide) {
        if (remoteSide == Side.SERVER) remoteServerHasMod = mods != null && mods.containsKey(MODID);
        return true;
    }
}
