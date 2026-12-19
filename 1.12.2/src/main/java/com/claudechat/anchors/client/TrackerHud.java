package com.claudechat.anchors.client;

import com.claudechat.anchors.Anchor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Small, unobtrusive tracker at the top-centre of the screen: a thin heading bar with a marker
 * plus one line "arrow  name  distance  (height)". Same dimension only; hidden with F1/F3 or any open screen.
 */
public class TrackerHud {
    private static final String[] ARROWS = { "↑", "↗", "→", "↘", "↓", "↙", "←", "↖" };
    private static final double ARRIVE = 4.0;

    public static String trackedId = null;
    private static String arrivedName = null;
    private static long arrivedAt = 0;

    public static void start(Anchor a) { trackedId = a.id; arrivedName = null; }
    public static void stop() { trackedId = null; }
    public static boolean isTracking(Anchor a) { return a != null && a.id.equals(trackedId); }

    private static Anchor tracked() {
        if (trackedId == null) return null;
        for (Anchor a : ClientState.anchors) if (a.id.equals(trackedId)) return a;
        return null;
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.func_71410_x();
        if (mc == null || mc.field_71439_g == null || mc.field_71441_e == null) return;
        try {
            if (mc.field_71474_y != null && (mc.field_71474_y.field_74319_N || mc.field_71474_y.field_74330_P)) return;
        } catch (Throwable ignored) {}
        if (mc.field_71462_r != null) return;
        FontRenderer font = mc.field_71466_p;
        int cx = e.getResolution().func_78326_a() / 2;

        long now = System.currentTimeMillis();
        if (arrivedName != null) {
            if (now - arrivedAt < 3000) {
                String s = "§a到着: §f" + arrivedName;
                font.func_175063_a(s, cx - font.func_78256_a(s) / 2f, 6, 0xFFFFFF);
            } else arrivedName = null;
            return;
        }

        if (trackedId == null) return;
        Anchor a = tracked();
        if (a == null) { stop(); return; }                          // deleted / no longer visible
        if (a.dim != mc.field_71439_g.field_71093_bK) { stop(); return; } // different dimension: tracking ends

        double dx = a.x - mc.field_71439_g.field_70165_t;
        double dy = a.y - mc.field_71439_g.field_70163_u;
        double dz = a.z - mc.field_71439_g.field_70161_v;
        double flat = Math.sqrt(dx * dx + dz * dz);
        if (Math.sqrt(flat * flat + dy * dy) <= ARRIVE) {
            arrivedName = a.name; arrivedAt = now; stop();
            return;
        }

        // Minecraft yaw: 0 = south (+Z), increases when turning right
        double target = Math.toDegrees(Math.atan2(-dx, dz));
        double rel = wrap(target - mc.field_71439_g.field_70177_z); // >0: to the right

        // heading bar (±90° shown); marker sticks to the edge when the target is behind
        int half = 50, y = 4;
        Gui.func_73734_a(cx - half, y, cx + half, y + 1, 0x50FFFFFF);
        Gui.func_73734_a(cx, y - 1, cx + 1, y + 2, 0x90FFFFFF);
        double clamped = Math.max(-90, Math.min(90, rel));
        int mx = cx + (int) Math.round(clamped / 90.0 * half);
        boolean ahead = Math.abs(rel) <= 10;
        int color = ahead ? 0xE055FF55 : Math.abs(rel) <= 90 ? 0xE0FFDD55 : 0xE0FF8855;
        Gui.func_73734_a(mx - 1, y - 2, mx + 2, y + 3, color);

        String arrow = ARROWS[(int) Math.floorMod(Math.round(rel / 45.0), 8L)];
        String height = Math.abs(dy) >= 3 ? (dy > 0 ? " §7▲" : " §7▼") + (int) Math.abs(Math.round(dy)) : "";
        String line = (ahead ? "§a" : "§e") + arrow + " §f" + a.name + " §7" + (int) Math.round(flat) + "m" + height;
        font.func_175063_a(line, cx - font.func_78256_a(line) / 2f, y + 5, 0xFFFFFF);
    }

    private static double wrap(double d) {
        d %= 360.0;
        if (d >= 180) d -= 360;
        if (d < -180) d += 360;
        return d;
    }
}
