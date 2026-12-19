package com.claudechat.anchors.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Item/block icon helpers. Everything is wrapped: a broken modded item must never crash the screen. */
public final class Icons {
    private Icons() {}

    static ItemStack forBlock(Block b, int meta) {
        try {
            if (b == null || Item.func_150898_a(b) == null) return null;
            return new ItemStack(b, 1, meta);
        } catch (Throwable t) { return null; }
    }

    static ItemStack forItem(Item i) {
        try { return i == null ? null : new ItemStack(i, 1, 0); } catch (Throwable t) { return null; }
    }

    /** Best-effort icon for a config entry such as "log", "minecraft:stone:1", "stone:granite" or "iron_axe". */
    static ItemStack forEntry(String entry, boolean item) {
        try {
            if (item) return forItem(Item.func_111206_d(entry));
            Block b = Block.func_149684_b(entry);
            if (b != null) return forBlock(b, 0);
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

    /** Metadata values of a block that have their own, distinctly named item (e.g. stone: stone/granite/diorite...). */
    static java.util.List<Integer> variantMetas(Block b) {
        java.util.List<Integer> out = new java.util.ArrayList<Integer>();
        java.util.Set<String> names = new java.util.HashSet<String>();
        java.util.Set<Integer> metas = new java.util.TreeSet<Integer>();
        try {
            for (net.minecraft.block.state.IBlockState s : (Iterable<net.minecraft.block.state.IBlockState>) b.func_176194_O().func_177619_a())
                metas.add(b.func_176201_c(s));
        } catch (Throwable t) { metas.add(0); }
        for (int m : metas) {
            ItemStack st = forBlock(b, m);
            if (st == null) continue;
            String n = name(st, null);
            if (n != null && names.add(n)) out.add(m);
        }
        return out;
    }

    static String name(ItemStack s, String fallback) {
        try { String n = s == null ? null : s.func_82833_r(); return n == null || n.isEmpty() ? fallback : n; } catch (Throwable t) { return fallback; }
    }

    static void draw(Minecraft mc, ItemStack s, int x, int y) {
        if (s == null || mc == null) return;
        try {
            RenderHelper.func_74520_c();
            mc.func_175599_af().func_180450_b(s, x, y);
        } catch (Throwable ignored) {
        } finally {
            try { RenderHelper.func_74518_a(); } catch (Throwable ignored) {}
        }
    }
}
