package com.claudechat.anchors.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

/** Item/block icon helpers. Everything is wrapped: a broken modded item must never crash the screen. */
public final class Icons {
    private Icons() {}
    private static final RenderItem RENDER = new RenderItem();

    static ItemStack forBlock(Block b, int meta) {
        try {
            if (b == null || Item.func_150898_a(b) == null) return null;
            return new ItemStack(b, 1, meta);
        } catch (Throwable t) { return null; }
    }

    static ItemStack forItem(Item i) {
        try { return i == null ? null : new ItemStack(i, 1, 0); } catch (Throwable t) { return null; }
    }

    /** Icon for an entry such as "minecraft:stone", "stone" or "minecraft:wool:3". */
    static ItemStack forEntry(String entry, boolean item) {
        try {
            if (item) return forItem((Item) Item.field_150901_e.func_82594_a(entry));
            Block b = Block.func_149684_b(entry);
            if (b != null && b != net.minecraft.init.Blocks.field_150350_a) return forBlock(b, 0);
            int i = entry.lastIndexOf(':');
            if (i > 0) {
                Block base = Block.func_149684_b(entry.substring(0, i));
                if (base != null) {
                    int meta = 0;
                    try { meta = Integer.parseInt(entry.substring(i + 1)); } catch (NumberFormatException ignored) {}
                    return forBlock(base, meta);
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    static String name(ItemStack s, String fallback) {
        try { String n = s == null ? null : s.func_82833_r(); return n == null || n.isEmpty() ? fallback : n; } catch (Throwable t) { return fallback; }
    }

    static void draw(Minecraft mc, ItemStack s, int x, int y) {
        if (s == null || mc == null) return;
        try {
            GL11.glEnable(GL11.GL_RESCALE_NORMAL);
            RenderHelper.func_74520_c();
            RENDER.func_82406_b(mc.field_71466_p, mc.func_110434_K(), s, x, y);
        } catch (Throwable ignored) {
        } finally {
            try { RenderHelper.func_74518_a(); GL11.glDisable(GL11.GL_RESCALE_NORMAL); GL11.glDisable(GL11.GL_LIGHTING); } catch (Throwable ignored) {}
        }
    }
}
