package com.claudechat.anchors;

import java.util.Map;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppedEvent;
import net.minecraftforge.fml.common.network.NetworkCheckHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Anchor Points: save named positions, browse/sort/filter them, teleport (OP or creative).
 * Optional on both sides: it only works for a player when both that player and the server have it.
 */
@Mod(modid = AnchorMod.MODID, name = "Anchor Points", version = AnchorMod.VERSION, acceptedMinecraftVersions = "[1.12.2]")
public class AnchorMod {
    public static final String MODID = "anchorpoints";
    public static final String VERSION = "1.3.0";

    @SidedProxy(clientSide = "com.claudechat.anchors.client.ClientProxy", serverSide = "com.claudechat.anchors.CommonProxy")
    public static CommonProxy proxy;

    public static SimpleNetworkWrapper net;

    /** Set during the connection handshake: does the server we are joining have this mod? */
    public static volatile boolean remoteServerHasMod = false;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        net = NetworkRegistry.INSTANCE.newSimpleChannel("anchorpts");
        net.registerMessage(ServerMsgHandler.class, Msg.class, 0, Side.SERVER);
        net.registerMessage(ClientMsgHandler.class, Msg.class, 1, Side.CLIENT);
        proxy.preInit(e);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) { proxy.init(); }

    @Mod.EventHandler
    public void serverStopped(FMLServerStoppedEvent e) { ServerStore.reset(); }

    /** Accept any remote (with or without this mod); remember whether the server has it. */
    @NetworkCheckHandler
    public boolean checkRemote(Map<String, String> mods, Side remoteSide) {
        if (remoteSide == Side.SERVER) remoteServerHasMod = mods != null && mods.containsKey(MODID);
        return true;
    }
}
