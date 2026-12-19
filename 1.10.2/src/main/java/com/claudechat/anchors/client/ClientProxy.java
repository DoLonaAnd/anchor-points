package com.claudechat.anchors.client;

import com.claudechat.anchors.AnchorMod;
import com.claudechat.anchors.CommonProxy;
import com.claudechat.anchors.Msg;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;

public class ClientProxy extends CommonProxy {
    public static KeyBinding openKey;

    @Override
    public void preInit(net.minecraftforge.fml.common.event.FMLPreInitializationEvent e) {
        openKey = new KeyBinding("アンカーポイントを開く", 48 /* B */, "アンカーポイント");
        ClientRegistry.registerKeyBinding(openKey);
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new TrackerHud());
    }

    /** True when the server we are on has the mod (integrated server always does). */
    public static boolean usable() {
        Minecraft mc = Minecraft.func_71410_x();
        if (mc == null) return false;
        boolean local = false;
        try { local = mc.func_71356_B(); } catch (Throwable ignored) {}
        return local || AnchorMod.remoteServerHasMod;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.func_71410_x();
        if (mc == null || mc.field_71441_e == null || mc.field_71439_g == null) return;
        if (!ClientState.helloSent && usable()) {
            ClientState.helloSent = true;
            AnchorMod.net.sendToServer(new Msg(Msg.HELLO, ""));
        }
        if (openKey != null && openKey.func_151468_f() && mc.field_71462_r == null) {
            if (!usable()) {
                mc.field_71439_g.func_145747_a(new TextComponentString("§7[アンカーポイント] このワールドのホスト（サーバー）にMODが入っていないため使えません"));
                return;
            }
            // ask for a fresh list + permissions every time (gamemode / cheats may have changed)
            AnchorMod.net.sendToServer(new Msg(Msg.HELLO, ""));
            mc.func_147108_a(new GuiAnchorList());
        }
    }

    @SubscribeEvent
    public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent e) {
        ClientState.reset();
        TrackerHud.stop();
        AnchorMod.remoteServerHasMod = false;
    }

    @Override
    public void handleClient(final Msg m) {
        Minecraft mc = Minecraft.func_71410_x();
        if (mc == null) return;
        mc.func_152344_a(new Runnable() {
            public void run() {
                if (m.op == Msg.LIST) {
                    ClientState.applyList(m.data);
                    if (mc().field_71462_r instanceof GuiAnchorList) ((GuiAnchorList) mc().field_71462_r).refresh();
                } else if (m.op == Msg.TEXT) {
                    ClientState.lastText = m.data;
                    ClientState.lastTextTime = System.currentTimeMillis();
                    if (!(mc().field_71462_r instanceof GuiAnchorList) && mc().field_71439_g != null)
                        mc().field_71439_g.func_145747_a(new TextComponentString("§b[アンカーポイント] §f" + m.data));
                }
            }
        });
    }

    private static Minecraft mc() { return Minecraft.func_71410_x(); }
}
